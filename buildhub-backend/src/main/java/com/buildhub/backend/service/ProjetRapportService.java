package com.buildhub.backend.service;

import com.buildhub.backend.entity.Anomalie;
import com.buildhub.backend.entity.Projet;
import com.buildhub.backend.entity.Revision;
import com.buildhub.backend.entity.Tache;
import com.buildhub.backend.enums.StatutAnomalie;
import com.buildhub.backend.enums.StatutTache;
import com.buildhub.backend.exception.ResourceNotFoundException;
import com.buildhub.backend.repository.AnomalieRepository;
import com.buildhub.backend.repository.DocumentRepository;
import com.buildhub.backend.repository.ProjetRepository;
import com.buildhub.backend.repository.RevisionRepository;
import com.buildhub.backend.repository.TacheRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Genere un rapport de synthese PDF pour un projet (besoin BF-21 du rapport
 * de conception) : avancement des taches, anomalies ouvertes/cloturees,
 * dernieres revisions. Utilise OpenPDF (fork maintenu d'iText 4, licence LGPL/MPL).
 */
@Service
@RequiredArgsConstructor
public class ProjetRapportService {

    private static final Color BLEU = new Color(0x1F, 0x43, 0x68);
    private static final Color GRIS = new Color(0x6B, 0x72, 0x80);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ProjetRepository projetRepository;
    private final DocumentRepository documentRepository;
    private final AnomalieRepository anomalieRepository;
    private final TacheRepository tacheRepository;
    private final RevisionRepository revisionRepository;

    @Transactional(readOnly = true)
    public byte[] genererRapport(UUID projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet introuvable : " + projetId));

        List<Anomalie> anomalies = anomalieRepository.findByProjetId(projetId);
        List<Tache> taches = tacheRepository.findByProjetId(projetId);
        List<Revision> revisions = revisionRepository.findByVersionBaseDocumentProjetId(projetId);
        int nbDocuments = documentRepository.findByProjetId(projetId).size();

        try {
            Document pdf = new Document(PageSize.A4, 50, 50, 60, 50);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(pdf, out);
            pdf.open();

            Font titre = new Font(Font.HELVETICA, 20, Font.BOLD, BLEU);
            Font sousTitre = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS);
            Font section = new Font(Font.HELVETICA, 13, Font.BOLD, BLEU);
            Font normal = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
            Font entete = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);

            pdf.add(new Paragraph("BuildHub — Rapport de projet", titre));
            pdf.add(new Paragraph("Genere le " + java.time.LocalDateTime.now().format(FMT), sousTitre));
            pdf.add(Chunk.NEWLINE);

            pdf.add(new Paragraph(projet.getNom(), new Font(Font.HELVETICA, 16, Font.BOLD, Color.DARK_GRAY)));
            if (projet.getLocalisation() != null) {
                pdf.add(new Paragraph(projet.getLocalisation(), normal));
            }
            if (projet.getDescription() != null && !projet.getDescription().isBlank()) {
                pdf.add(new Paragraph(projet.getDescription(), normal));
            }
            pdf.add(Chunk.NEWLINE);

            // ---- Indicateurs cles ----
            long anomaliesOuvertes = anomalies.stream().filter(a -> a.getStatut() != StatutAnomalie.CLOTUREE).count();
            long anomaliesCloturees = anomalies.size() - anomaliesOuvertes;
            long tachesTerminees = taches.stream().filter(t -> t.getStatut() == StatutTache.TERMINEE).count();

            PdfPTable indicateurs = new PdfPTable(4);
            indicateurs.setWidthPercentage(100);
            ajouterIndicateur(indicateurs, "Documents", String.valueOf(nbDocuments), entete, normal);
            ajouterIndicateur(indicateurs, "Anomalies ouvertes", String.valueOf(anomaliesOuvertes), entete, normal);
            ajouterIndicateur(indicateurs, "Anomalies cloturees", String.valueOf(anomaliesCloturees), entete, normal);
            ajouterIndicateur(indicateurs, "Taches terminees", tachesTerminees + " / " + taches.size(), entete, normal);
            pdf.add(indicateurs);
            pdf.add(Chunk.NEWLINE);

            // ---- Anomalies ouvertes ----
            pdf.add(new Paragraph("Anomalies ouvertes", section));
            pdf.add(new Paragraph(" ", normal));
            List<Anomalie> ouvertes = anomalies.stream()
                    .filter(a -> a.getStatut() != StatutAnomalie.CLOTUREE)
                    .sorted(Comparator.comparing(Anomalie::getDateSignalement).reversed())
                    .toList();
            if (ouvertes.isEmpty()) {
                pdf.add(new Paragraph("Aucune anomalie ouverte.", normal));
            } else {
                PdfPTable table = new PdfPTable(new float[]{3, 1.3f, 1.3f, 2});
                table.setWidthPercentage(100);
                enteteTable(table, entete, "Titre", "Priorite", "Statut", "Signalee par");
                for (Anomalie a : ouvertes) {
                    table.addCell(cell(a.getTitre(), normal));
                    table.addCell(cell(a.getPriorite().name(), normal));
                    table.addCell(cell(a.getStatut().name(), normal));
                    table.addCell(cell(a.getSignalePar().getPrenom() + " " + a.getSignalePar().getNom(), normal));
                }
                pdf.add(table);
            }
            pdf.add(Chunk.NEWLINE);

            // ---- Dernieres revisions ----
            pdf.add(new Paragraph("Dernieres revisions", section));
            pdf.add(new Paragraph(" ", normal));
            List<Revision> dernieres = revisions.stream()
                    .sorted(Comparator.comparing(Revision::getDateCreation).reversed())
                    .limit(10)
                    .toList();
            if (dernieres.isEmpty()) {
                pdf.add(new Paragraph("Aucune revision proposee.", normal));
            } else {
                PdfPTable table = new PdfPTable(new float[]{3, 1.5f, 2, 2});
                table.setWidthPercentage(100);
                enteteTable(table, entete, "Titre", "Statut", "Auteur", "Date");
                for (Revision r : dernieres) {
                    table.addCell(cell(r.getTitre(), normal));
                    table.addCell(cell(r.getStatut().name(), normal));
                    table.addCell(cell(r.getAuteur().getPrenom() + " " + r.getAuteur().getNom(), normal));
                    table.addCell(cell(r.getDateCreation().format(FMT), normal));
                }
                pdf.add(table);
            }

            pdf.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Echec de generation du rapport PDF : " + e.getMessage(), e);
        }
    }

    private void ajouterIndicateur(PdfPTable table, String label, String valeur, Font entete, Font normal) {
        Font labelFont = new Font(Font.HELVETICA, 8, Font.NORMAL, new Color(0xDC, 0xEA, 0xF5));
        Font valeurFont = new Font(Font.HELVETICA, 16, Font.BOLD, Color.WHITE);
        Paragraph contenu = new Paragraph();
        contenu.add(new Chunk(label.toUpperCase() + "\n", labelFont));
        contenu.add(new Chunk(valeur, valeurFont));
        PdfPCell cell = new PdfPCell(contenu);
        cell.setBackgroundColor(BLEU);
        cell.setPadding(10);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private void enteteTable(PdfPTable table, Font entete, String... colonnes) {
        for (String c : colonnes) {
            PdfPCell cell = new PdfPCell(new Phrase(c, entete));
            cell.setBackgroundColor(BLEU);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private PdfPCell cell(String texte, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(texte, font));
        cell.setPadding(6);
        return cell;
    }
}
