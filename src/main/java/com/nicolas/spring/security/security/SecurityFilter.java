package com.nicolas.spring.security.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.nicolas.spring.security.dto.UserIdentifiersDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import java.io.IOException;
import java.util.List;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;

    private final HandlerExceptionResolver exceptionResolver;

    public SecurityFilter (JwtTokenProvider tokenProvider,
                           @Qualifier (value = "handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.tokenProvider = tokenProvider;
        this.exceptionResolver = exceptionResolver;
    }

    /*
    HOW IT WORKS?

    This class extends OncePerRequestFilter able the SecurityContextHolder holds different objects per request

    The method doFilterInternal only makes effect when the user is authenticated and the system has to check if the
    token is valid or expired

    Basically, it takes the token from the request header, extract the subject from the token with the validateToken method
    (the method was created by me and designed to return the token subject, or an empty string when something goes wrong)

    The subject was designed to carry the user email, which is a mean to find the requested user saved credentials in the db

    When we find the User, it creates a UserDetails object that is used to generate an authentication object, which carries
    some important values, like the principal object (in this case, the UserDetails object, in turn, is a User object).
    The user roles list, that is the most important value carried by the authentication (in my opinion), because it
    permits the authenticated User (inside the authentication) to access all protected endpoints (by role, obviously)

    When we have a user authenticated object (technically, an authentication object authenticated), we set it inside the
    SecurityContextHolder, their part holds the user.

    WHAT HAPPENS IF THIS CLASS DOESN'T EXTEND OncePerRequestFilter CLASS?

    In my see if it happens, the SecurityContextHolder loses their user turnover, and became more difficult to set
    authentications inside it.

    Without the filter per request, the filter is triggered (get in contact with database) by any redirect inside the system, wasting memory with no real cause

    This Class (OncePerRequestFilter) lets us hold the found user from the db inside the SecurityContextHolder and easy
    to get and make anything with him (get the object from the controller, get the identifier and get data from the db, etc.)

    */

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = retrieveToken(request);

        if (token != null) {
            try {
                DecodedJWT decodedToken = tokenProvider.validateAndGetToken(token);

                Long userId = Long.parseLong(decodedToken.getSubject());
                Long personId = decodedToken.getClaim("person_id").asLong();
                List<SimpleGrantedAuthority> roles = decodedToken.getClaim("roles")
                        .asList(String.class)
                        .stream()
                        .map(SimpleGrantedAuthority::new)
                        .toList();

                UserIdentifiersDTO identifiersDTO = new UserIdentifiersDTO(userId, personId);

                Authentication authentication = new UsernamePasswordAuthenticationToken(identifiersDTO, null, roles);
                SecurityContextHolder.getContext().setAuthentication(authentication);

            } catch (JWTVerificationException e) {
                exceptionResolver.resolveException(request, response, null, e);

                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    /*

    This method carries about to get the Token from the request header.

    The token pattern in the header is: Bearer Tjk98j21SDCsc...

    The method just takes out the 'Bearer ' and gets only the token

     */
    private String retrieveToken (HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");

        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.replace("Bearer ", "");
        }
        return null;
    }
}
