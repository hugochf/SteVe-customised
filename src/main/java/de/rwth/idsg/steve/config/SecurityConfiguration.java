/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2025 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.multipart.support.MultipartFilter;

import static de.rwth.idsg.steve.SteveConfiguration.CONFIG;

/**
 * @author Sevket Goekay <sevketgokay@gmail.com>
 * @since 07.01.2015
 */
@Slf4j
@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class SecurityConfiguration {


    /**
     * MultipartFilter must be registered before Spring Security filters to allow CSRF token extraction
     * from multipart/form-data requests (file uploads). Without this, CSRF validation will fail on
     * multipart POST requests because Spring Security cannot access the _csrf parameter.
     */
    @Bean
    public FilterRegistrationBean<MultipartFilter> multipartFilter() {
        FilterRegistrationBean<MultipartFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new MultipartFilter());
        registrationBean.setOrder(Integer.MIN_VALUE); // Run first, before Spring Security
        return registrationBean;
    }

    /**
     * Password encoding changed with spring-security 5.0.0. We either have to use a prefix before the password to
     * indicate which actual encoder {@link DelegatingPasswordEncoder} should use [1, 2] or specify the encoder as we do.
     *
     * [1] https://spring.io/blog/2017/11/01/spring-security-5-0-0-rc1-released#password-storage-format
     * [2] {@link PasswordEncoderFactories#createDelegatingPasswordEncoder()}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return CONFIG.getAuth().getPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        final String prefix = CONFIG.getSpringManagerMapping();

        return http
            .authorizeHttpRequests(
                req -> req
                    .requestMatchers(
                        "/static/**",
                        CONFIG.getCxfMapping() + "/**",
                        WebSocketConfiguration.PATH_INFIX + "**"
                    ).permitAll()
                    .requestMatchers(prefix + "/**").hasAuthority("ADMIN")
                    .anyRequest().permitAll()
            )
            // SOAP stations are making POST calls for communication. even though the following path is permitted for
            // all access, there is a global default behaviour from spring security: enable CSRF for all POSTs.
            // we need to disable CSRF for SOAP paths explicitly.
            // Also disable CSRF for multipart form uploads (InstallCertificate) as CSRF token handling
            // with multipart/form-data can be problematic. The endpoint is already protected by authentication.
            // Also disable CSRF for AJAX endpoints that use JSON content type (extractHashData).
            .csrf(c -> c.ignoringRequestMatchers(
                CONFIG.getCxfMapping() + "/**",
                prefix + "/operations/v1.6/security/InstallCertificate",
                prefix + "/operations/v1.6/security/extractHashData"
            ))
            .formLogin(
                req -> req.loginPage(prefix + "/signin").permitAll()
            )
            .logout(
                req -> req.logoutUrl(prefix + "/signout")
            )
            .build();
    }

    @Bean
    @Order(0)
    public SecurityFilterChain demoApiFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/demo/**")
            .csrf(k -> k.disable())
            .sessionManagement(k -> k.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(k -> k.anyRequest().permitAll())
            .build();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain apiKeyFilterChain(HttpSecurity http, ApiAuthenticationManager apiAuthenticationManager) throws Exception {
        return http.securityMatcher(CONFIG.getApiMapping() + "/**")
            .csrf(k -> k.disable())
            .sessionManagement(k -> k.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilter(new BasicAuthenticationFilter(apiAuthenticationManager, apiAuthenticationManager))
            .authorizeHttpRequests(k -> k.anyRequest().authenticated())
            .build();
    }
}
