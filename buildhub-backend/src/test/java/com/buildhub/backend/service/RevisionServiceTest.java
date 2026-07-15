package com.buildhub.backend.service;

import com.buildhub.backend.dto.revision.RevisionRequest;
import com.buildhub.backend.dto.revision.RevisionResponse;
import com.buildhub.backend.entity.*;
import com.buildhub.backend.enums.RoleType;
import com.buildhub.backend.enums.StatutRevision;
import com.buildhub.backend.exception.BadRequestException;
import com.buildhub.backend.exception.ForbiddenException;
import com.buildhub.backend.repository.RevisionRepository;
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
 * Verifie la machine a etats de la revision (DS-01 du rapport de conception) :
 * PROPOSEE -> (APPROUVEE -> FUSIONNEE) | REJETEE, et que seuls les roles
 * habilites (Ingenieur/Chef de projet, Controleur technique) peuvent decider.
 */
@ExtendWith(MockitoExtension.class)
class RevisionServiceTest {

    @Mock private RevisionRepository revisionRepository;
    @Mock private UtilisateurRepository utilisateurRepository;
    @Mock private VersionService versionService;
    @Mock private NotificationService notificationService;
    @Mock private ProjectAccessService projectAccessService;

    @InjectMocks
    private RevisionService revisionService;

    private Utilisateur architecte;
    private Utilisateur ingenieur;
    private Projet projet;
    private Document document;
    private Version versionBase;
    private Version versionProposee;
    private UUID projetId;

    @BeforeEach
    void setUp() {
        projetId = UUID.randomUUID();

        Role roleArchitecte = Role.builder().id(UUID.randomUUID()).libelle(RoleType.ARCHITECTE).build();
        Role roleIngenieur = Role.builder().id(UUID.randomUUID()).libelle(RoleType.INGENIEUR_CHEF_PROJET).build();

        architecte = Utilisateur.builder().id(UUID.randomUUID()).nom("Ze").prenom("Franck").role(roleArchitecte).build();
        ingenieur = Utilisateur.builder().id(UUID.randomUUID()).nom("Nkomo").prenom("Aicha").role(roleIngenieur).build();

        projet = Projet.builder().id(projetId).nom("Residence Test").createur(ingenieur).build();
        document = Document.builder().id(UUID.randomUUID()).nom("Plan fondation").projet(projet).build();
        versionBase = Version.builder().id(UUID.randomUUID()).numero(1).hash("hashA").document(document).auteur(architecte).build();
        versionProposee = Version.builder().id(UUID.randomUUID()).numero(2).hash("hashB").document(document).auteur(architecte).build();
    }

    @Test
    void proposer_devrait_creer_une_revision_au_statut_PROPOSEE() {
        when(versionService.getVersionOrThrow(versionBase.getId())).thenReturn(versionBase);
        when(versionService.getVersionOrThrow(versionProposee.getId())).thenReturn(versionProposee);
        when(utilisateurRepository.findById(architecte.getId())).thenReturn(Optional.of(architecte));
        when(revisionRepository.save(any(Revision.class))).thenAnswer(inv -> inv.getArgument(0));

        RevisionRequest request = new RevisionRequest("Correction cotes", "desc", versionBase.getId(), versionProposee.getId());
        RevisionResponse response = revisionService.proposer(request, architecte.getId());

        assertThat(response.statut()).isEqualTo(StatutRevision.PROPOSEE);
        // L'auteur de la revision est aussi le createur du projet dans un autre test ;
        // ici l'auteur (architecte) differe du createur (ingenieur) : une notification part.
        verify(notificationService).notifier(eq(ingenieur), anyString());
    }

    @Test
    void approuver_par_un_role_non_habilite_devrait_etre_refuse() {
        Revision revision = revisionEnCoursDeProposition();
        when(revisionRepository.findById(revision.getId())).thenReturn(Optional.of(revision));
        doThrow(new ForbiddenException("Votre role sur ce projet ne permet pas cette action"))
                .when(projectAccessService).exiger(projetId, architecte.getId(),
                        RoleType.INGENIEUR_CHEF_PROJET, RoleType.CONTROLEUR_TECHNIQUE);

        assertThatThrownBy(() -> revisionService.approuver(revision.getId(), architecte.getId(), null))
                .isInstanceOf(ForbiddenException.class);

        verify(revisionRepository, never()).save(any());
    }

    @Test
    void approuver_par_un_role_habilite_devrait_fusionner_automatiquement() {
        Revision revision = revisionEnCoursDeProposition();
        when(revisionRepository.findById(revision.getId())).thenReturn(Optional.of(revision));
        when(utilisateurRepository.findById(ingenieur.getId())).thenReturn(Optional.of(ingenieur));
        when(revisionRepository.save(any(Revision.class))).thenAnswer(inv -> inv.getArgument(0));

        RevisionResponse response = revisionService.approuver(revision.getId(), ingenieur.getId(), "OK pour moi");

        assertThat(response.statut()).isEqualTo(StatutRevision.FUSIONNEE);
        assertThat(revision.getValidePar()).isEqualTo(ingenieur);
        verify(notificationService).notifier(eq(architecte), anyString());
    }

    @Test
    void approuver_une_revision_deja_fusionnee_devrait_echouer() {
        Revision revision = revisionEnCoursDeProposition();
        revision.setStatut(StatutRevision.FUSIONNEE);
        when(revisionRepository.findById(revision.getId())).thenReturn(Optional.of(revision));

        assertThatThrownBy(() -> revisionService.approuver(revision.getId(), ingenieur.getId(), null))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void rejeter_devrait_notifier_l_auteur_avec_le_motif() {
        Revision revision = revisionEnCoursDeProposition();
        when(revisionRepository.findById(revision.getId())).thenReturn(Optional.of(revision));
        when(utilisateurRepository.findById(ingenieur.getId())).thenReturn(Optional.of(ingenieur));
        when(revisionRepository.save(any(Revision.class))).thenAnswer(inv -> inv.getArgument(0));

        RevisionResponse response = revisionService.rejeter(revision.getId(), ingenieur.getId(), "Cotes non conformes");

        assertThat(response.statut()).isEqualTo(StatutRevision.REJETEE);
        verify(notificationService).notifier(eq(architecte), contains("Cotes non conformes"));
    }

    private Revision revisionEnCoursDeProposition() {
        return Revision.builder()
                .id(UUID.randomUUID())
                .titre("Correction cotes")
                .statut(StatutRevision.PROPOSEE)
                .versionBase(versionBase)
                .versionProposee(versionProposee)
                .auteur(architecte)
                .build();
    }
}
