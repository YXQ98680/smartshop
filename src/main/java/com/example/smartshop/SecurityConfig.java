package com.example.smartshop;

import com.example.smartshop.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserMapper userMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/product/list", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/product/list").permitAll()
                        // 只有 admin 才能操作这些
                        .requestMatchers("/product/add", "/product/delete", "/category/**").hasRole("admin")
                        .anyRequest().authenticated()
                );
        return http.build();
    }

    @Bean
    public UserDetailsService users() {
        return username -> {
            String password = userMapper.findPasswordByUsername(username);
            // 从数据库取出真实的角色列表
            List<String> roles = userMapper.findRolesByUsername(username);

            // 去掉 ROLE_ 前缀（如果不处理，Spring Security 会报错）
            List<String> cleanedRoles = roles.stream()
                    .map(role -> role.replace("ROLE_", ""))
                    .toList();

            return User.withUsername(username)
                    .password(password)
                    .roles(cleanedRoles.toArray(new String[0]))
                    .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}