package ma.ensaj.stages.service;

import ma.ensaj.stages.entity.NotificationUtilisateur;
import ma.ensaj.stages.entity.Role;
import ma.ensaj.stages.entity.Utilisateur;
import ma.ensaj.stages.repository.NotificationUtilisateurRepository;
import ma.ensaj.stages.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class NotificationUtilisateurServiceTest {

    @Test
    void creerPourRoleEnvoieUneNotificationAChaqueUtilisateurActifDuRole() {
        NotificationUtilisateurRepository notificationRepository = mock(NotificationUtilisateurRepository.class);
        UtilisateurRepository utilisateurRepository = mock(UtilisateurRepository.class);
        Utilisateur admin1 = new Utilisateur();
        Utilisateur admin2 = new Utilisateur();
        when(utilisateurRepository.findByRoleAndActifTrue(Role.ADMIN)).thenReturn(List.of(admin1, admin2));
        NotificationUtilisateurService service =
                new NotificationUtilisateurService(notificationRepository, utilisateurRepository);

        service.creerPourRole(Role.ADMIN, "Entreprise à valider", "/admin/entreprises");

        ArgumentCaptor<NotificationUtilisateur> captor = ArgumentCaptor.forClass(NotificationUtilisateur.class);
        verify(notificationRepository, times(2)).save(captor.capture());
        assertEquals(List.of(admin1, admin2),
                captor.getAllValues().stream().map(NotificationUtilisateur::getDestinataire).toList());
        assertEquals("Entreprise à valider", captor.getAllValues().get(0).getMessage());
        assertEquals("/admin/entreprises", captor.getAllValues().get(0).getLien());
    }
}
