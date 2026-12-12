package ma.ensaj.stages.service;

import lombok.RequiredArgsConstructor;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = utilisateurRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable : " + email));

        return User.withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .roles(u.getRole().name())     // devient ROLE_ADMIN, ROLE_ETUDIANT...
                .disabled(!u.isActif())        // un compte désactivé ne peut pas se connecter
                .build();
    }
}