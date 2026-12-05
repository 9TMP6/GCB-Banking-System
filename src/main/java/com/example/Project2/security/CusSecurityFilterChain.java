package com.example.Project2.security;

import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CusSecurityFilterChain extends OncePerRequestFilter {
    private final JWTService jwtService;
    private final CusUserDetailService cusUserDetailService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = auth.substring(7);
        if (jwtService.isvalidateToken(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            String numberAccount = jwtService.extractNumberAccount(token);
            String role = jwtService.extractRole(token);
            UserDetails user = cusUserDetailService.loadUserByUsername(numberAccount);
            if (!user.getUsername().equals(numberAccount))
                throw new MyException(APIResponseCode.TOKEN_UNVALIDATE.getCode(), "Token's UserName is unvalidate!");
            List<SimpleGrantedAuthority> authorityList = List.of(new SimpleGrantedAuthority("ROLE_" + role));
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(user, null, authorityList);
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
        filterChain.doFilter(request, response);
    }
}
