package champollion;

import java.util.Date;

/**
 * Une intervention planifiée : un enseignant intervient dans une UE, dans une
 * salle, à une date donnée, pour un type d'intervention (CM, TD ou TP).
 */
public class Intervention {
	private final Date debut;
	private final int duree;
	private boolean annulee = false;
	private final int heureDebut;

	private final Salle lieu;
	private final UE matiere;
	private final Enseignant intervenant;
	private final TypeIntervention type;

	/**
	 * @param lieu        la salle
	 * @param matiere     l'UE concernée
	 * @param intervenant l'enseignant qui effectue l'intervention
	 * @param debut       la date de l'intervention
	 * @param duree       la durée en heures (strictement positive)
	 * @param heureDebut  l'heure de début
	 * @param type        le type d'intervention
	 */
	public Intervention(Salle lieu, UE matiere, Enseignant intervenant, Date debut, int duree, int heureDebut,
			TypeIntervention type) {
		if (duree <= 0) {
			throw new IllegalArgumentException("La durée doit être strictement positive");
		}
		this.lieu = lieu;
		this.matiere = matiere;
		this.intervenant = intervenant;
		this.debut = debut;
		this.duree = duree;
		this.heureDebut = heureDebut;
		this.type = type;
	}

	public Date getDebut() {
		return debut;
	}

	public int getDuree() {
		return duree;
	}

	public boolean isAnnulee() {
		return annulee;
	}

	public void setAnnulee(boolean annulee) {
		this.annulee = annulee;
	}

	public int getHeureDebut() {
		return heureDebut;
	}

	public Salle getLieu() {
		return lieu;
	}

	public UE getMatiere() {
		return matiere;
	}

	public Enseignant getIntervenant() {
		return intervenant;
	}

	public TypeIntervention getType() {
		return type;
	}
}
