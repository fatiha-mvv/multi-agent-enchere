package agents;

import jade.core.Agent;
import jade.core.AID;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import gui.AcheteurGUI;

public class AcheteurAgent extends Agent {
    private AcheteurGUI gui;
    private double budgetMax;
    private String nomAcheteur;

    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            nomAcheteur = (String) args[0];
        } else {
            nomAcheteur = getLocalName();
        }
        
        System.out.println("Agent Acheteur " + nomAcheteur + " démarré");
        
        // Enregistrement dans le DF
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("acheteur");
        sd.setName("service-acheteur-" + nomAcheteur);
        dfd.addServices(sd);
        
        try {
            DFService.register(this, dfd);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        
        // Lancement de l'interface graphique
        gui = new AcheteurGUI(this, nomAcheteur);
        gui.setVisible(true);
        
        // Behaviour pour recevoir les CFP
        addBehaviour(new jade.core.behaviours.CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.CFP) {
                        handleCFP(msg);
                    } else if (msg.getPerformative() == ACLMessage.INFORM) {
                        handleInform(msg);
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void handleCFP(ACLMessage cfp) {
        String[] parts = cfp.getContent().split("\\|");
        String article = parts[0];
        double prixDepart = Double.parseDouble(parts[1]);
        int tour = Integer.parseInt(parts[2]);
        
        double meilleurPrixActuel = prixDepart;
        if (parts.length > 3) {
            meilleurPrixActuel = Double.parseDouble(parts[3]);
        }
        
        gui.afficherAppelOffre(article, prixDepart, tour, meilleurPrixActuel);
        gui.activerProposition(cfp);
    }

    public void envoyerProposition(ACLMessage cfpOriginal, double montant) {
        if (montant > budgetMax) {
            gui.afficherMessage("Montant supérieur au budget maximum!");
            return;
        }
        
        ACLMessage propose = cfpOriginal.createReply();
        propose.setPerformative(ACLMessage.PROPOSE);
        propose.setContent(String.valueOf(montant));
        send(propose);
        
        gui.afficherMessage("Proposition envoyée: " + montant + "€");
    }

    public void refuserProposition(ACLMessage cfpOriginal) {
        ACLMessage refuse = cfpOriginal.createReply();
        refuse.setPerformative(ACLMessage.REFUSE);
        refuse.setContent("Budget insuffisant");
        send(refuse);
        
        gui.afficherMessage("Proposition refusée");
    }

    private void handleInform(ACLMessage msg) {
        String content = msg.getContent();
        String[] parts = content.split("\\|");
        
        if (parts[0].equals("GAGNANT")) {
            String article = parts[1];
            double prix = Double.parseDouble(parts[2]);
            gui.afficherResultat("Félicitations! Vous avez remporté: " + article + " pour " + prix + "€");
        } else if (parts[0].equals("PERDANT")) {
            String article = parts[1];
            String gagnant = parts[2];
            double prix = Double.parseDouble(parts[3]);
            gui.afficherResultat("Enchère terminée. Gagnant: " + gagnant + " - Prix: " + prix + "€");
        }
    }

    public void setBudgetMax(double budget) {
        this.budgetMax = budget;
        gui.afficherMessage("Budget maximum défini: " + budget + "€");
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
        System.out.println("Agent Acheteur " + nomAcheteur + " terminé");
    }
}