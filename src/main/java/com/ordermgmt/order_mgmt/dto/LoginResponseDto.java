package com.ordermgmt.order_mgmt.dto;

public record LoginResponseDto(
        String token,
        String tokenType
) {}
