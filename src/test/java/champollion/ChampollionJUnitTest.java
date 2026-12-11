package champollion;

import java.util.Date;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;
	Date date;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B101", 30);
		date = new Date();
	}

	/** Raccourci pour créer une intervention de untel */
	private Intervention intervention(UE ue, TypeIntervention type, int duree) {
		return new Intervention(salle, ue, untel, date, duree, 8, type);
	}

	// ---------- Service prévu ----------

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
				"Un nouvel enseignant doit avoir 0 heures prévues");
	}

	@Test
	public void testAjouteHeures() {
		// 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
		untel.ajouteEnseignement(uml, 0, 20, 0);

		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	@Test
	public void testEquivalentTD() {
		// 10h CM = 15h eq TD ; 10h TD = 10h ; 20h TP = 15h  => 40h
		untel.ajouteEnseignement(uml, 10, 10, 20);
		assertEquals(40, untel.heuresPrevuesPourUE(uml), "Mauvais calcul des heures équivalent TD");
	}

	@Test
	public void testHeuresPrevuesToutesUE() {
		untel.ajouteEnseignement(uml, 10, 0, 0); // 15h
		untel.ajouteEnseignement(java, 0, 20, 0); // 20h
		assertEquals(35, untel.heuresPrevues(), "Le total doit cumuler toutes les UE");
		assertEquals(15, untel.heuresPrevuesPourUE(uml));
		assertEquals(20, untel.heuresPrevuesPourUE(java));
	}

	@Test
	public void testArrondi() {
		// 1h CM = 1,5h eq TD, arrondi à 2
		untel.ajouteEnseignement(uml, 1, 0, 0);
		assertEquals(2, untel.heuresPrevues(), "1,5 doit être arrondi à 2");
		// 1h TP = 0,75h eq TD => total 2,25, arrondi à 2
		untel.ajouteEnseignement(java, 0, 0, 1);
		assertEquals(2, untel.heuresPrevues(), "2,25 doit être arrondi à 2");
		assertEquals(1, untel.heuresPrevuesPourUE(java), "0,75 doit être arrondi à 1");
	}

	@Test
	public void testExempleMain() {
		// Valeurs de la classe Main : 12 CM, 20 TD, 20 TP + 8 CM, 20 TD, 30 TP
		untel.ajouteEnseignement(uml, 12, 20, 20); // 18 + 20 + 15 = 53
		untel.ajouteEnseignement(java, 8, 20, 30); // 12 + 20 + 22,5 = 54,5
		assertEquals(108, untel.heuresPrevues(), "53 + 54,5 = 107,5, arrondi à 108");
		assertEquals(53, untel.heuresPrevuesPourUE(uml));
	}

	@Test
	public void testUESansServicePrevu() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		assertEquals(0, untel.heuresPrevuesPourUE(java),
				"Aucune heure prévue dans une UE où l'enseignant n'intervient pas");
	}

	@Test
	public void testVolumeNegatifInterdit() {
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, -1, 0, 0),
				"Un volume CM négatif doit être refusé");
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, -1, 0),
				"Un volume TD négatif doit être refusé");
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteEnseignement(uml, 0, 0, -1),
				"Un volume TP négatif doit être refusé");
		assertEquals(0, untel.heuresPrevues(), "Un ajout refusé ne doit rien modifier");
	}

	@Test
	public void testEnseignements() {
		untel.ajouteEnseignement(uml, 1, 2, 3);
		untel.ajouteEnseignement(uml, 1, 1, 1);
		assertEquals(1, untel.getEnseignements().size(), "Un seul service prévu par UE");
		ServicePrevu service = untel.getEnseignements().get(0);
		assertSame(untel, service.getEnseignant());
		assertSame(uml, service.getUe());
		assertEquals(2, service.getVolumeCM());
		assertEquals(3, service.getVolumeTD());
		assertEquals(4, service.getVolumeTP());
	}

	// ---------- Sous-service ----------

	@Test
	public void testNouvelEnseignantEnSousService() {
		assertTrue(untel.enSousService(), "Un nouvel enseignant est en sous-service");
	}

	@Test
	public void testSousServiceLimite() {
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService(), "191h < 192h : sous-service");
		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService(), "192h : pas en sous-service");
	}

	// ---------- Interventions ----------

	@Test
	public void testAjouteInterventionValide() {
		untel.ajouteEnseignement(uml, 10, 0, 0);
		Intervention inter = intervention(uml, TypeIntervention.CM, 2);
		untel.ajouteIntervention(inter);
		assertEquals(1, untel.getInterventionsPlanifiees().size());
		assertSame(inter, untel.getInterventionsPlanifiees().get(0));
		assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.CM));
	}

	@Test
	public void testInterventionJusquALaLimite() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 2));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD),
				"On doit pouvoir planifier exactement le service prévu");
	}

	@Test
	public void testInterventionDepasseServicePrevu() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 3));
		Intervention deTrop = intervention(uml, TypeIntervention.TD, 2);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(deTrop),
				"On ne doit pas dépasser le service prévu");
		assertEquals(1, untel.getInterventionsPlanifiees().size(), "L'intervention refusée n'est pas ajoutée");
	}

	@Test
	public void testInterventionTypeNonPrevu() {
		// Du CM est prévu, mais pas de TP
		untel.ajouteEnseignement(uml, 10, 0, 0);
		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(intervention(uml, TypeIntervention.TP, 1)),
				"Pas de TP prévu : l'intervention doit être refusée");
	}

	@Test
	public void testInterventionUENonPrevue() {
		untel.ajouteEnseignement(uml, 10, 10, 10);
		assertThrows(IllegalArgumentException.class,
				() -> untel.ajouteIntervention(intervention(java, TypeIntervention.CM, 1)),
				"Pas de service prévu en java : l'intervention doit être refusée");
	}

	@Test
	public void testInterventionAutreEnseignant() {
		Enseignant autre = new Enseignant("autre", "autre@gmail.com");
		untel.ajouteEnseignement(uml, 10, 10, 10);
		Intervention inter = new Intervention(salle, uml, autre, date, 1, 8, TypeIntervention.CM);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(inter),
				"On ne peut pas ajouter l'intervention d'un autre enseignant");
	}

	@Test
	public void testDureeInvalide() {
		assertThrows(IllegalArgumentException.class, () -> intervention(uml, TypeIntervention.CM, 0),
				"Une intervention doit avoir une durée strictement positive");
	}

	// ---------- Reste à planifier ----------

	@Test
	public void testResteAPlanifierSansIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
	}

	@Test
	public void testResteAPlanifierUENonPrevue() {
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.CM),
				"Rien à planifier dans une UE sans service prévu");
	}

	@Test
	public void testResteAPlanifierFiltreUEEtType() {
		untel.ajouteEnseignement(uml, 10, 10, 0);
		untel.ajouteEnseignement(java, 10, 0, 0);
		untel.ajouteIntervention(intervention(uml, TypeIntervention.CM, 3));
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4)); // autre type
		untel.ajouteIntervention(intervention(java, TypeIntervention.CM, 5)); // autre UE
		assertEquals(7, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(5, untel.resteAPlanifier(java, TypeIntervention.CM));
	}

	@Test
	public void testInterventionAnnuleeNeComptePas() {
		untel.ajouteEnseignement(uml, 0, 4, 0);
		Intervention inter = intervention(uml, TypeIntervention.TD, 4);
		untel.ajouteIntervention(inter);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));

		inter.setAnnulee(true);
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.TD),
				"Une intervention annulée ne compte plus dans le service planifié");
		// On peut donc replanifier ces heures
		untel.ajouteIntervention(intervention(uml, TypeIntervention.TD, 4));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	public void testInterventionsNonModifiables() {
		untel.ajouteEnseignement(uml, 10, 0, 0);
		Intervention inter = intervention(uml, TypeIntervention.CM, 1);
		assertThrows(UnsupportedOperationException.class, () -> untel.getInterventionsPlanifiees().add(inter),
				"La liste ne doit pas permettre de contourner ajouteIntervention");
	}

	// ---------- Classes annexes ----------

	@Test
	public void testAccesseursIntervention() {
		Intervention inter = intervention(uml, TypeIntervention.TP, 2);
		assertSame(salle, inter.getLieu());
		assertSame(uml, inter.getMatiere());
		assertSame(untel, inter.getIntervenant());
		assertSame(date, inter.getDebut());
		assertEquals(2, inter.getDuree());
		assertEquals(8, inter.getHeureDebut());
		assertEquals(TypeIntervention.TP, inter.getType());
		assertFalse(inter.isAnnulee(), "Une intervention n'est pas annulée par défaut");
	}

	@Test
	public void testAccesseursSalleEtUE() {
		assertEquals("B101", salle.getIntitule());
		assertEquals(30, salle.getCapacite());
		uml.setHeuresCM(10);
		uml.setHeuresTD(20);
		uml.setHeuresTP(30);
		assertEquals("UML", uml.getIntitule());
		assertEquals(10, uml.getHeuresCM());
		assertEquals(20, uml.getHeuresTD());
		assertEquals(30, uml.getHeuresTP());
		assertEquals("untel", untel.getNom());
		assertEquals("untel@gmail.com", untel.getEmail());
	}
}
