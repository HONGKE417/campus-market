package com.example.campusmarket.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * 用户实体。口令只保存 PBKDF2 摘要；信用分为 0-150 的整数，随交易与评价变动。
 */
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "username"))
public class User {

    public static final String DEFAULT_CAMPUS = "대구가톨릭대학교 효성캠퍼스 (하양)";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String username;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(nullable = false, length = 32)
    private String nickname;

    @Column(length = 64)
    private String campus;

    @Column(length = 64)
    private String contact;

    @Column(nullable = false)
    private int creditScore = CreditPolicy.BASE_SCORE;

    @Column(nullable = false, length = 16)
    private String role = "USER";

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected User() {
        // JPA 需要无参构造
    }

    public User(String username, String passwordHash, String nickname, String campus) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.campus = campus;
    }

    /**
     * 信用分调整，限制在 [0,150]，避免异常数据把用户打到负分。
     */
    public void adjustCredit(int delta) {
        this.creditScore = CreditPolicy.apply(this.creditScore, delta);
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getCampus() {
        return campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public int getCreditScore() {
        return creditScore;
    }

    public String getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
