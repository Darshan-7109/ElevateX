package com.example.edupath.demo.dto;

public class StudentSummaryDto {

    private Long userId;
    private String regNo;
    private String name;
    private String email;
    private String department;
    private Integer currentSemester;
    private String targetRole;

    public StudentSummaryDto() {}

    public StudentSummaryDto(Long userId, String regNo, String name, String email, String department, Integer currentSemester, String targetRole) {
        this.userId = userId;
        this.regNo = regNo;
        this.name = name;
        this.email = email;
        this.department = department;
        this.currentSemester = currentSemester;
        this.targetRole = targetRole;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(Integer currentSemester) { this.currentSemester = currentSemester; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
}
