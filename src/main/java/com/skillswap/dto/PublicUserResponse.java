package com.skillswap.dto;

import com.skillswap.entity.User;

public class PublicUserResponse {

    private Long id;
    private String name;
    private String bio;

    public PublicUserResponse(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.bio = user.getBio();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBio() {
        return bio;
    }
}