package com.example.paypls.entity;

import com.example.paypls.enums.LinkStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class LinkedAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long childId;

    private Long parentId;

    @Enumerated(EnumType.STRING)
    private LinkStatus status;

    private LocalDateTime pairingCodeExpiresAt;

    private LocalDateTime createdAt;

    private String pairingCode;
}
