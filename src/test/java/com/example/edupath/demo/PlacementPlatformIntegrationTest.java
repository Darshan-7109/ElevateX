package com.example.edupath.demo;

import com.example.edupath.demo.dto.*;
import com.example.edupath.demo.model.*;
import com.example.edupath.demo.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class PlacementPlatformIntegrationTest {

    @Autowired private AuthService authService;
    @Autowired private StudentProfileService profileService;
    @Autowired private DsaTrackerService dsaService;
    @Autowired private ProjectSkillService projectSkillService;
    @Autowired private MockInterviewService mockService;
    @Autowired private AptitudeService aptitudeService;
    @Autowired private GoalService goalService;
    @Autowired private PlacementAnalyticsService analyticsService;
    @Autowired private RoadmapService roadmapService;
    @Autowired private WebApplicationContext webApplicationContext;

    @Test
    void seededStudentAnalyticsAndDiagnosticsWorkEndToEnd() {
        PlacementDashboardDto dash = analyticsService.buildDashboard("vignesh@elevatex.edu");

        assertNotNull(dash);
        assertEquals("Vignesh K", dash.getStudentName());
        assertEquals("23CS101", dash.getRegNo());
        assertTrue(dash.getPlacementReadinessIndex() > 0 && dash.getPlacementReadinessIndex() <= 100);
        assertEquals(20, dash.getTotalDsaSolved());
        assertEquals(10, dash.getTopicProgress().size());
        assertEquals(14, dash.getDailyActivity().size());
        assertFalse(dash.getWeakAreaDiagnostics().isEmpty());

        PlacementDashboardDto.WeakAreaRecommendationDto firstRec = dash.getWeakAreaDiagnostics().get(0);
        assertNotNull(firstRec.getMatchedPlaybookId());
        assertNotNull(firstRec.getSuggestedQuestionTitle());
    }

    @Test
    void fullPlacementWorkflowCrudAndCrossModuleSync() {
        // 1. Register a brand-new student and verify profile auto-initialization
        AuthResponse reg = authService.register(new AuthRequest(
                "24CS999", "Test Student", "test999@elevatex.edu", "password123", Role.JUNIOR
        ));
        assertNotNull(reg.getToken());

        StudentProfileDto profile = profileService.getMyProfile("test999@elevatex.edu");
        profile.setTargetRole("Backend SDE-1");
        profile.setCgpa(8.9);
        StudentProfileDto updatedProfile = profileService.updateMyProfile("test999@elevatex.edu", profile);
        assertEquals("Backend SDE-1", updatedProfile.getTargetRole());
        assertEquals(8.9, updatedProfile.getCgpa());

        // 2. Log DSA problem and toggle revision
        DsaProblemDto pReq = new DsaProblemDto();
        pReq.setTitle("0/1 Knapsack");
        pReq.setPlatform(PracticePlatform.LEETCODE);
        pReq.setTopic(DsaTopic.DYNAMIC_PROGRAMMING);
        pReq.setDifficulty(DifficultyLevel.MEDIUM);
        pReq.setStatus(ProblemStatus.NEEDS_REVISION);
        pReq.setSolveTimeMinutes(40);
        pReq.setConfidenceLevel(2);
        pReq.setSolvedDate(LocalDate.now());
        DsaProblemDto savedProblem = dsaService.logProblem("test999@elevatex.edu", pReq);
        assertTrue(savedProblem.getNeedsRevision());

        DsaProblemDto toggled = dsaService.toggleRevision("test999@elevatex.edu", savedProblem.getId());
        assertFalse(toggled.getNeedsRevision());
        assertEquals(ProblemStatus.SOLVED, toggled.getStatus());

        // 3. Add project & skill and verify project-backed linking
        StudentProjectDto proj = new StudentProjectDto();
        proj.setTitle("Placement Analytics Engine");
        proj.setTechStack("Java, Spring Boot, MySQL");
        proj.setStatus("DEPLOYED");
        proj.setGithubUrl("https://github.com/test/repo");
        proj.setLiveUrl("https://demo.test.dev");
        proj.setHasReadme(true);
        proj.setIsDeployed(true);
        proj.setHasTests(true);
        proj.setHasArchitectureDoc(true);
        StudentProjectDto savedProj = projectSkillService.createProject("test999@elevatex.edu", proj);
        assertEquals(100, savedProj.getReadinessScore());

        TechnicalSkillDto skill = new TechnicalSkillDto();
        skill.setSkillName("Spring Boot");
        skill.setCategory("FRAMEWORKS");
        skill.setProficiency(85);
        skill.setTargetProficiency(90);
        TechnicalSkillDto savedSkill = projectSkillService.createOrUpdateSkill("test999@elevatex.edu", skill);
        assertEquals(1, savedSkill.getProjectBackedCount());

        // 4. Senior mentor verified mock evaluation for student 24CS999
        MockInterviewDto mentorEval = new MockInterviewDto();
        mentorEval.setStudentRegNo("24CS999");
        mentorEval.setTitle("Senior Mock DSA Round");
        mentorEval.setCompanyTarget("Zoho");
        mentorEval.setRoundType("DSA_CODING");
        mentorEval.setProblemSolvingScore(85);
        mentorEval.setCodeQualityScore(82);
        mentorEval.setCsFundamentalsScore(78);
        mentorEval.setCommunicationScore(80);
        MockInterviewDto savedMock = mockService.submitMentorEvaluation("aravind@elevatex.edu", mentorEval);
        assertTrue(savedMock.getVerifiedByMentor());
        assertTrue(savedMock.getOverallScore() >= 80);

        // 5. Log aptitude test
        AptitudeRecordDto apt = new AptitudeRecordDto();
        apt.setTestName("Quantitative Mock #1");
        apt.setCategory("QUANTITATIVE");
        apt.setTotalQuestions(20);
        apt.setCorrectAnswers(16);
        apt.setTimeTakenMinutes(20);
        AptitudeRecordDto savedApt = aptitudeService.logRecord("test999@elevatex.edu", apt);
        assertEquals(80.0, savedApt.getAccuracyPercentage());
        assertEquals(1.0, savedApt.getQuestionsPerMinute());

        // 6. Auto-synced goal reflects live DP solved count (1)
        PreparationGoalDto goal = new PreparationGoalDto();
        goal.setTitle("Master 5 DP Problems");
        goal.setCategory("DSA");
        goal.setTargetValue(5);
        goal.setUnit("problems");
        goal.setAutoSyncKey("DP_SOLVED");
        PreparationGoalDto savedGoal = goalService.createGoal("test999@elevatex.edu", goal);
        assertEquals(1, savedGoal.getCurrentValue());
        assertEquals(20, savedGoal.getProgressPct());

        // 7. Roadmap generation & node completion toggle
        RoadmapResponse roadmap = roadmapService.generateAiRoadmap(
                "test999@elevatex.edu",
                new GenerateRoadmapRequest("Full Stack Java Developer", "My SDE Graph", 5)
        );
        assertFalse(roadmap.getNodes().isEmpty());
        Long firstNodeId = roadmap.getNodes().get(0).getNodeId();
        RoadmapNodeDto toggledNode = roadmapService.toggleNodeCompletion(firstNodeId, "test999@elevatex.edu", false);
        assertTrue(toggledNode.getCompleted());

        // 8. Re-compute dashboard after all activities
        PlacementDashboardDto finalDash = analyticsService.buildDashboard("test999@elevatex.edu");
        assertEquals(1, finalDash.getTotalDsaSolved());
        assertEquals(100, finalDash.getAvgProjectReadiness());
        assertEquals(80.0, finalDash.getAvgAptitudeAccuracy());
        assertTrue(finalDash.getPlacementReadinessIndex() >= 45 && finalDash.getPlacementReadinessIndex() <= 60);
        assertEquals("BUILDING_MOMENTUM", finalDash.getReadinessTier());

        List<MockInterviewDto> studentMocks = mockService.listMyInterviews("test999@elevatex.edu");
        assertEquals(1, studentMocks.size());
    }

    @Test
    void jwtSecurityAndRestDashboardEndpointVerifyEndToEnd() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        // Unauthenticated analytics call must return 401
        mockMvc.perform(get("/api/v1/analytics/dashboard"))
                .andExpect(status().isUnauthorized());

        // Login with pre-seeded Register Number & call protected dashboard endpoint
        AuthResponse login = authService.login(new AuthRequest("23CS101", null, null, "password123", null));
        mockMvc.perform(get("/api/v1/analytics/dashboard")
                        .header("Authorization", "Bearer " + login.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.regNo").value("23CS101"))
                .andExpect(jsonPath("$.data.totalDsaSolved").value(20));

        // Students cannot access mentor-only student directory
        mockMvc.perform(get("/api/v1/profile/students")
                        .header("Authorization", "Bearer " + login.getToken()))
                .andExpect(status().isForbidden());

        // Seniors CAN access mentor student directory
        AuthResponse seniorLogin = authService.login(new AuthRequest("21CS010", null, null, "password123", null));
        mockMvc.perform(get("/api/v1/profile/students")
                        .header("Authorization", "Bearer " + seniorLogin.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].regNo").value("23CS101"));
    }
}
