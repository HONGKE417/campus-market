package com.example.campusmarket.user;

/**
 * 对外的用户视图，刻意不暴露 passwordHash。
 */
public record UserView(long id, String username, String nickname, String campus,
                       String contact, int creditScore, String role, long createdAt) {

    public static UserView from(User user) {
        return new UserView(user.getId(), user.getUsername(), user.getNickname(), user.getCampus(),
                user.getContact(), user.getCreditScore(), user.getRole(),
                user.getCreatedAt().toEpochMilli());
    }
}
