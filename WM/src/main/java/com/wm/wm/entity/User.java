package com.wm.wm.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(
            name = "community_id",
            nullable = true
    )
    private Community community;

    @Column(
            name = "full_name",
            nullable = false
    )
    private String fullName;

    @Column(
            name = "email",
            nullable = false,
            unique = true
    )
    private String email;

    @Column(name = "mobile")
    private String mobile;
    @JsonIgnore
    @Column(name = "password")
    private String password;

    @Column(
            name = "role",
            nullable = false
    )
    private String role;

    @Column(name = "flat_number")
    private String flatNumber;

    @Column(name = "meter_number")
    private String meterNumber;

    @Column(name = "enabled")
    private Boolean enabled = true;

    @Column(
            name = "verification_status",
            nullable = false
    )
    private String verificationStatus = "APPROVED";

    @JsonIgnore
    @Column(name = "invitation_token")
    private String invitationToken;
    private String resetPasswordToken;

    private java.time.LocalDateTime resetPasswordTokenExpiry;


}