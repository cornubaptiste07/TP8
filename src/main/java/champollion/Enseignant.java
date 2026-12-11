package champollion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    /** En dessous de ce nombre d'heures prévues, l'enseignant est en sous-service */
    public static final int SERVICE_MINIMUM = 192;

    /** Le service prévu, une entrée par UE (classe-association ServicePrevu) */
    private final Map<UE, ServicePrevu> enseignements = new LinkedHashMap<>();

    /** Les interventions planifiées pour cet enseignant */
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu service : enseignements.values()) {
            total += service.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu service = enseignements.get(ue);
        if (service == null) {
            return 0;
        }
        return (int) Math.round(service.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     * @throws IllegalArgumentException si un des volumes est négatif
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires ne peuvent pas être négatifs");
        }
        ServicePrevu service = enseignements.computeIfAbsent(ue, u -> new ServicePrevu(this, u));
        service.ajouteVolumes(volumeCM, volumeTD, volumeTP);
    }

    /**
     * @return vrai si l'enseignant a moins de 192 heures "équivalent TD" prévues
     */
    public boolean enSousService() {
        return heuresPrevues() < SERVICE_MINIMUM;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant, en vérifiant qu'on ne dépasse pas le service prévu pour
     * cette UE et ce type d'intervention.
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention n'est pas pour cet enseignant, si l'enseignant n'a pas de
     * service prévu dans cette UE, ou si l'intervention fait dépasser le service prévu
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter.getIntervenant() != this) {
            throw new IllegalArgumentException("Cette intervention concerne un autre enseignant");
        }
        if (!enseignements.containsKey(inter.getMatiere())) {
            throw new IllegalArgumentException(
                    "L'enseignant n'a pas de service prévu dans l'UE " + inter.getMatiere().getIntitule());
        }
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalArgumentException("Cette intervention dépasse le service prévu en "
                    + inter.getType() + " pour l'UE " + inter.getMatiere().getIntitule());
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Différence entre le volume prévu et le volume planifié (interventions non annulées) pour une UE et un type
     * d'intervention, en heures réelles.
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention
     * @return le nombre d'heures qui restent à planifier
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu service = enseignements.get(ue);
        int prevu = (service == null) ? 0 : service.getVolume(type);
        int planifie = 0;
        for (Intervention inter : interventionsPlanifiees) {
            if (!inter.isAnnulee() && inter.getMatiere() == ue && inter.getType() == type) {
                planifie += inter.getDuree();
            }
        }
        return prevu - planifie;
    }

    /**
     * @return les interventions planifiées (liste non modifiable)
     */
    public List<Intervention> getInterventionsPlanifiees() {
        return Collections.unmodifiableList(interventionsPlanifiees);
    }

    /**
     * @return les services prévus de cet enseignant, un par UE (liste non modifiable)
     */
    public List<ServicePrevu> getEnseignements() {
        return List.copyOf(enseignements.values());
    }
}
