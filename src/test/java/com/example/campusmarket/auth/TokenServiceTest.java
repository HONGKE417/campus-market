package com.example.campusmarket.auth;

import com.example.campusmarket.common.BusinessException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {

    private static final String SECRET = "unit-test-secret-0123456789abcdef";

    private final TokenService tokenService = new TokenService(SECRET, 60);

    @Test
    void issuedTokenCarriesUserId() {
        String token = tokenService.issue(42L);
        assertEquals(42L, tokenService.verify(token));
    }

    @Test
    void tamperedSignatureIsRejected() {
        String token = tokenService.issue(7L);
        int dot = token.indexOf('.');
        char first = token.charAt(dot + 1);
        String tampered = token.substring(0, dot + 1) + (first == 'A' ? 'B' : 'A') + token.substring(dot + 2);

        assertThrows(BusinessException.class, () -> tokenService.verify(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        TokenService shortLived = new TokenService(SECRET, -1);
        String token = shortLived.issue(1L);

        assertThrows(BusinessException.class, () -> shortLived.verify(token));
    }

    @Test
    void malformedTokensAreRejected() {
        assertThrows(BusinessException.class, () -> tokenService.verify(null));
        assertThrows(BusinessException.class, () -> tokenService.verify(""));
        assertThrows(BusinessException.class, () -> tokenService.verify("no-dot-here"));
        assertThrows(BusinessException.class, () -> tokenService.verify("abc."));
    }
}
