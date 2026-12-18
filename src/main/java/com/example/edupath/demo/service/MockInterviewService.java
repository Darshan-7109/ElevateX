package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.MockInterviewDto;
import com.example.edupath.demo.exception.ResourceNotFoundException;
import com.example.edupath.demo.model.MockInterview;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.MockInterviewRepository;
import com.example.edupath.demo.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class MockInterviewService {

    private final CurrentUserResolver userResolver;
    private final MockInterviewRepository mockRepository;
    private final UserRepository userRepository;

    public MockInterviewService(
            CurrentUserResolver userResolver,
            MockInterviewRepository mockRepository,
            UserRepository userRepository
    ) {
        this.userResolver = userResolver;
        this.mockRepository = mockRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<MockInterviewDto> listMyInterviews(String email) {
        User user = userResolver.requireByEmail(email);
        return mockRepository.findByUser_IdOrderByInterviewDateDescCreatedAtDesc(user.getId()).stream()
                .map(MockInterviewDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MockInterviewDto> listMentorEvaluations(String mentorEmail) {
        User mentor = userResolver.requireByEmail(mentorEmail);
        return mockRepository.findByMentor_IdOrderByCreatedAtDesc(mentor.getId()).stream()
                .map(MockInterviewDto::fromEntity)
                .toList();
    }

    public MockInterviewDto createSelfLogged(String email, MockInterviewDto dto) {
        User user = userResolver.requireByEmail(email);
        MockInterview entity = new MockInterview(
                user,
                null,
                dto.getTitle().trim(),
                dto.getCompanyTarget(),
                dto.getRoundType(),
                dto.getInterviewerName() != null && !dto.getInterviewerName().isBlank() ? dto.getInterviewerName() : "Self / Peer Mock",
                dto.getInterviewerType() != null ? dto.getInterviewerType() : "PEER",
                safeScore(dto.getProblemSolvingScore()),
                safeScore(dto.getCodeQualityScore()),
                safeScore(dto.getCsFundamentalsScore()),
                safeScore(dto.getCommunicationScore()),
                dto.getStrengths(),
                dto.getImprovementAreas(),
                dto.getActionItems(),
                false,
                dto.getInterviewDate() != null ? dto.getInterviewDate() : LocalDate.now()
        );
        return MockInterviewDto.fromEntity(mockRepository.save(entity));
    }

    public MockInterviewDto submitMentorEvaluation(String mentorEmail, MockInterviewDto dto) {
        User mentor = userResolver.requireByEmail(mentorEmail);
        String role = mentor.getRole() != null ? mentor.getRole().name() : "";
        if (!role.equals("SENIOR") && !role.equals("ALUMNI") && !role.equals("ADMIN")) {
            throw new AccessDeniedException("Only Senior, Alumni, or Admin mentors can submit verified evaluations");
        }

        if (dto.getStudentRegNo() == null || dto.getStudentRegNo().isBlank()) {
            throw new IllegalArgumentException("Student Register Number is required for mentor evaluation");
        }

        User student = userRepository.findByRegNoIgnoreCase(dto.getStudentRegNo().trim())
                .orElseThrow(() -> new ResourceNotFoundException("No student found with Register Number: " + dto.getStudentRegNo()));

        String interviewerType = role.equals("ALUMNI") ? "ALUMNI" : "SENIOR_MENTOR";
        MockInterview entity = new MockInterview(
                student,
                mentor,
                dto.getTitle().trim(),
                dto.getCompanyTarget(),
                dto.getRoundType(),
                mentor.getName() + " (" + role + ")",
                interviewerType,
                safeScore(dto.getProblemSolvingScore()),
                safeScore(dto.getCodeQualityScore()),
                safeScore(dto.getCsFundamentalsScore()),
                safeScore(dto.getCommunicationScore()),
                dto.getStrengths(),
                dto.getImprovementAreas(),
                dto.getActionItems(),
                true,
                dto.getInterviewDate() != null ? dto.getInterviewDate() : LocalDate.now()
        );
        return MockInterviewDto.fromEntity(mockRepository.save(entity));
    }

    public void deleteInterview(String email, Long id) {
        User user = userResolver.requireByEmail(email);
        MockInterview interview = mockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mock interview not found: " + id));
        userResolver.assertOwnerOrAdmin(interview.getUser(), user, "mock interview");
        mockRepository.delete(interview);
    }

    private int safeScore(Integer v) {
        return v != null ? Math.max(0, Math.min(100, v)) : 70;
    }
}
