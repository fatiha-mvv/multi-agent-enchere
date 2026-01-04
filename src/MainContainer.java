import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.AgentContainer;
import jade.wrapper.AgentController;
import jade.wrapper.StaleProxyException;

public class MainContainer {
    public static void main(String[] args) {
        try {
            // Obtenir le runtime de JADE
            Runtime runtime = Runtime.instance();
            
            // Créer un profil pour le container principal
            Profile profile = new ProfileImpl();
            profile.setParameter(Profile.MAIN_HOST, "localhost");
            profile.setParameter(Profile.MAIN_PORT, "1099");
            profile.setParameter(Profile.GUI, "true"); // Active RMA GUI
            
            // Créer le container principal
            AgentContainer mainContainer = runtime.createMainContainer(profile);
            
            System.out.println("\n║  Système d'Enchères Multi-Agents démarré  ║");
            System.out.println("Container principal créé.");
            System.out.println("RMA GUI activée pour monitoring.\n");
            
            // Créer le commissaire-priseur
            AgentController commissaire = mainContainer.createNewAgent(
                "Commissaire",
                "agents.CommissairePriseurAgent",
                new Object[]{}
            );
            commissaire.start();
            System.out.println("Commissaire-Priseur démarré");
            
            // Créer le vendeur
            AgentController vendeur = mainContainer.createNewAgent(
                "Vendeur",
                "agents.VendeurAgent",
                new Object[]{}
            );
            vendeur.start();
            System.out.println("Vendeur démarré");
            
            // Créer 3 acheteurs
            String[] nomsAcheteurs = {"Ahmed", "Ali", "Karim"};
            
            for (String nom : nomsAcheteurs) {
                AgentController acheteur = mainContainer.createNewAgent(
                    nom,
                    "agents.AcheteurAgent",
                    new Object[]{nom}
                );
                acheteur.start();
                System.out.println("Acheteur " + nom + " démarré");
            }
            
            System.out.println("\n║      Tous les agents sont actifs !        ║");
            System.out.println("\n Instructions:");
            System.out.println("  1. Définissez le budget de chaque acheteur");
            System.out.println("  2. Configurez le mode multi-tours");
            System.out.println("  3. Lancez une enchère depuis l'interface Vendeur");
            
        } catch (StaleProxyException e) {
            System.err.println(" Erreur lors de la création des agents:");
            e.printStackTrace();
        }
    }
}