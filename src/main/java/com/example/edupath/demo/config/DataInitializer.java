package com.example.edupath.demo.config;

import com.example.edupath.demo.model.*;
import com.example.edupath.demo.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            AlumniProfileRepository alumniProfileRepository,
            StudentProfileRepository studentProfileRepository,
            PlaybookRepository playbookRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            RoadmapRepository roadmapRepository,
            RoadmapNodeRepository roadmapNodeRepository,
            RoadmapEdgeRepository roadmapEdgeRepository,
            DsaProblemRepository dsaProblemRepository,
            DsaTopicTargetRepository dsaTopicTargetRepository,
            StudentProjectRepository studentProjectRepository,
            TechnicalSkillRepository technicalSkillRepository,
            MockInterviewRepository mockInterviewRepository,
            AptitudeRecordRepository aptitudeRecordRepository,
            PreparationGoalRepository preparationGoalRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                log.info("ElevateX database is already initialized. Skipping seed.");
                return;
            }

            log.info("Seeding ElevateX Placement Preparation & Progress Tracking Platform...");

            String hashPass = passwordEncoder.encode("password123");
            String hashAdmin = passwordEncoder.encode("admin123");

            User senior1 = userRepository.save(new User("21CS010", "Aravind R", "aravind@elevatex.edu", hashPass, Role.SENIOR));
            User senior2 = userRepository.save(new User("22CS045", "Karthik S", "karthik@elevatex.edu", hashPass, Role.SENIOR));
            User alumni = userRepository.save(new User("19CS002", "Deepa M", "deepa@amazon.com", hashPass, Role.ALUMNI));
            User junior = userRepository.save(new User("23CS101", "Vignesh K", "vignesh@elevatex.edu", hashPass, Role.JUNIOR));
            userRepository.save(new User("ADM001", "Administrator", "admin@elevatex.edu", hashAdmin, Role.ADMIN));

            AlumniProfile alumniProfile = new AlumniProfile(alumni, "Amazon", "Senior Software Development Engineer");
            alumniProfile.setAlumniId(alumni.getId());
            alumniProfileRepository.save(alumniProfile);

            // Student Placement Profile
            StudentProfile sp = new StudentProfile(junior);
            sp.setDepartment("Computer Science & Engineering");
            sp.setCurrentSemester(6);
            sp.setGraduationYear(2027);
            sp.setCgpa(8.72);
            sp.setTargetRole("SDE-1 / Backend Engineer");
            sp.setTargetCompanies("Amazon, Zoho, Microsoft, Atlassian");
            sp.setPreferredLanguage("Java");
            sp.setGithubUrl("https://github.com/globalrider");
            sp.setLeetcodeHandle("vignesh_dsa");
            sp.setLinkedinUrl("https://linkedin.com/in/vignesh-cse");
            sp.setResumeUrl("https://elevatex.edu/resumes/23CS101.pdf");
            sp.setDailyStudyHoursGoal(3.5);
            sp.setBio("Pre-final year CSE student focusing on Java Spring Boot microservices, DSA problem solving, and campus placement readiness.");
            studentProfileRepository.save(sp);

            // Senior / Alumni Playbooks
            PlaybookPost post1 = new PlaybookPost(
                    senior1,
                    "Semester 1-6 Blueprint: Balancing CGPA, Core CS & DSA",
                    "Keep CGPA above 8.5 to clear every Tier-1 shortlist. Solve 2 DSA problems daily rather than weekend marathons. Focus heavily on Trees, Graphs, and Sliding Window patterns before diving into Dynamic Programming.",
                    "Academics",
                    "PUBLISHED"
            );
            PlaybookPost post2 = new PlaybookPost(
                    senior2,
                    "Off-Campus & Resume Proof Strategy: What Gets Shortlisted",
                    "Build 2 deeply engineered projects with real tests, clean README architecture diagrams, and quantifiable latency/scale metrics rather than 8 tutorial clones. Practice timed quantitative and CS Core OA tests weekly.",
                    "Internships",
                    "PUBLISHED"
            );
            PlaybookPost post3 = new PlaybookPost(
                    alumni,
                    "Mastering Product Coding Rounds, Communication & System Design",
                    "At Amazon and top product companies, explaining trade-offs clearly counts for 25% of your rubric. Always narrate brute force -> complexity bottleneck -> optimal pattern before writing code, and verify edge cases.",
                    "Placement",
                    "PUBLISHED"
            );
            playbookRepository.saveAll(List.of(post1, post2, post3));

            // Q&A Mentorship Threads
            Question q1 = questionRepository.save(new Question(
                    junior,
                    "How should I transition from Arrays/Trees into Dynamic Programming without memorizing?",
                    "I can solve Medium tree and sliding window questions in ~25 mins, but DP state transitions still slow me down. What progression helped seniors build intuition?",
                    "Placement"
            ));
            Question q2 = questionRepository.save(new Question(
                    junior,
                    "How many deployed projects do interviewers expect for backend SDE-1 roles?",
                    "I have one deployed Spring Boot project and one in-progress distributed queue project without unit tests yet. Should I add tests before applying?",
                    "Internships"
            ));

            Answer a1 = new Answer(
                    q1,
                    senior1,
                    "Start with 1D memoization (House Robber, Climbing Stairs) -> Knapsack -> Grid DP -> LIS. Write the recursive recurrence relation first on paper before converting it to tabulation.",
                    false
            );
            Answer a2 = new Answer(
                    q1,
                    alumni,
                    "Verified Industry Advice: Group DP problems by state pattern (Take/Not-Take, Prefix, Interval). Re-solve flagged DP problems 5 days later without looking at notes — spaced repetition locks in the state transitions.",
                    true
            );
            answerRepository.saveAll(List.of(a1, a2));

            // Career Roadmap + Completion Status
            Roadmap roadmap = roadmapRepository.save(new Roadmap(junior, "SDE-1 Backend Placement Track", "Placement Readiness Graph: SDE-1"));
            RoadmapNode n1 = new RoadmapNode(roadmap, "1. Core Java & OOP Mastery", "Collections, Generics, Concurrency, Streams, Exception Handling.", 2, 1);
            n1.setCompleted(true);
            RoadmapNode n2 = new RoadmapNode(roadmap, "2. Linear & Tree DSA Foundations", "Arrays, Sliding Window, Linked Lists, Stacks, Binary Trees & BST.", 3, 2);
            n2.setCompleted(true);
            RoadmapNode n3 = new RoadmapNode(roadmap, "3. Relational DB & SQL Optimization", "3NF normalization, composite indexing, ACID transactions, query plans.", 4, 3);
            n3.setCompleted(true);
            RoadmapNode n4 = new RoadmapNode(roadmap, "4. Spring Boot & JWT Microservices", "4-tier REST APIs, Spring Data JPA, Spring Security & unit testing.", 5, 4);
            n4.setCompleted(true);
            RoadmapNode n5 = new RoadmapNode(roadmap, "5. Graphs & Dynamic Programming Rigor", "Shortest paths, topological sort, memoization, 2D DP state design.", 6, 5);
            RoadmapNode n6 = new RoadmapNode(roadmap, "6. Aptitude & OA Speed Drills", "Quantitative probability, logical puzzles, and OS/DBMS/CN MCQs.", 6, 6);
            RoadmapNode n7 = new RoadmapNode(roadmap, "7. Mock Loops & System Design", "HLD/LLD caching, rate limiters, and verified alumni mock drives.", 7, 7);

            List<RoadmapNode> savedNodes = roadmapNodeRepository.saveAll(List.of(n1, n2, n3, n4, n5, n6, n7));
            roadmapEdgeRepository.saveAll(List.of(
                    new RoadmapEdge(savedNodes.get(0), savedNodes.get(1)),
                    new RoadmapEdge(savedNodes.get(1), savedNodes.get(3)),
                    new RoadmapEdge(savedNodes.get(2), savedNodes.get(3)),
                    new RoadmapEdge(savedNodes.get(1), savedNodes.get(4)),
                    new RoadmapEdge(savedNodes.get(3), savedNodes.get(6)),
                    new RoadmapEdge(savedNodes.get(4), savedNodes.get(6)),
                    new RoadmapEdge(savedNodes.get(5), savedNodes.get(6))
            ));

            // DSA Topic Targets (customized example)
            dsaTopicTargetRepository.saveAll(List.of(
                    new DsaTopicTarget(junior, DsaTopic.ARRAYS_STRINGS, 20),
                    new DsaTopicTarget(junior, DsaTopic.BINARY_SEARCH_SLIDING_WINDOW, 12),
                    new DsaTopicTarget(junior, DsaTopic.TREES_BST, 15),
                    new DsaTopicTarget(junior, DsaTopic.DYNAMIC_PROGRAMMING, 15),
                    new DsaTopicTarget(junior, DsaTopic.GRAPHS, 14)
            ));

            // DSA Problems (20 realistic entries across dates to populate streak + weak area radar!)
            LocalDate today = LocalDate.now();
            dsaProblemRepository.saveAll(List.of(
                    new DsaProblem(junior, "Two Sum & HashMap Complement", PracticePlatform.LEETCODE, "https://leetcode.com/problems/two-sum/", DsaTopic.ARRAYS_STRINGS, DifficultyLevel.EASY, ProblemStatus.SOLVED, 12, 1, 5, false, "O(n) complement lookup.", today.minusDays(12)),
                    new DsaProblem(junior, "Product of Array Except Self", PracticePlatform.LEETCODE, "https://leetcode.com/problems/product-of-array-except-self/", DsaTopic.ARRAYS_STRINGS, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 22, 1, 5, false, "Prefix + suffix pass in O(1) extra space.", today.minusDays(11)),
                    new DsaProblem(junior, "Group Anagrams", PracticePlatform.LEETCODE, null, DsaTopic.ARRAYS_STRINGS, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 18, 1, 5, false, "26-char frequency signature key.", today.minusDays(10)),
                    new DsaProblem(junior, "Merge Intervals", PracticePlatform.LEETCODE, null, DsaTopic.ARRAYS_STRINGS, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 24, 1, 4, false, "Sort by start time, merge overlapping bounds.", today.minusDays(9)),
                    new DsaProblem(junior, "Subarray Sum Equals K", PracticePlatform.LEETCODE, null, DsaTopic.ARRAYS_STRINGS, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 31, 2, 4, false, "Prefix sum frequency map handles negatives.", today.minusDays(8)),

                    new DsaProblem(junior, "Longest Substring Without Repeating Characters", PracticePlatform.LEETCODE, null, DsaTopic.BINARY_SEARCH_SLIDING_WINDOW, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 20, 1, 5, false, "Two-pointer window with last-seen index map.", today.minusDays(7)),
                    new DsaProblem(junior, "Search in Rotated Sorted Array", PracticePlatform.LEETCODE, null, DsaTopic.BINARY_SEARCH_SLIDING_WINDOW, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 26, 2, 4, false, "Identify sorted half at mid before shrinking.", today.minusDays(6)),
                    new DsaProblem(junior, "Koko Eating Bananas", PracticePlatform.LEETCODE, null, DsaTopic.BINARY_SEARCH_SLIDING_WINDOW, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 25, 1, 4, false, "Binary search on answer space [1..maxPile].", today.minusDays(5)),
                    new DsaProblem(junior, "Minimum Window Substring", PracticePlatform.LEETCODE, null, DsaTopic.BINARY_SEARCH_SLIDING_WINDOW, DifficultyLevel.HARD, ProblemStatus.NEEDS_REVISION, 48, 3, 3, true, "Contract left pointer carefully while formed == required.", today.minusDays(4)),

                    new DsaProblem(junior, "Reverse Linked List", PracticePlatform.LEETCODE, null, DsaTopic.LINKED_LIST, DifficultyLevel.EASY, ProblemStatus.SOLVED, 10, 1, 5, false, "Iterative prev/curr/next pointer swap.", today.minusDays(4)),
                    new DsaProblem(junior, "LRU Cache", PracticePlatform.LEETCODE, null, DsaTopic.LINKED_LIST, DifficultyLevel.MEDIUM, ProblemStatus.NEEDS_REVISION, 44, 2, 3, true, "Doubly linked list + HashMap for O(1) get/put.", today.minusDays(3)),

                    new DsaProblem(junior, "Valid Parentheses", PracticePlatform.LEETCODE, null, DsaTopic.STACKS_QUEUES, DifficultyLevel.EASY, ProblemStatus.SOLVED, 11, 1, 5, false, "Push expected closing bracket onto stack.", today.minusDays(3)),
                    new DsaProblem(junior, "Daily Temperatures", PracticePlatform.LEETCODE, null, DsaTopic.STACKS_QUEUES, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 27, 1, 4, false, "Monotonic decreasing stack of indices.", today.minusDays(2)),

                    new DsaProblem(junior, "Binary Tree Level Order Traversal", PracticePlatform.LEETCODE, null, DsaTopic.TREES_BST, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 18, 1, 5, false, "BFS queue with level snapshot size.", today.minusDays(2)),
                    new DsaProblem(junior, "Validate Binary Search Tree", PracticePlatform.LEETCODE, null, DsaTopic.TREES_BST, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 21, 1, 4, false, "Carry (min, max) bounds down recursion.", today.minusDays(1)),
                    new DsaProblem(junior, "Lowest Common Ancestor of a Binary Tree", PracticePlatform.LEETCODE, null, DsaTopic.TREES_BST, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 24, 1, 4, false, "Return node when both left & right subtrees match.", today.minusDays(1)),
                    new DsaProblem(junior, "Serialize and Deserialize Binary Tree", PracticePlatform.LEETCODE, null, DsaTopic.TREES_BST, DifficultyLevel.HARD, ProblemStatus.SOLVED, 42, 2, 4, false, "Preorder traversal with null markers.", today),

                    new DsaProblem(junior, "Kth Largest Element in an Array", PracticePlatform.LEETCODE, null, DsaTopic.HEAPS_TRIES, DifficultyLevel.MEDIUM, ProblemStatus.SOLVED, 20, 1, 4, false, "Min-heap of size K gives O(N log K).", today),
                    new DsaProblem(junior, "Course Schedule (Cycle Detection)", PracticePlatform.LEETCODE, null, DsaTopic.GRAPHS, DifficultyLevel.MEDIUM, ProblemStatus.NEEDS_REVISION, 46, 3, 2, true, "Kahn's BFS indegree topological sort; revisit DFS 3-color states.", today.minusDays(1)),
                    new DsaProblem(junior, "Coin Change", PracticePlatform.LEETCODE, null, DsaTopic.DYNAMIC_PROGRAMMING, DifficultyLevel.MEDIUM, ProblemStatus.NEEDS_REVISION, 50, 3, 2, true, "1D unbounded knapsack dp[amt]; struggled with base cases.", today)
            ));

            // Projects
            studentProjectRepository.saveAll(List.of(
                    new StudentProject(
                            junior,
                            "ElevateX Placement OS",
                            "Full-stack Spring Boot + JWT placement tracker with analytics engine and senior mentorship feedback loop.",
                            "Java, Spring Boot, JPA, MySQL, JavaScript",
                            "FULL_STACK",
                            "DEPLOYED",
                            "https://github.com/Darshan-7109/ElevateX",
                            "https://elevatex-demo.onrender.com",
                            "Computes live 5-pillar Placement Readiness Index across 15 relational tables",
                            true, true, true, true
                    ),
                    new StudentProject(
                            junior,
                            "Distributed Job Scheduler & Queue",
                            "Spring Boot worker pool with exponential backoff retries, dead-letter queue, and Redis locks.",
                            "Java, Spring Boot, Redis, Docker",
                            "BACKEND",
                            "COMPLETED",
                            "https://github.com/globalrider/task-scheduler",
                            "",
                            "Handled 1,200 async jobs/min in local load test",
                            true, false, false, true
                    ),
                    new StudentProject(
                            junior,
                            "AI Resume Keyword & Gap Matcher",
                            "Extracts JD requirements and matches missing portfolio skills for campus hiring drives.",
                            "Python, FastAPI, React, PostgreSQL",
                            "AI_ML",
                            "IN_PROGRESS",
                            "https://github.com/globalrider/resume-matcher",
                            "",
                            "",
                            false, false, false, false
                    )
            ));

            // Technical Skills
            technicalSkillRepository.saveAll(List.of(
                    new TechnicalSkill(junior, "Java", "LANGUAGES", 88, 92, today, "Core OOP, Streams, Collections, Concurrency"),
                    new TechnicalSkill(junior, "Spring Boot", "FRAMEWORKS", 82, 90, today.minusDays(1), "REST APIs, Spring Data JPA, JWT Security"),
                    new TechnicalSkill(junior, "MySQL", "DATABASES", 76, 85, today.minusDays(2), "Normalization, composite indexing, query tuning"),
                    new TechnicalSkill(junior, "JavaScript", "LANGUAGES", 72, 80, today.minusDays(1), "ES6+, Fetch API, DOM & SVG charts"),
                    new TechnicalSkill(junior, "Docker", "TOOLS_CLOUD", 60, 80, today.minusDays(4), "Multi-stage container builds"),
                    new TechnicalSkill(junior, "System Design", "CS_FUNDAMENTALS", 48, 78, today.minusDays(5), "Needs deeper practice in caching, sharding & rate limiting"),
                    new TechnicalSkill(junior, "React", "FRAMEWORKS", 62, 80, today.minusDays(6), "Hooks, component state")
            ));

            // Mock Interviews (upward trend, communication rubric slightly lower to trigger diagnostic insight!)
            mockInterviewRepository.saveAll(List.of(
                    new MockInterview(junior, null, "Peer Coding Round #1: Arrays & Strings", "Zoho", "DSA_CODING", "Karthik (Peer)", "PEER",
                            68, 65, 62, 54, "Good problem breakdown", "Spoke quietly while coding; skipped dry run", "Narrate edge cases before typing", false, today.minusDays(13)),
                    new MockInterview(junior, null, "Timed Core CS & DBMS Drill", "General Product", "CORE_CS", "Self Timed", "SELF_TIMED",
                            72, 70, 76, 58, "Strong SQL indexing knowledge", "Rushed normalization tradeoffs", "Practice 2-minute verbal explanations of ACID & locks", false, today.minusDays(10)),
                    new MockInterview(junior, senior1, "Senior Mentor DSA Round: Trees & Sliding Window", "Microsoft", "DSA_CODING", "Aravind R (SENIOR)", "SENIOR_MENTOR",
                            80, 78, 74, 66, "Clean iterative BFS/DFS and complexity analysis", "Talk through alternative approaches first", "Summarize time/space complexity clearly upfront", true, today.minusDays(6)),
                    new MockInterview(junior, alumni, "Amazon SDE-1 Verified Mock Loop", "Amazon", "FULL_LOOP", "Deepa M (ALUMNI)", "ALUMNI",
                            85, 82, 79, 68, "Strong modular Java code and clean helper extraction", "Communication under follow-up constraints can be tighter", "Use STAR structure for leadership questions + think aloud during coding", true, today.minusDays(3)),
                    new MockInterview(junior, null, "System Design & Coding Simulation", "Atlassian", "SYSTEM_DESIGN", "AI / Timed Loop", "AI_MOCK",
                            86, 84, 80, 71, "Solid API design and DB schema", "Need stronger caching invalidation analysis", "Review Redis eviction policies & consistent hashing", false, today.minusDays(1))
            ));

            // Aptitude Records
            aptitudeRecordRepository.saveAll(List.of(
                    new AptitudeRecord(junior, "Logical Puzzles & Syllogisms Set #1", "LOGICAL_REASONING", "Seating & Blood Relations", 20, 17, 18, 25, "Strong elimination speed", today.minusDays(11)),
                    new AptitudeRecord(junior, "CS Core OA: OS, DBMS & Networks", "CS_CORE_MCQ", "Deadlocks, B-Trees, TCP", 25, 21, 20, 25, "Review TCP congestion control formulas", today.minusDays(8)),
                    new AptitudeRecord(junior, "Logical Data Interpretation Mock", "LOGICAL_REASONING", "DI & Pattern Series", 20, 16, 19, 25, "Watch table unit conversions", today.minusDays(6)),
                    new AptitudeRecord(junior, "Verbal Comprehension & Grammar Drill", "VERBAL_ABILITY", "RC & Para-jumbles", 20, 15, 16, 20, "Good pace; check inference traps", today.minusDays(4)),
                    new AptitudeRecord(junior, "CS Core OA: OOP & Concurrency", "CS_CORE_MCQ", "Java Threads & Polymorphism", 20, 16, 15, 20, "Solid Java internals", today.minusDays(2)),
                    new AptitudeRecord(junior, "Quantitative Aptitude Timed Test #1", "QUANTITATIVE", "Probability & Permutations", 20, 12, 24, 25, "Slow on conditional probability and combinations", today.minusDays(1))
            ));

            // Personal Preparation Goals (Auto-synced + Manual)
            preparationGoalRepository.saveAll(List.of(
                    new PreparationGoal(junior, "Solve 40 Placement DSA Problems", "DSA", 40, 20, "problems", "HIGH", "DSA_SOLVED_TOTAL", today.plusDays(21)),
                    new PreparationGoal(junior, "Master 10 Dynamic Programming Patterns", "DSA", 10, 1, "problems", "HIGH", "DP_SOLVED", today.plusDays(14)),
                    new PreparationGoal(junior, "Ship 2 Proof-Verified Portfolio Projects", "PROJECTS", 2, 1, "projects", "HIGH", "PROJECTS_READY", today.plusDays(18)),
                    new PreparationGoal(junior, "Hit 80% Mock Interview Average", "MOCK_INTERVIEW", 80, 73, "%", "MEDIUM", "MOCK_AVG_SCORE", today.plusDays(25)),
                    new PreparationGoal(junior, "Complete System Design Case Studies", "SKILLS", 5, 3, "modules", "MEDIUM", "MANUAL", today.plusDays(12))
            ));

            log.info("ElevateX placement preparation database seeded successfully!");
        };
    }
}
