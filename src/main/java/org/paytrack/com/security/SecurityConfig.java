package org.paytrack.com.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST, "/api/v1/customers")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER", "ACCOUNTANT")
                .requestMatchers(HttpMethod.PUT, "/api/v1/customers/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER", "ACCOUNTANT")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/customers/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/v1/customers/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER", "ACCOUNTANT", "COLLECTOR", "READ_ONLY")
                .requestMatchers(HttpMethod.POST, "/api/v1/recurring-templates/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER")
                .requestMatchers(HttpMethod.PUT, "/api/v1/recurring-templates/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/recurring-templates/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER")
                .requestMatchers(HttpMethod.GET, "/api/v1/recurring-templates/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER", "ACCOUNTANT", "READ_ONLY")
                .requestMatchers(HttpMethod.GET, "/api/v1/invoices/**")
                    .hasAnyRole("OWNER", "FINANCE_MANAGER", "ACCOUNTANT", "COLLECTOR", "READ_ONLY")
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder,
            @Value("${paytrack.security.owner-password}") String ownerPassword,
            @Value("${paytrack.security.finance-password}") String financePassword,
            @Value("${paytrack.security.accountant-password}") String accountantPassword,
            @Value("${paytrack.security.collector-password}") String collectorPassword,
            @Value("${paytrack.security.readonly-password}") String readonlyPassword) {

        if (ownerPassword.isBlank() || financePassword.isBlank()
                || accountantPassword.isBlank() || collectorPassword.isBlank()
                || readonlyPassword.isBlank()) {
            throw new IllegalStateException("All PayTrack user passwords must be configured.");
        }

        UserDetails owner = User.builder()
            .username("owner")
            .password(passwordEncoder.encode(ownerPassword))
            .roles("OWNER")
            .build();

        UserDetails finance = User.builder()
            .username("finance")
            .password(passwordEncoder.encode(financePassword))
            .roles("FINANCE_MANAGER")
            .build();

        UserDetails accountant = User.builder()
            .username("accountant")
            .password(passwordEncoder.encode(accountantPassword))
            .roles("ACCOUNTANT")
            .build();

        UserDetails collector = User.builder()
            .username("collector")
            .password(passwordEncoder.encode(collectorPassword))
            .roles("COLLECTOR")
            .build();

        UserDetails readonly = User.builder()
            .username("readonly")
            .password(passwordEncoder.encode(readonlyPassword))
            .roles("READ_ONLY")
            .build();

        return new InMemoryUserDetailsManager(owner, finance, accountant, collector, readonly);
    }
}
