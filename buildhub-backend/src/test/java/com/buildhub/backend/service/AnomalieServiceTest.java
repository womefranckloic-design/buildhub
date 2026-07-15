package com.buildhub.backend.service;

import com.buildhub.backend.dto.anomalie.AnomalieRequest;
import com.buildhub.backend.dto.anomalie.AnomalieResponse;
import com.buildhub.backend.entity.*;
import com.buildhub.backend.enums.Priorite;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.enums.StatutAnomalie;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.exception.ForbiddenException;
import com.buildhub.backend.repository.AnomalieRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.UtilisateurRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Verifie le cycle de vie d'une anomalie de chantier (DS-02 du rapport de
 * conception) : OUVERTE -> ASSIGNEE -> EN_COURS -> CLOTUREE, et que seuls
 * les roles habilites peuvent assigner/cloturer.
 */
@ExtendWith(MockitoExtension.class)
class AnomalieServiceTest {

    @Mock private AnomalieRepository anomalieRepository;
    @Mock private ProjetRepository projetRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private NotificationService notificationService;
    @Mock private ProjectAccessService projectAccessService;

    @InjectMocks
    private AnomalieService anomalieService;

    private Utilisateur chefChantier;
    private Utilisateur ingenieur;
    private Projet projet;
    private UUID projetId;

    @BeforeEach
    void setUp() {
        projetId = UUID.randomUUID();
        Role roleChef = Role.builder().id(UUID.randomUUID()).libelle(RoleType.CHEF_CHANTIER).build();
        Role roleIngenieur = Role.builder().id(UUID.randomUUID()).libelle(RoleType.INGENIEUR_CHEF_PROJET).build();

        chefChantier = Utilisateur.builder().id(UUID.randomUUID()).nom("Mbarga").prenom("Paul").role(roleChef).build();
        ingenieur = Utilisateur.builder().id(UUID.randomUUID()).nom("Nkomo").prenom("Aicha").role(roleIngenieur).build();
        projet = Projet.builder().id(projetId).nom("Residence Test").createur(ingenieur).build();
    }

    @Test
    void signaler_devrait_creer_une_anomalie_ouverte_avec_priorite_par_defaut() {
        when(projetRepository.findById(projetId)).thenReturn(Optional.of(projet));
        when(utilisateurRepository.findById(chefChantier.getId())).thenReturn(Optional.of(chefChantier));
        when(anomalieRepository.save(any(Anomalie.class))).thenAnswer(inv -> inv.getArgument(0));

        AnomalieRequest request = new AnomalieRequest("Fissure poteau B3", "desc", projetId, null, 12.0, 45.0, null);
        AnomalieResponse response = anomalieService.signaler(request, chefChantier.getId());

        assertThat(response.statut()).isEqualTo(StatutAnomalie.OUVERTE);
        assertThat(response.priorite()).isEqualTo(Priorite.MOYENNE);
        verify(notificationService).notifier(eq(ingenieur), anyString());
    }

    @Test
    void assigner_par_un_chef_de_chantier_devrait_etre_refuse() {
        Anomalie anomalie = anomalieOuverte();
        when(anomalieRepository.findById(anomalie.getId())).thenReturn(Optional.of(anomalie));
        doThrow(new ForbiddenException("Role non autorise"))
                .when(projectAccessService).exiger(projetId, chefChantier.getId(), RoleType.INGENIEUR_CHEF_PROJET);

        assertThatThrownBy(() -> anomalieService.assigner(anomalie.getId(), ingenieur.getId(), chefChantier.getId()))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void assigner_par_l_ingenieur_devrait_passer_l_anomalie_a_ASSIGNEE() {
        Anomalie anomalie = anomalieOuverte();
        when(anomalieRepository.findById(anomalie.getId())).thenReturn(Optional.of(anomalie));
        when(utilisateurRepository.findById(chefChantier.getId())).thenReturn(Optional.of(chefChantier));
        when(anomalieRepository.save(any(Anomalie.class))).thenAnswer(inv -> inv.getArgument(0));

        AnomalieResponse response = anomalieService.assigner(anomalie.getId(), chefChantier.getId(), ingenieur.getId());

        assertThat(response.statut()).isEqualTo(StatutAnomalie.ASSIGNEE);
        assertThat(response.assigneANomComplet()).contains("Paul");
        verify(notificationService).notifier(eq(chefChantier), anyString());
    }

    @Test
    void cloturer_une_anomalie_deja_cloturee_devrait_echouer() {
        Anomalie anomalie = anomalieOuverte();
        anomalie.setStatut(StatutAnomalie.CLOTUREE);
        when(anomalieRepository.findById(anomalie.getId())).thenReturn(Optional.of(anomalie));

        assertThatThrownBy(() -> anomalieService.cloturer(anomalie.getId(), ingenieur.getId()))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void cloturer_devrait_notifier_la_personne_ayant_signale_l_anomalie() {
        Anomalie anomalie = anomalieOuverte();
        when(anomalieRepository.findById(anomalie.getId())).thenReturn(Optional.of(anomalie));
        when(anomalieRepository.save(any(Anomalie.class))).thenAnswer(inv -> inv.getArgument(0));

        AnomalieResponse response = anomalieService.cloturer(anomalie.getId(), ingenieur.getId());

        assertThat(response.statut()).isEqualTo(StatutAnomalie.CLOTUREE);
        assertThat(response.dateCloture()).isNotNull();
        verify(notificationService).notifier(eq(chefChantier), anyString());
    }

    private Anomalie anomalieOuverte() {
        return Anomalie.builder()
                .id(UUID.randomUUID())
                .titre("Fissure poteau B3")
                .statut(StatutAnomalie.OUVERTE)
                .priorite(Priorite.MOYENNE)
                .projet(projet)
                .signalePar(chefChantier)
                .build();
    }
}
