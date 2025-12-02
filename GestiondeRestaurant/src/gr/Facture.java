package gr;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class Facture {

    public static void genererPDF(Commande commande, String cheminFichier) {
        try (PDDocument doc = new PDDocument()) {

            // 🔹 S'assurer que le dossier existe (ex: exports/)
            File f = new File(cheminFichier);
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            PDPage page = new PDPage();
            doc.addPage(page);

            PDFont fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDFont fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                int y = 750;

                // 🔹 Titre
                cs.beginText();
                cs.setFont(fontBold, 18);
                cs.newLineAtOffset(50, y);
                cs.showText("FACTURE - Commande n°" + commande.getId());
                cs.endText();

                y -= 40;

                // 🔹 Infos commande
                cs.beginText();
                cs.setFont(fontRegular, 12);
                cs.newLineAtOffset(50, y);
                DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                cs.showText("Serveur : " + commande.getServeur().getNom()
                        + " | Table : " + commande.getTable().getId()
                        + " | Date : " + commande.getDate().format(df));
                cs.endText();

                y -= 30;

                // 🔹 Plats
                for (Plat plat : commande.getPlats()) {
                    cs.beginText();
                    cs.setFont(fontRegular, 14);
                    cs.newLineAtOffset(50, y);
                    cs.showText(plat.getNom() + " : " + String.format("%.2f", plat.getPrix()) + " DH");
                    cs.endText();
                    y -= 25;
                }

                y -= 10;

                // 🔹 Total
                cs.beginText();
                cs.setFont(fontBold, 16);
                cs.newLineAtOffset(50, y);
                cs.showText("TOTAL : " + String.format("%.2f", commande.getTotal()) + " DH");
                cs.endText();
            }

            doc.save(cheminFichier);
            System.out.println("✔ Facture générée : " + cheminFichier);

        } catch (IOException e) {
            System.out.println("Erreur PDF : " + e.getMessage());
        }
    }
}
