package com.skillswap.dto;

public class MatchResponse {

    private Long userId;
    private String userName;
    private String skillName;
    private String skillType;

    public MatchResponse() {
    }

    public MatchResponse(Long userId, String userName,
                         String skillName, String skillType) {
        this.userId = userId;
        this.userName = userName;
        this.skillName = skillName;
        this.skillType = skillType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public String getSkillType() {
        return skillType;
    }

    public void setSkillType(String skillType) {
        this.skillType = skillType;
    }
}