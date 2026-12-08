package ma.ensaj.stages.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Pages accessibles sans connexion
                .requestMatchers("/", "/login", "/register/**", "/entreprises", "/tarifs",
                        "/css/**", "/js/**", "/images/**", "/uploads/logos/**", "/error").permitAll()
                // Chaque espace est réservé à un rôle
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/entreprise/**").hasRole("ENTREPRISE")
                .requestMatchers("/etudiant/**").hasRole("ETUDIANT")
                .requestMatchers("/responsable/**").hasRole("RESPONSABLE")
                // Tout le reste : il faut être connecté
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")                 // notre propre page de connexion
                .usernameParameter("email")          // nom du champ email dans le formulaire
                .passwordParameter("motDePasse")     // nom du champ mot de passe
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll());
        return http.build();
    }
}