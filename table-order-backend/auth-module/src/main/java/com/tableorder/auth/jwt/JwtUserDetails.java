package com.tableorder.auth.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class JwtUserDetails {

    private final Long userId;
    private final Long storeId;
    private final String username;
    private final String role;
}
