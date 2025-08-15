package com.project.shopapp.filters;

import com.project.shopapp.components.JwtTokenUtils;
import com.project.shopapp.models.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtTokenFilters extends OncePerRequestFilter{
    // vì biến ${api.prefix} chuyền thẳng $ không hiểu cú pháp
    // dùng @Value("${api.prefix}") để lấy giá trị
    @Value("${api.prefix}")
    private String apiPrefix;
    private final UserDetailsService userDetailsService;
    private final JwtTokenUtils jwtTokenUtil;
    //Lọc các yêu cầu đến các API (quản lý quyền truy cập)
    @Override
    protected void doFilterInternal(@NotNull HttpServletRequest request,
                                    @NotNull HttpServletResponse response,
                                    @NotNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // kiểm tra xem có bị chặn request không
//            if (CorsUtils.isPreFlightRequest(request)){
//                response.setStatus(HttpServletResponse.SC_OK);
//            }
            if (isBypassToken(request)){
                filterChain.doFilter(request, response); // bypass on the list
                return;
            }
            // nếu thằng nào yêu cầu có Token phải chèn Header vào
            final String authHeader = request.getHeader("Authorization");
            // kiểm tra xem có token không
            if (authHeader == null || !authHeader.startsWith("Bearer")){
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                return;
            }
            // nếu có token thì kiểm tra xem token có hợp lệ không
            // nếu hợp lệ thì chèn vào SecurityContextHolder
            // cắt Bearer trong token 7 ký tự
            final String token = authHeader.substring(7);
            final String phoneNumber = jwtTokenUtil.extractPhoneNumber(token);
            // kiểm tra xem token có hợp lệ không
            if (phoneNumber != null
                    && SecurityContextHolder.getContext().getAuthentication() == null){
                User userDetails = (User) userDetailsService.loadUserByUsername(phoneNumber);
                if (jwtTokenUtil.validateToken(token, userDetails)){
                    UsernamePasswordAuthenticationToken authenticationToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
            filterChain.doFilter(request, response);//bypass enable
        }catch (Exception e){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
        }
        //check if the request is a bypass token

    }
    private boolean isBypassToken(@NotNull HttpServletRequest request){
        // chỉ cho bypass các api
        final List<Pair<String, String>> bypassTokens = Arrays.asList(
                Pair.of(String.format("%s/Products", apiPrefix), "GET"),
                Pair.of(String.format("%s/Categories", apiPrefix), "GET"),
                Pair.of(String.format("%s/Orders", apiPrefix), "GET"),
                Pair.of(String.format("%s/Users/register", apiPrefix), "POST"),
                Pair.of(String.format("%s/Users/login", apiPrefix), "POST"),
                Pair.of(String.format("%s/Roles", apiPrefix), "GET")
        );
        for (Pair<String, String> bypassToken : bypassTokens){
            if (request.getServletPath().contains(bypassToken.getFirst()) &&
                    request.getMethod().equals(bypassToken.getSecond())){
                return true;
            }
        }
        return false;
    }
}
