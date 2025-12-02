package gr;

import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class main {

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        PlatDAO platDAO = new PlatDAO();
        CommandeDAO commandeDAO = new CommandeDAO();
        ServeurDAO serveurDAO = new ServeurDAO();
        TableDAO tableDAO = new TableDAO();

        while (true) {
            System.out.println("\n===== RESTO MANAGER =====");
            System.out.println("1. Gestion des plats");
            System.out.println("2. Gestion des commandes");
            System.out.println("3. Total des ventes par serveur");

            System.out.println("0. Quitter");
            System.out.print("Votre choix : ");

            int choix = lireInt();

            try {
                switch (choix) {
                    case 1 -> menuPlats(platDAO);
                    case 2 -> menuCommandes(platDAO, commandeDAO, serveurDAO, tableDAO);
                    case 3 -> afficherTotalVentesParServeur(commandeDAO);

                    case 0 -> {
                        System.out.println("Au revoir !");
                        return;
                    }
                    default -> System.out.println("Choix invalide !");
                }
            } catch (SQLException e) {
                System.out.println("Erreur SQL : " + e.getMessage());
            }
        }
    }

    // ====== MENUS ======

    private static void menuPlats(PlatDAO platDAO) throws SQLException {
        while (true) {
            System.out.println("\n--- Gestion des plats ---");
            System.out.println("1. Lister les plats");
            System.out.println("2. Ajouter un plat");
            System.out.println("3. Modifier un plat");
            System.out.println("4. Supprimer un plat");
            System.out.println("5. Lister les plats triés par prix (Streams)");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");

            int choix = lireInt();

            switch (choix) {
                case 1 -> afficherPlats(platDAO);
                case 2 -> ajouterPlat(platDAO);
                case 3 -> modifierPlat(platDAO);
                case 4 -> supprimerPlat(platDAO);
                case 5 -> afficherPlatsTriesParPrix(platDAO);
                case 0 -> { return; }
                default -> System.out.println("Choix invalide !");
            }
        }
    }

    private static void menuCommandes(PlatDAO platDAO, CommandeDAO commandeDAO,
                                      ServeurDAO serveurDAO, TableDAO tableDAO) throws SQLException {

        while (true) {
            System.out.println("\n--- Gestion des commandes ---");
            System.out.println("1. Lister les commandes");
            System.out.println("2. Créer une commande");
            System.out.println("3. Supprimer une commande");
            System.out.println("4. Générer facture pour une commande");
            System.out.println("0. Retour");
            System.out.print("Votre choix : ");

            int choix = lireInt();

            switch (choix) {
                case 1 -> afficherCommandes(commandeDAO);
                case 2 -> creerCommande(platDAO, commandeDAO, serveurDAO, tableDAO);
                case 3 -> supprimerCommande(commandeDAO);
                case 4 -> genererFactureCommande(commandeDAO);
                case 0 -> { return; }
                default -> System.out.println("Choix invalide !");
            }
        }
    }

    // ====== PLATS ======

    private static void afficherPlats(PlatDAO platDAO) throws SQLException {
        List<Plat> plats = platDAO.findAll();
        System.out.println("\n--- Liste des plats ---");
        for (Plat p : plats) {
            System.out.println(p.getId() + " | " + p.getNom() + " | " + p.getPrix() + " DH | " + p.getType());
        }
    }

    private static void afficherPlatsTriesParPrix(PlatDAO platDAO) throws SQLException {
        List<Plat> plats = platDAO.findAll();
        System.out.println("\n--- Plats triés par prix (croissant) ---");
        plats.stream()
             .sorted(Comparator.comparingDouble(Plat::getPrix))
             .forEach(p -> System.out.println(p.getNom() + " : " + p.getPrix() + " DH (" + p.getType() + ")"));
    }

    private static void ajouterPlat(PlatDAO platDAO) throws SQLException {
        System.out.print("Nom du plat : ");
        String nom = sc.nextLine();

        System.out.print("Prix : ");
        double prix = lireDouble();

        System.out.print("Type (1=PRINCIPAL, 2=DESSERT) : ");
        int type = lireInt();

        Plat p = (type == 1)
                ? new PlatPrincipal(0, nom, prix)
                : new Dessert(0, nom, prix);

        platDAO.create(p);
        System.out.println("✔ Plat ajouté avec ID = " + p.getId());
    }

    private static void modifierPlat(PlatDAO platDAO) throws SQLException {
        List<Plat> plats = platDAO.findAll();
        if (plats.isEmpty()) {
            System.out.println("Aucun plat disponible.");
            return;
        }

        System.out.println("\n--- Sélectionner un plat à modifier ---");
        for (int i = 0; i < plats.size(); i++) {
            Plat p = plats.get(i);
            System.out.println((i + 1) + ". " + p.getNom() + " (" + p.getPrix() + " DH, " + p.getType() + ")");
        }
        System.out.print("Votre choix : ");
        int choix = lireInt();
        if (choix < 1 || choix > plats.size()) {
            System.out.println("Choix invalide.");
            return;
        }

        Plat p = plats.get(choix - 1);

        System.out.print("Nouveau nom (" + p.getNom() + ") : ");
        String nom = sc.nextLine();
        if (!nom.isBlank()) p.setNom(nom);

        System.out.print("Nouveau prix (" + p.getPrix() + ") : ");
        String inputPrix = sc.nextLine();
        if (!inputPrix.isBlank()) p.setPrix(Double.parseDouble(inputPrix));

        System.out.print("Nouveau type (1=PRINCIPAL, 2=DESSERT, actuel: " + p.getType() + ") : ");
        String inputType = sc.nextLine();
        if (!inputType.isBlank()) {
            int type = Integer.parseInt(inputType);
            Plat newPlat = (type == 1)
                    ? new PlatPrincipal(p.getId(), p.getNom(), p.getPrix())
                    : new Dessert(p.getId(), p.getNom(), p.getPrix());
            platDAO.update(newPlat);
        } else {
            platDAO.update(p);
        }

        System.out.println("✔ Plat modifié.");
    }

    private static void supprimerPlat(PlatDAO platDAO) throws SQLException {
        List<Plat> plats = platDAO.findAll();
        if (plats.isEmpty()) {
            System.out.println("Aucun plat disponible.");
            return;
        }

        System.out.println("\n--- Sélectionner un plat à supprimer ---");
        for (int i = 0; i < plats.size(); i++) {
            Plat p = plats.get(i);
            System.out.println((i + 1) + ". " + p.getNom() + " (" + p.getPrix() + " DH)");
        }
        System.out.print("Votre choix : ");
        int choix = lireInt();

        if (choix < 1 || choix > plats.size()) {
            System.out.println("Choix invalide.");
            return;
        }

        int id = plats.get(choix - 1).getId();
        platDAO.delete(id);
        System.out.println("✔ Plat supprimé.");
    }

    // ====== COMMANDES ======

    private static void afficherCommandes(CommandeDAO commandeDAO) throws SQLException {
        List<Commande> commandes = commandeDAO.findAll();

        System.out.println("\n--- Liste des commandes ---");

        for (Commande c : commandes) {
            System.out.println(
                    "\nCommande ID: " + c.getId() +
                    " | Table " + c.getTable().getId() +
                    " | Serveur: " + c.getServeur().getNom() +
                    " | Date: " + c.getDate()
            );
            if (!c.getPlats().isEmpty()) {
                System.out.println("  Plats :");
                c.getPlats().forEach(p ->
                        System.out.println("   - " + p.getNom() + " (" + p.getPrix() + " DH)")
                );
                System.out.println("  Total : " + c.getTotal() + " DH");
            }
        }
    }

    private static void creerCommande(PlatDAO platDAO, CommandeDAO commandeDAO,
                                      ServeurDAO serveurDAO, TableDAO tableDAO) throws SQLException {

        List<Serveur> serveurs = serveurDAO.findAll();
        if (serveurs.isEmpty()) {
            System.out.println("❌ Aucun serveur en base.");
            return;
        }

        System.out.println("\n--- Sélectionner un serveur ---");
        for (int i = 0; i < serveurs.size(); i++) {
            System.out.println((i + 1) + ". " + serveurs.get(i).getNom());
        }
        System.out.print("Votre choix : ");
        int choixServeur = lireInt();
        if (choixServeur < 1 || choixServeur > serveurs.size()) {
            System.out.println("Choix invalide.");
            return;
        }
        Serveur serveur = serveurs.get(choixServeur - 1);

        List<TableRestau> tables = tableDAO.findAll();
        if (tables.isEmpty()) {
            System.out.println("❌ Aucune table en base.");
            return;
        }

        System.out.println("\n--- Sélectionner une table ---");
        for (int i = 0; i < tables.size(); i++) {
            System.out.println((i + 1) + ". " + tables.get(i));
        }
        System.out.print("Votre choix : ");
        int choixTable = lireInt();
        if (choixTable < 1 || choixTable > tables.size()) {
            System.out.println("Choix invalide.");
            return;
        }
        TableRestau table = tables.get(choixTable - 1);

        Commande commande = new Commande(0, table, serveur);

        while (true) {
            List<Plat> plats = platDAO.findAll();
            if (plats.isEmpty()) {
                System.out.println("❌ Aucun plat disponible, ajoutez-en d'abord.");
                return;
            }

            System.out.println("\n--- Sélectionner un plat à ajouter ---");
            for (int i = 0; i < plats.size(); i++) {
                Plat p = plats.get(i);
                System.out.println((i + 1) + ". " + p.getNom() + " (" + p.getPrix() + " DH)");
            }
            System.out.println("0. Terminer la commande");
            System.out.print("Votre choix : ");

            int choixPlat = lireInt();
            if (choixPlat == 0) break;

            if (choixPlat < 1 || choixPlat > plats.size()) {
                System.out.println("Choix invalide.");
                continue;
            }

            Plat plat = plats.get(choixPlat - 1);
            commande.ajouterPlat(plat);
            System.out.println("✔ Plat ajouté !");
        }

        if (commande.getPlats().isEmpty()) {
            System.out.println("❌ Commande vide, annulée.");
            return;
        }

        commandeDAO.create(commande);
        System.out.println("✔ Commande enregistrée avec ID = " + commande.getId());

        String chemin = "exports/facture_commande_" + commande.getId() + ".pdf";
        Facture.genererPDF(commande, chemin);
    }

    private static void supprimerCommande(CommandeDAO commandeDAO) throws SQLException {
        List<Commande> commandes = commandeDAO.findAll();
        if (commandes.isEmpty()) {
            System.out.println("Aucune commande.");
            return;
        }

        System.out.println("\n--- Sélectionner une commande à supprimer ---");
        for (int i = 0; i < commandes.size(); i++) {
            Commande c = commandes.get(i);
            System.out.println((i + 1) + ". Commande " + c.getId() + " (Serveur: " +
                    c.getServeur().getNom() + ", Table " + c.getTable().getId() + ")");
        }
        System.out.print("Votre choix : ");
        int choix = lireInt();

        if (choix < 1 || choix > commandes.size()) {
            System.out.println("Choix invalide.");
            return;
        }

        int idCommande = commandes.get(choix - 1).getId();
        commandeDAO.delete(idCommande);
        System.out.println("✔ Commande supprimée.");
    }

    private static void genererFactureCommande(CommandeDAO commandeDAO) throws SQLException {
        System.out.print("ID de la commande : ");
        int id = lireInt();

        Commande c = commandeDAO.findById(id);
        if (c == null) {
            System.out.println("❌ Commande introuvable.");
            return;
        }

        String chemin = "exports/facture_commande_" + c.getId() + ".pdf";
        Facture.genererPDF(c, chemin);
    }

    // ====== UTILITAIRES LECTURE ======

    private static int lireInt() {
        while (true) {
            try {
                String line = sc.nextLine();
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.print("Veuillez saisir un entier : ");
            }
        }
    }

    private static double lireDouble() {
        while (true) {
            try {
                String line = sc.nextLine();
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.print("Veuillez saisir un nombre : ");
            }
        }
    }
    private static void afficherTotalVentesParServeur(CommandeDAO commandeDAO) throws SQLException {

        List<Commande> commandes = commandeDAO.findAll();

        if (commandes.isEmpty()) {
            System.out.println("❌ Aucune commande enregistrée.");
            return;
        }

        System.out.println("\n===== TOTAL DES VENTES PAR SERVEUR =====");

        // STREAMS : grouper par serveur et sommer les ventes
        commandes.stream()
                .collect(
                    java.util.stream.Collectors.groupingBy(
                            c -> c.getServeur().getNom(), // grouper par nom du serveur
                            java.util.stream.Collectors.summingDouble(Commande::getTotal) // somme des totaux
                    )
                )
                .forEach((serveur, total) ->
                        System.out.println("Serveur : " + serveur + " → " + total + " DH")
                );
    }

    

}
