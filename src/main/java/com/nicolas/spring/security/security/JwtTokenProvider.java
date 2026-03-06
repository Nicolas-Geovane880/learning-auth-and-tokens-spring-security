package com.nicolas.spring.security.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.nicolas.spring.security.entity.Role;
import com.nicolas.spring.security.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import static com.nicolas.spring.security.constant.ErrorMessage.JWT_CREATION_INTERRUPTED;
import static com.nicolas.spring.security.constant.ErrorMessage.JWT_IS_INVALID;

@Service
public class JwtTokenProvider {

    private final Algorithm algorithm;

    protected JwtTokenProvider (@Value ("${security.jwt.token.secretKey:secretKey}") String secretKey) {
        this.algorithm = Algorithm.HMAC256(secretKey);
    }

    /*

    HOW IT WORKS?

    The Algorithm object is used to take some cryptography algorithm (in this case, uses the HMAC256)
    to create the token signature.

    WHAT IS THE TOKEN SIGNATURE?

    Is the last part of the token (X.Y.Z, the token is separated by 3 parts, the signature is the third (Z))

    The signature is used to check if the token is valid or not, or if the token was changed.


    The signature is created by a mathematical calculation, which is used the rest of the token (the X and Y parts)
    and the secret key.

    (If you have a token and change only one character from the token, the mathematical calculation used by the security system
    will reach other result, and invalidate the token).

    The secret key has to be a REAL secret, because if someone fetches the secret key by some way,
    he can create a valid signature, consequently valid tokens (and depending on how the system security was designed,
    he can access protected endpoints and do what he wants).

    The first part of the token (X) is the header of the request (some configurations) and the second (Z) is the
    payload (payload carries some important contents, like the user identifier (the payload is assigned in the token creation))

    When we have the X and Z parts (header and payload), we merge then by a dot (X.Z) and code it using the base64URL algorithm,
    in turn, returns the header and payload coded (CodedX.CodedY, basically turn them into
    alphabetic soup -> uHJi1dd4f.J8CNjs7ja, but still in pure text).

    In the end, the HMAC256 algorithm will use the secret key to create the signature and set it in the third part of the token.

    OBS:

    Never let sensitive data in the payloads, because it still is pure text, someone just has to apply the base64URL again to
    decode the token and see what the payload was carrying (if he has the token).

    Never let the secret key in public, it has to be really secret

    */

    public String generateAccessToken (User user, Instant expiresAt) {
        try {
            return JWT.create()
                    .withIssuer("auth-api") //Issuer represents where the token was generated, facilitating microservices,
                                            // or system with more tokens generators to check where the token comes from

                    .withSubject(String.valueOf(user.getId())) //The subject is the user identifier, in this case, is the user id (I can get the person by the user)

                    .withClaim("roles", user.getRoles().stream().map(Role::getAuthority).toList()) //Claim is additional information about the user, is this case, him roles
                    .withClaim("person_id", user.getPerson().getId())
                    .withExpiresAt(expiresAt) //ExpiresAt is when the token
                                                                                                                // Will expires
                    .sign(this.algorithm); //In the end, the sign method will generate the signature and return the token
        } catch (JWTCreationException e) {
            throw new JWTCreationException("", e);
        }
    }

    public String generateRefreshToken (User user, Instant expiresAt) {
        try {
            return JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(String.valueOf(user.getId()))
                    .withExpiresAt(expiresAt)
                    .sign(this.algorithm);
        } catch (JWTCreationException e) {
            throw new JWTCreationException(JWT_CREATION_INTERRUPTED, e);
        }
    }

    public String validateToken (String token) {
        try {
            return JWT.require(this.algorithm)
                    .withIssuer("auth-api") //Check if the token comes from the expected place
                    .build()
                    .verify(token) //Decode the token and verify it (if it is expired or violated)
                    .getSubject(); //Return the subject (email) to facilitate the securityFilter to loads the user
        } catch (JWTVerificationException e) {
            throw new JWTVerificationException(JWT_IS_INVALID);
        }
    }


    public DecodedJWT validateAndGetToken (String token) throws JWTVerificationException {
        return JWT.require(this.algorithm)
                .withIssuer("auth-api")
                .build()
                .verify(token);
    }
}
