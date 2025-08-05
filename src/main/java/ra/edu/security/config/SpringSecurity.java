package ra.edu.security.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ra.edu.security.jwt.JWTAuthFilter;
import ra.edu.security.principal.UserDetailService;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class SpringSecurity {
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private UserDetailService customerDetailService;

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint(){
        return new JWTAuthenticationEntryPoint();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception{
        return configuration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(){
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(customerDetailService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return daoAuthenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JWTAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // ======= AUTH =======
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/auth/verify").authenticated()

                        // ======= USERS =======
                        .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/users/{id}").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/{id}").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/{id}/password").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/users/{id}/role").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/{id}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/users/status").authenticated()

                        // ======= COURSES =======
                        .requestMatchers(HttpMethod.GET, "/api/courses").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/courses/{courseId}").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/courses").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/{courseId}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/courses/{courseId}/status").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/courses/{courseId}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/courses/{courseId}/lessons").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/courses/{courseId}/lessons").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/courses/teacher/{teacherId}").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/courses/{courseId}/reviews").authenticated()

                        // ======= LESSONS =======
                        .requestMatchers(HttpMethod.POST, "/api/courses/{courseId}/lessons").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/lessons/{lessonId}").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/lessons").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/lessons/{lessonId}").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/lessons/{lessonId}/publish").hasAnyRole("TEACHER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/lessons/{lessonId}").hasAnyRole("TEACHER", "ADMIN")

                        // ======= ENROLLMENTS =======
                        .requestMatchers(HttpMethod.GET, "/api/enrollments").hasAnyRole("STUDENT","USER","ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/enrollments").hasAnyRole("STUDENT","USER","ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/enrollments/{enrollmentId}").hasAnyRole("STUDENT","USER","ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/enrollments/{enrollmentId}/complete_lesson/{lessonId}").hasAnyRole("STUDENT","USER","ADMIN")

                        // ======= REPORTS =======
                        .requestMatchers(HttpMethod.GET, "/api/reports/top_courses").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reports/student_progress/{studentId}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reports/teacher_courses_overview/{teacherId}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reports/revenue").hasRole("ADMIN")

                        // ======= NOTIFICATIONS =======
                        .requestMatchers(HttpMethod.GET, "/api/notifications").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/notifications/{notificationId}/read").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/notifications/{notificationId}").hasRole("ADMIN")

                        // ======= FALLBACK =======
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint())
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }




}