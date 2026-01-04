package agents;

import jade.core.Agent;
import jade.core.AID;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import gui.CommissairePriseurGUI;
import java.util.HashMap;
import java.util.Map;

public class CommissairePriseurAgent extends Agent {
    private CommissairePriseurGUI gui;
    private Map<String, Double> propositions;
    private String articleEnVente;
    private double prixDepart;
    private AID vendeur;
    private int nbAcheteurs;
    private int propositionsRecues;
    private int tourActuel = 1;
    private int nbToursMax = 3;
    private boolean enchereMultiTours = false;

    protected void setup() {
        System.out.println("Agent Commissaire-Priseur " + getAID().getName() + " démarré");
        propositions = new HashMap<>();
        // Enregistrement dans le DF
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("commissaire-priseur");
        sd.setName("service-commissaire");
        dfd.addServices(sd);
        
        try {
            DFService.register(this, dfd);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        
        // Lancement de l'interface graphique
        gui = new CommissairePriseurGUI(this);
        gui.setVisible(true);
        
        // Behaviour pour recevoir les messages
        addBehaviour(new jade.core.behaviours.CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST) {
                        handleAuctionRequest(msg);
                    } else if (msg.getPerformative() == ACLMessage.PROPOSE) {
                        handleProposal(msg);
                    } else if (msg.getPerformative() == ACLMessage.REFUSE) {
                       handleRefuse(msg);
                    } else if (msg.getPerformative() == ACLMessage.ACCEPT_PROPOSAL) {
                        handleAcceptProposal(msg);
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void handleAuctionRequest(ACLMessage msg) {
        vendeur = msg.getSender();
        String[] parts = msg.getContent().split("\\|");
        articleEnVente = parts[0];
        prixDepart = Double.parseDouble(parts[1]);
        propositions.clear();
        propositionsRecues = 0;
        tourActuel = 1;
        
        gui.afficherMessage("Nouvelle enchère: " + articleEnVente + " - Prix départ: " + prixDepart + "€");
        
        // lancer la recherche des acheteurs
        lancerAppelOffres();
    }

    private void lancerAppelOffres() {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("acheteur");
        template.addServices(sd);
        
        try {
            DFAgentDescription[] result = DFService.search(this, template);
            nbAcheteurs = result.length;
            
            if (nbAcheteurs > 0) {
                gui.afficherMessage("Tour " + tourActuel + " - Appel d'offres lancé à " + nbAcheteurs + " acheteurs");
                
                // Envoi CFP à tous les acheteurs
                ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                for (DFAgentDescription dfd : result) {
                    cfp.addReceiver(dfd.getName());
                }
                
                String content = articleEnVente + "|" + prixDepart + "|" + tourActuel;
                if (enchereMultiTours && tourActuel > 1) {
                    // Envoyer le meilleur prix actuel
                    double meilleurPrix = propositions.values().stream()
                        .max(Double::compare).orElse(prixDepart);
                    content += "|" + meilleurPrix;
                }
                
                cfp.setContent(content);
                cfp.setConversationId("auction-cfp");
                send(cfp);
                
                System.out.println("[Commissaire] CFP envoyé à " + nbAcheteurs + " acheteurs - Tour " + tourActuel);
            } else {
                gui.afficherMessage("Aucun acheteur disponible!");
            }
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
    }

    private void handleProposal(ACLMessage msg) {
        String acheteurName = msg.getSender().getLocalName();
        double montant = Double.parseDouble(msg.getContent());
        
        propositions.put(acheteurName, montant);
        propositionsRecues++;
        
        gui.afficherProposition(acheteurName, montant);
        
        System.out.println("[Commissaire] PROPOSE reçu de " + acheteurName + ": " + montant + "€ (" + propositionsRecues + "/" + nbAcheteurs + ")");
        
        // Vérifier si toutes les réponses sont reçues
        verifierFinTour();
    }

    // la logique de gestion de refus d'une proposition
    private void handleRefuse(ACLMessage msg) {
        String acheteurName = msg.getSender().getLocalName();
        propositionsRecues++;
        
        gui.afficherMessage(acheteurName + " a refusé ce tour");
        
        System.out.println("[Commissaire] REFUSE reçu de " + acheteurName + " (" + propositionsRecues + "/" + nbAcheteurs + ")");
        
        // Vérifier si toutes les réponses sont reçues
        verifierFinTour();
    }

    // pour verifier si on a atteint la fin de tour (tous les acheteurs ont fait un feedback genre)
    private void verifierFinTour() {
        if (propositionsRecues >= nbAcheteurs) {
            System.out.println("[Commissaire] Tour " + tourActuel + " terminé - " + propositionsRecues + " réponses reçues");
            
            if (enchereMultiTours && tourActuel < nbToursMax) {
                // Lancer un nouveau tour
                gui.afficherMessage("Tour " + tourActuel + " terminé - " + propositions.size() + " propositions reçues");
                tourActuel++;
                propositionsRecues = 0;
                
                // Attendre 2 secondes avant le prochain tour
                addBehaviour(new jade.core.behaviours.WakerBehaviour(this, 2000) {
                    protected void onWake() {
                        lancerAppelOffres();
                    }
                });
            } else {
                // Déterminer le gagnant
                gui.afficherMessage("*** ENCHÈRE TERMINÉE ***");
                determinerGagnant();
            }
        }
    }

    private void handleAcceptProposal(ACLMessage msg) {
        String acheteurName = msg.getSender().getLocalName();
        gui.afficherMessage(acheteurName + " participe au tour " + tourActuel);
    }

    private void determinerGagnant() {
        if (propositions.isEmpty()) {
            gui.afficherMessage("Aucune proposition reçue!");
            ACLMessage inform = new ACLMessage(ACLMessage.INFORM);
            inform.addReceiver(vendeur);
            inform.setContent("Aucune offre pour: " + articleEnVente);
            send(inform);
            return;
        }
        String gagnant = null; // Trouver la meilleure offre
        double meilleurPrix = 0;
        
        for (Map.Entry<String, Double> entry : propositions.entrySet()) {
            if (entry.getValue() > meilleurPrix) {
                meilleurPrix = entry.getValue();
                gagnant = entry.getKey();
            }
        }
        gui.afficherResultat("GAGNANT: " + gagnant + " - Prix: " + meilleurPrix + "€");
        ACLMessage informVendeur = new ACLMessage(ACLMessage.INFORM); // Informer le vendeur
        informVendeur.addReceiver(vendeur);
        informVendeur.setContent("Gagnant: " + gagnant + " - Prix: " + meilleurPrix + "€ - Article: " + articleEnVente);
        send(informVendeur);
        DFAgentDescription template = new DFAgentDescription();   // Informer tous les acheteurs du résultat
        ServiceDescription sd = new ServiceDescription();
        sd.setType("acheteur");
        template.addServices(sd);
        try {
            DFAgentDescription[] result = DFService.search(this, template);
            for (DFAgentDescription dfd : result) {
                ACLMessage inform = new ACLMessage(ACLMessage.INFORM);
                inform.addReceiver(dfd.getName());
                if (dfd.getName().getLocalName().equals(gagnant)) {
                    inform.setContent("GAGNANT|" + articleEnVente + "|" + meilleurPrix);
                } else {
                    inform.setContent("PERDANT|" + articleEnVente + "|" + gagnant + "|" + meilleurPrix);
                }
                send(inform);
            }
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
    }

    public void setEnchereMultiTours(boolean multiTours, int nbTours) {
        this.enchereMultiTours = multiTours;
        this.nbToursMax = nbTours;
        gui.afficherMessage("Mode enchère: " + (multiTours ? "Multi-tours (" + nbTours + " tours)" : "Un seul tour"));
    }

    protected void takeDown() {
        try {
            DFService.deregister(this);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        if (gui != null) {
            gui.dispose();
        }
        System.out.println("Agent Commissaire-Priseur " + getAID().getName() + " terminé");
    }
}