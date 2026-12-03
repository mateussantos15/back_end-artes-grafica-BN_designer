package com.bndesigner.service.security;

import org.springframework.security.core.Authentication;

public interface JwtService {

    String gerarToken(Authentication authentication);

}