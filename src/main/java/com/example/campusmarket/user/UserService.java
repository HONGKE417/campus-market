package com.example.campusmarket.user;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    @Transactional
    public UserView updateProfile(User user, String nickname, String campus, String contact) {
        User managed = users.findById(user.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
        if (nickname != null) {
            managed.setNickname(nickname);
        }
        if (campus != null) {
            managed.setCampus(campus);
        }
        if (contact != null) {
            managed.setContact(contact);
        }
        return UserView.from(managed);
    }
}
