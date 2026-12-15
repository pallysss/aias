package com.aias.auth.service;

import com.aias.auth.domain.AuthUser;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Signs RS256 access tokens and publishes the matching public key as a JWK Set.
 * A fresh 2048-bit RSA key pair is generated at startup; restarting the service invalidates old tokens.
 */
@Service
public class JwtTokenService {

    public record IssuedToken(String value, long expiresInSeconds) {
    }

    private final RSAKey rsaKey;
    private final JWSSigner signer;
    private final String issuer;
    private final long expirationSeconds;

    public JwtTokenService(@Value("${aias.jwt.issuer}") String issuer,
                           @Value("${aias.jwt.expiration-seconds}") long expirationSeconds) throws JOSEException {
        this.issuer = issuer;
        this.expirationSeconds = expirationSeconds;
        this.rsaKey = new RSAKeyGenerator(2048)
                .keyID(UUID.randomUUID().toString())
                .keyUse(KeyUse.SIGNATURE)
                .algorithm(JWSAlgorithm.RS256)
                .generate();
        this.signer = new RSASSASigner(rsaKey);
    }

    public IssuedToken issue(AuthUser user) {
        try {
            Instant now = Instant.now();
            Instant expiry = now.plusSeconds(expirationSeconds);
            List<String> roles = user.roleList();

            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(issuer)
                    .subject(String.valueOf(user.getId()))
                    .claim("username", user.getUsername())
                    .claim("roles", roles)
                    .issueTime(Date.from(now))
                    .notBeforeTime(Date.from(now))
                    .expirationTime(Date.from(expiry))
                    .jwtID(UUID.randomUUID().toString())
                    .build();

            JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256)
                    .keyID(rsaKey.getKeyID())
                    .type(JOSEObjectType.JWT)
                    .build();

            SignedJWT jwt = new SignedJWT(header, claims);
            jwt.sign(signer);
            return new IssuedToken(jwt.serialize(), expirationSeconds);
        } catch (JOSEException e) {
            throw new IllegalStateException("Unable to sign JWT", e);
        }
    }

    /** The public JWK Set document served at /.well-known/jwks.json. */
    public Map<String, Object> publicJwkSet() {
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
