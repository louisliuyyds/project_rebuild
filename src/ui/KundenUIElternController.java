package ui;

import defaults.Extras;
import defaults.Fahrzeug;
import defaults.User;

import java.time.LocalDate;
import java.util.List;

public interface KundenUIElternController {
    void zeigeFahrzeugDetails(Fahrzeug fahrzeug, LocalDate start, LocalDate ende);

	void zeigeZubehoerAuswahl(Fahrzeug fahrzeug, Extras versicherung, LocalDate startDatum, LocalDate endDatum);

	void zeigeBuchungsUebersicht(
		    User user,
		    Fahrzeug fahrzeug,
		    LocalDate start,
		    LocalDate ende,
		    Extras versicherung,
		    List<Extras> zubehoer,
		    double gesamtpreis
		);

}
