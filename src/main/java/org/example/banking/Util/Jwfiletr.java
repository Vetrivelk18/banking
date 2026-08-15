package org.example.banking.Util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class Jwfiletr extends OncePerRequestFilter {

    @Autowired
    private Jwtutil Jwtutil;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authheader = request.getHeader("Authorization");

        //String authheader = request.getHeader("Authorization");

        System.out.println("Authorization Header: " + authheader);

        if (authheader != null && authheader.startsWith("Bearer ")) {

            String token = authheader.substring(7);

            System.out.println("Token received: " + token);

            boolean valid = Jwtutil.validatetoken(token);

            System.out.println("Token valid: " + valid);

            if (valid) {
                String email = Jwtutil.extractmail(token);

                System.out.println("Email from token: " + email);

                var auth = new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of()
                );

                SecurityContextHolder.getContext().setAuthentication(auth);

                System.out.println(
                        "Authenticated: " +
                                SecurityContextHolder.getContext().getAuthentication()
                );
            }
        }

        filterChain.doFilter(request, response);

    }
}
