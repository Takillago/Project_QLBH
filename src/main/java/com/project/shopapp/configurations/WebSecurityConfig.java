package com.project.shopapp.configurations;

import com.project.shopapp.filters.JwtTokenFilters;
import com.project.shopapp.models.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CorsConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.Arrays;
import java.util.List;

import static org.springframework.http.HttpMethod.*;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
@EnableWebMvc
public class WebSecurityConfig {
    private final JwtTokenFilters jwtTokenFilters;
    // Cấu hình bảo mật cho các API
    // Lọc các yêu cầu đến các API (quản lý quyền truy cập)
    // Quyền gì được phép truy cập
    @Value("${api.prefix}") // lấy giá trị từ application.properties
    private String apiPrefix;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        http
                .csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(jwtTokenFilters, UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(requests -> {
                    requests.requestMatchers(
                            String.format(("%s/Users/register"), apiPrefix),
                            String.format(("%s/Users/login"), apiPrefix),
                            String.format(("%s/Users/details"), apiPrefix)
                            )
                            .permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Users/details"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(GET,
                                    String.format(("%s/Roles**"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(GET,
                                    String.format(("%s/Brands**"), apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Brands/**"), apiPrefix)).permitAll()
                            .requestMatchers(PUT,
                                    String.format(("%s/Brands/**"), apiPrefix)).permitAll()
                            .requestMatchers(DELETE,
                                    String.format(("%s/Brands/**"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(GET,
                                    String.format(("%s/Categories**"), apiPrefix)).permitAll()
                            .requestMatchers(POST,
                                    String.format(("%s/Categories/**"), apiPrefix)).permitAll()
                            .requestMatchers(PUT,
                                    String.format(("%s/Categories/**"), apiPrefix)).permitAll()
                            .requestMatchers(DELETE,
                                    String.format(("%s/Categories/**"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(GET,
                                    String.format("%s/Products", apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format("%s/Products/**", apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Products/**"), apiPrefix)).permitAll()
                            .requestMatchers(POST,
                                    String.format(("%s/Products/**"), apiPrefix)).permitAll()
                            .requestMatchers(PUT,
                                    String.format(("%s/Products/**"), apiPrefix)).permitAll()
                            .requestMatchers(DELETE,
                                    String.format(("%s/Products/**"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(GET,
                                    String.format(("%s/Products/images/*"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(POST,
                                    String.format(("%s/Orders/**"), apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Orders**"), apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Orders/**"), apiPrefix)).permitAll()
                            .requestMatchers(PUT,
                                    String.format(("%s/Orders/**"), apiPrefix)).permitAll()
                            .requestMatchers(DELETE,
                                    String.format(("%s/Orders/**"), apiPrefix)).permitAll()
                            //
                            .requestMatchers(POST,
                                    String.format(("%s/Order_Details/**"), apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Order_Details**"), apiPrefix)).permitAll()
                            .requestMatchers(GET,
                                    String.format(("%s/Order_Details/**"), apiPrefix)).permitAll()
                            .requestMatchers(PUT,
                                    String.format(("%s/Order_Details/**"), apiPrefix)).permitAll()
                            .requestMatchers(DELETE,
                                    String.format(("%s/Order_Details/**"), apiPrefix)).permitAll()
//--------------------------------------------------------------------------------------------------------------
//                            .requestMatchers(GET,
//                                    String.format(("%s/Roles**"), apiPrefix)).permitAll()
//                            //
//                            .requestMatchers(GET,
//                                    String.format(("%s/Brands**"), apiPrefix)).permitAll()
//                            .requestMatchers(GET,
//                                    String.format(("%s/Brands/**"), apiPrefix)).permitAll()
//                            .requestMatchers(PUT,
//                                    String.format(("%s/Brands/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            .requestMatchers(DELETE,
//                                    String.format(("%s/Brands/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            //
//                            .requestMatchers(GET,
//                                    String.format(("%s/Categories**"), apiPrefix)).permitAll()
//                            .requestMatchers(POST,
//                                    String.format(("%s/Categories/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            .requestMatchers(PUT,
//                                    String.format(("%s/Categories/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            .requestMatchers(DELETE,
//                                    String.format(("%s/Categories/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            //
//                            .requestMatchers(GET,
//                                    String.format(("%s/Products**"), apiPrefix)).permitAll()
//                            .requestMatchers(GET,
//                                    String.format(("%s/Products/**"), apiPrefix)).permitAll()
//                            .requestMatchers(POST,
//                                    String.format(("%s/Products/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            .requestMatchers(PUT,
//                                    String.format(("%s/Products/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            .requestMatchers(DELETE,
//                                    String.format(("%s/Products/**"), apiPrefix)).hasAnyRole(Role.ADMIN)
//                            //
//                            .requestMatchers(POST,
//                                    String.format(("%s/Orders/**"), apiPrefix)).hasAnyRole(Role.USER)
//                            .requestMatchers(GET,
//                                    String.format(("%s/Orders**"), apiPrefix)).permitAll()
//                            .requestMatchers(GET,
//                                    String.format(("%s/Orders/**"), apiPrefix)).permitAll()
//                            .requestMatchers(PUT,
//                                    String.format(("%s/Orders/**"), apiPrefix)).hasRole(Role.ADMIN)
//                            .requestMatchers(DELETE,
//                                    String.format(("%s/Orders/**"), apiPrefix)).hasRole(Role.ADMIN)
//                            //
//                            .requestMatchers(POST,
//                                    String.format(("%s/Order_Details/**"), apiPrefix)).hasAnyRole(Role.USER)
//                            .requestMatchers(GET,
//                                    String.format(("%s/Order_Details**"), apiPrefix)).permitAll()
//                            .requestMatchers(GET,
//                                    String.format(("%s/Order_Details/**"), apiPrefix)).permitAll()
//                            .requestMatchers(PUT,
//                                    String.format(("%s/Order_Details/**"), apiPrefix)).hasRole(Role.ADMIN)
//                            .requestMatchers(DELETE,
//                                    String.format(("%s/Order_Details/**"), apiPrefix)).hasRole(Role.ADMIN)
//


                            .anyRequest().permitAll();

                })
        // Cấu hình cho phép truy cập vào các API không cần xác thực
                .csrf(AbstractHttpConfigurer::disable)
        ;
        // Cấu hình CORS
        // vì request ở đây là request từ Http chứ không phải là Https gửi lên server
        // nên server thấy không tin cậy nên nó chặn nên phải cấu hình CORS bật cho nó nhận các request
        http.cors(new Customizer<CorsConfigurer<HttpSecurity>>() {
            @Override
            public void customize(CorsConfigurer<HttpSecurity> httpSecurityCorsConfigurer) {
                CorsConfiguration configuration = new CorsConfiguration();
                configuration.setAllowedOriginPatterns(List.of("*")); // Cho phép mọi domain
                configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
                configuration.setAllowedHeaders(Arrays.asList("authorization", "content-type", "x-auth-token"));
                configuration.setExposedHeaders(List.of("x-auth-token"));
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", configuration);
                httpSecurityCorsConfigurer.configurationSource(source);
            }
        });
        return http.build();

    }
}
