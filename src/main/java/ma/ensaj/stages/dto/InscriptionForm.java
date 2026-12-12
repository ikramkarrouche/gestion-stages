package ma.ensaj.stages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import ma.ensaj.stages.entity.Role;

@Getter
@Setter
public class InscriptionForm {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "6 caractères minimum")
    private String motDePasse;

    @NotBlank(message = "Confirmez le mot de passe")
    private String confirmation;

    private String telephone;

    @NotNull(message = "Choisissez un type de compte")
    private Role role = Role.ETUDIANT;

    private String nomEntreprise;   // obligatoire seulement si role = ENTREPRISE
}