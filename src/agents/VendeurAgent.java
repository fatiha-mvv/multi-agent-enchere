package agents;

import jade.core.Agent;
import jade.core.AID;
import jade.lang.acl.ACLMessage;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import gui.VendeurGUI;

public class VendeurAgent extends Agent {
    private VendeurGUI gui;
    private String articleName;
    private double prixDepart;

    protected void setup() {
        System.out.println("Agent Vendeur " + getAID().getName() + " démarré");
        
        // Enregistrement dans le DF
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("vendeur");
        sd.setName("service-vendeur");
        dfd.addServices(sd);
        
        try {
            DFService.register(this, dfd);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
        
        // Lancement de l'interface graphique
        gui = new VendeurGUI(this);
        gui.setVisible(true);
    }

    public void lancerEnchere(String article, double prix) {
        this.articleName = article;
        this.prixDepart = prix;
        // Recherche du commissaire-priseur
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("commissaire-priseur");
        template.addServices(sd);
        try {
            DFAgentDescription[] result = DFService.search(this, template);
            if (result.length > 0) {
                AID commissaire = result[0].getName();
                // Envoi de la requête au commissaire-priseur
                ACLMessage request = new ACLMessage(ACLMessage.REQUEST);
                request.addReceiver(commissaire);
                request.setContent(article + "|" + prix);
                request.setConversationId("auction-request");
                send(request);
                gui.afficherMessage("Enchère lancée pour: " + article + " - Prix de départ: " + prix + "€");
                // Attendre la réponse
                addBehaviour(new jade.core.behaviours.CyclicBehaviour(this) {
                    public void action() {
                        ACLMessage msg = receive();
                        if (msg != null) {
                            if (msg.getPerformative() == ACLMessage.INFORM) {
                                String content = msg.getContent();
                                gui.afficherResultat(content);
                                removeBehaviour(this);
                            }
                        } else {
                            block();
                        }
                    }
                });
                
            } else {
                gui.afficherMessage("Aucun commissaire-priseur trouvé!");
            }
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }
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
        System.out.println("Agent Vendeur " + getAID().getName() + " terminé");
    }
}