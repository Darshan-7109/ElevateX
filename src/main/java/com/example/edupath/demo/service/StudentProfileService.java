package com.example.edupath.demo.service;

import com.example.edupath.demo.dto.StudentProfileDto;
import com.example.edupath.demo.dto.StudentSummaryDto;
import com.example.edupath.demo.model.Role;
import com.example.edupath.demo.model.StudentProfile;
import com.example.edupath.demo.model.User;
import com.example.edupath.demo.repository.StudentProfileRepository;
import com.example.edupath.demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentProfileService {

    private final CurrentUserResolver userResolver;
    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;

    public StudentProfileService(
            CurrentUserResolver userResolver,
            UserRepository userRepository,
            StudentProfileRepository profileRepository
    ) {
        this.userResolver = userResolver;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public StudentProfileDto getMyProfile(String email) {
        User user = userResolver.requireByEmail(email);
        StudentProfile profile = profileRepository.findById(user.getId())
                .orElseGet(() -> profileRepository.save(new StudentProfile(user)));
        return StudentProfileDto.fromEntities(user, profile);
    }

    public StudentProfileDto updateMyProfile(String email, StudentProfileDto dto) {
        User user = userResolver.requireByEmail(email);
        if (dto.getName() != null && !dto.getName().isBlank()) {
            user.setName(dto.getName().trim());
            userRepository.save(user);
        }

        StudentProfile profile = profileRepository.findById(user.getId())
                .orElseGet(() -> new StudentProfile(user));

        if (dto.getDepartment() != null) profile.setDepartment(dto.getDepartment().trim());
        if (dto.getCurrentSemester() != null) profile.setCurrentSemester(dto.getCurrentSemester());
        if (dto.getGraduationYear() != null) profile.setGraduationYear(dto.getGraduationYear());
        if (dto.getCgpa() != null) profile.setCgpa(dto.getCgpa());
        if (dto.getTargetRole() != null) profile.setTargetRole(dto.getTargetRole().trim());
        if (dto.getTargetCompanies() != null) profile.setTargetCompanies(dto.getTargetCompanies().trim());
        if (dto.getPreferredLanguage() != null) profile.setPreferredLanguage(dto.getPreferredLanguage().trim());
        if (dto.getGithubUrl() != null) profile.setGithubUrl(dto.getGithubUrl().trim());
        if (dto.getLeetcodeHandle() != null) profile.setLeetcodeHandle(dto.getLeetcodeHandle().trim());
        if (dto.getLinkedinUrl() != null) profile.setLinkedinUrl(dto.getLinkedinUrl().trim());
        if (dto.getResumeUrl() != null) profile.setResumeUrl(dto.getResumeUrl().trim());
        if (dto.getDailyStudyHoursGoal() != null) profile.setDailyStudyHoursGoal(dto.getDailyStudyHoursGoal());
        if (dto.getBio() != null) profile.setBio(dto.getBio().trim());

        StudentProfile saved = profileRepository.save(profile);
        return StudentProfileDto.fromEntities(user, saved);
    }

    @Transactional(readOnly = true)
    public List<StudentSummaryDto> listStudentsForMentors() {
        List<User> students = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.JUNIOR)
                .toList();

        Map<Long, StudentProfile> profileMap = profileRepository.findAll().stream()
                .collect(Collectors.toMap(StudentProfile::getStudentId, p -> p, (a, b) -> a));

        return students.stream().map(u -> {
            StudentProfile p = profileMap.get(u.getId());
            return new StudentSummaryDto(
                    u.getId(),
                    u.getRegNo(),
                    u.getName(),
                    u.getEmail(),
                    p != null ? p.getDepartment() : "Computer Science & Engineering",
                    p != null ? p.getCurrentSemester() : 5,
                    p != null ? p.getTargetRole() : "SDE-1"
            );
        }).toList();
    }
}
