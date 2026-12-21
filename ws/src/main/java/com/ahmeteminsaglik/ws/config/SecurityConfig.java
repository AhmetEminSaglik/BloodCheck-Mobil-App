package com.ahmeteminsaglik.ws.config;

import com.ahmeteminsaglik.ws.model.enums.EnumAuthority;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * URL seviyesinde rol kontrolu burada; kaydin sahibine gore kontrol
 * (hasta sadece kendi verisi, doktor sadece kendi hastalari) controller'lardaki
 * {@code @PreAuthorize("@ownership...")} ifadeleriyle yapilir.
 */
@EnableWebSecurity
@EnableMethodSecurity
@Configuration
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final List<String> allowedOrigins;

    public SecurityConfig(JwtFilter jwtFilter,
                          @Value("${app.cors.allowed-origins:https://bloodcheck.aesaglik.com,http://localhost:3000}") List<String> allowedOrigins) {
        this.jwtFilter = jwtFilter;
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        final String patient = EnumAuthority.ROLE_PATIENT.getName();
        final String doctor = EnumAuthority.ROLE_DOCTOR.getName();
        final String admin = EnumAuthority.ROLE_ADMIN.getName();

        http.cors(cors -> cors.configurationSource(corsConfigurationSource()));

        http.authorizeHttpRequests(configurer -> configurer
                        .requestMatchers("/", "/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/login").permitAll()
                        // Web ana sayfasi ozeti ve giris yapmadan hesap silme
                        .requestMatchers(HttpMethod.GET, "/public/summary", "/public/db-reset-status").permitAll()
                        .requestMatchers(HttpMethod.POST, "/public/account/delete").permitAll()
                        .requestMatchers("/db", "/db/**").hasRole(admin)
                        // Tum listeyi donen endpoint'ler sadece admin'e acik
                        .requestMatchers(HttpMethod.GET, "/patients", "/users", "/users/time/minutes/*", "/timers", "/bloodresults").hasRole(admin)
                        .requestMatchers("/patients", "/patients/**").hasRole(patient)
                        .requestMatchers("/bloodresults", "/bloodresults/**").hasRole(patient)
                        .requestMatchers("/timers", "/timers/**").hasRole(patient)
                        .requestMatchers("/firebase/**").hasRole(patient)
                        .requestMatchers(HttpMethod.GET, "/doctors/*").hasRole(patient)
                        .requestMatchers("/doctors", "/doctors/**").hasRole(doctor)
                        .requestMatchers("/admins", "/admins/**").hasRole(admin)
                        .requestMatchers("/users/**").hasAnyRole(patient, admin)
                        .anyRequest().authenticated()
                )
                .logout(LogoutConfigurer::permitAll)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        http.exceptionHandling(e -> e
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler((request, response, ex) -> response.sendError(HttpStatus.FORBIDDEN.value())));

        http.csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
