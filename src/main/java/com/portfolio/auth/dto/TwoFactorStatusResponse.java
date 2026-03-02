package com.portfolio.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TwoFactorStatusResponse {
    private boolean enabled;
    private boolean configured;
}
