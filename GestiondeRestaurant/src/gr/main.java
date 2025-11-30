package gr;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class main {
    public static void main(String[] args) {

        PlatDAO platDAO = new PlatDAO();
        CommandeDAO commandeDAO = new CommandeDAO();

        Commande c1 = null; // ← déclarée ici pour l'utiliser après le try

        try {
            Plat p1 = new PlatPrincipal(0, "Pizza", 50.0);
            Plat p2 = new PlatPrincipal(0, "Steak", 80.0);
            Plat p3 = new Dessert(0, "Glace", 30.0);

            platDAO.create(p1);
            platDAO.create(p2);
            platDAO.create(p3);

            List<Plat> plats = platDAO.findAll();

            List<Plat> platsTries = plats.stream()
                    .sorted(Comparator.comparingDouble(Plat::getPrix).reversed())
                    .collect(Collectors.toList());

            System.out.println("Plats triés par prix décroissant :");
            platsTries.forEach(p -> System.out.println(p.getNom() + " : " + p.getPrix()));

            Serveur s1 = new Serveur(1, "Ahmed");
            Serveur s2 = new Serveur(2, "Sara");

            TableRestau t1 = new TableRestau(1, 4);
            TableRestau t2 = new TableRestau(2, 2);

            c1 = new Commande(0, t1, s1);  // ← ici
            c1.ajouterPlat(p1);
            c1.ajouterPlat(p3);
            c1.ajouterPlat(p2);

            s1.ajouterCommande(c1);
            commandeDAO.create(c1);

            Commande c2 = new Commande(0, t2, s2);
            c2.ajouterPlat(p2);

            s2.ajouterCommande(c2);
            commandeDAO.create(c2);

            System.out.println("Commandes enregistrées avec succès !");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // ---- ICI c1 existe encore et peut être utilisée ----
        if (c1 != null) {
            String cheminPDF = "facture_commande_" + System.currentTimeMillis() + ".pdf";
            Facture.genererPDF(c1, cheminPDF);
            System.out.println("PDF généré : " + cheminPDF);
        }
    }
}

