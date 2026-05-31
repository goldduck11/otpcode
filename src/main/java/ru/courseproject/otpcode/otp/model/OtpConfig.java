package ru.courseproject.otpcode.otp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "otp_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpConfig {

    @Id
    @JsonIgnore
    @Column(nullable = false)
    private Boolean id;

    @Column(name = "code_length", nullable = false)
    private int codeLength;

    @Column(name = "expiry_seconds", nullable = false)
    private int expirySeconds;
}
