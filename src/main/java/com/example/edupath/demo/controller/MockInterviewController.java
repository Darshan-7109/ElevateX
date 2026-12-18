package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.MockInterviewDto;
import com.example.edupath.demo.service.MockInterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/mock-interviews")
public class MockInterviewController {

    private final MockInterviewService mockService;

    public MockInterviewController(MockInterviewService mockService) {
        this.mockService = mockService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MockInterviewDto>>> listMyInterviews(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Mock interview records retrieved", mockService.listMyInterviews(authentication.getName())));
    }

    @GetMapping("/mentor-history")
    @PreAuthorize("hasAnyRole('SENIOR', 'ALUMNI', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<MockInterviewDto>>> listMentorEvaluations(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Mentor evaluations retrieved", mockService.listMentorEvaluations(authentication.getName())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MockInterviewDto>> logMockInterview(
            Authentication authentication,
            @Valid @RequestBody MockInterviewDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Mock interview logged", mockService.createSelfLogged(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/mentor-evaluate")
    @PreAuthorize("hasAnyRole('SENIOR', 'ALUMNI', 'ADMIN')")
    public ResponseEntity<ApiResponse<MockInterviewDto>> mentorEvaluate(
            Authentication authentication,
            @Valid @RequestBody MockInterviewDto request
    ) {
        return new ResponseEntity<>(
                ApiResponse.success("Verified mentor mock evaluation submitted", mockService.submitMentorEvaluation(authentication.getName(), request)),
                HttpStatus.CREATED
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInterview(
            @PathVariable Long id,
            Authentication authentication
    ) {
        mockService.deleteInterview(authentication.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Mock interview deleted", null));
    }
}
