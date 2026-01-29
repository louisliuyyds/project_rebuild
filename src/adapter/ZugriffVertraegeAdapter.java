package adapter;

import datenbank.ZugriffVertraege;
import datenbank.ZugriffFuhrpark;
import datenbank.ZugriffExtras;
import datenbank.ZugriffMietvertragExtras;
import defaults.Mietvertrag;
import defaults.Extras;
import service.MietvertragService;
import defaults.Fahrzeug;

import java.text.SimpleDateFormat;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ZugriffVertraegeAdapter implements ZugriffInterface<Mietvertrag> {

    private final ZugriffVertraege vertragsDAO = new ZugriffVertraege();
    private final ZugriffFuhrpark fahrzeugDAO = new ZugriffFuhrpark();
    private final ZugriffExtras extrasDAO = new ZugriffExtras();
    private final ZugriffMietvertragExtras mietvertragExtrasDAO = new ZugriffMietvertragExtras();
    private final MietvertragService mietvertragService = new MietvertragService(vertragsDAO, fahrzeugDAO);

    @Override
    public List<Mietvertrag> getAlleDaten() {
        List<Mietvertrag> vertraege = vertragsDAO.getAlleVertraege();
        for (Mietvertrag v : vertraege) {
            v.setExtrasList(ladeExtrasFuerVertrag(v.getId()));
            if (v.getFahrzeug() == null) {
                Fahrzeug f = fahrzeugDAO.getFahrzeugById(v.getFahrzeugId());
                v.setFahrzeug(f);
            }
        }
        return vertraege;
    }

    @Override
    public void update(Mietvertrag vertrag) {
        vertragsDAO.updateVertrag(vertrag);
        mietvertragExtrasDAO.deleteByMietvertragId(vertrag.getId());
        if (vertrag.getExtrasList() != null) {
            for (Extras ex : vertrag.getExtrasList()) {
                mietvertragExtrasDAO.addMietvertragExtra(vertrag.getId(), ex.getId());
            }
        }
    }

    @Override
    public void delete(int id) {
        mietvertragExtrasDAO.deleteByMietvertragId(id); // Join-Tabelle zuerst!
        vertragsDAO.deleteVertrag(id);
    }

    @Override
    public void add(Mietvertrag vertrag) {
        int neueVertragId = vertragsDAO.addVertragUndHoleId(vertrag); // ACHTUNG: Methode muss in ZugriffVertraege implementiert sein!
        if (vertrag.getExtrasList() != null) {
            for (Extras ex : vertrag.getExtrasList()) {
                mietvertragExtrasDAO.addMietvertragExtra(neueVertragId, ex.getId());
            }
        }
    }

    @Override
    public String[] getSpaltennamen() {
        return new String[] {
            "ID", "Startdatum", "Enddatum", "User-ID", "Fahrzeug-ID", "Extras", "Gesamtpreis"
        };
    }

    @Override
    public Mietvertrag getByID(int id) {
        Mietvertrag vertrag = vertragsDAO.getVertragById(id);
        if (vertrag != null) {
            vertrag.setExtrasList(ladeExtrasFuerVertrag(vertrag.getId()));
            if (vertrag.getFahrzeug() == null) {
                Fahrzeug f = fahrzeugDAO.getFahrzeugById(vertrag.getFahrzeugId());
                vertrag.setFahrzeug(f);
            }
        }
        return vertrag;
    }

    @Override
    public List<Mietvertrag> getByName(String vorname, String name) {
        // Optional implementieren
        return new ArrayList<>();
    }

    public Mietvertrag fromMap(Map<String, String> daten) {
        try {
            int id = daten.containsKey("ID") ? Integer.parseInt(daten.get("ID")) : 0;
            int userId = Integer.parseInt(daten.get("User-ID"));
            int fahrzeugId = Integer.parseInt(daten.get("Fahrzeug-ID"));

            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
            Date start = new Date(sdf.parse(daten.get("Startdatum")).getTime());
            Date end = new Date(sdf.parse(daten.get("Enddatum")).getTime());

            double gesamtpreis = 0.0; // Wird später berechnet

            Mietvertrag vertrag = new Mietvertrag(id, userId, fahrzeugId, start.toLocalDate(), end.toLocalDate(), gesamtpreis);

            Fahrzeug fahrzeug = fahrzeugDAO.getFahrzeugById(fahrzeugId);
            vertrag.setFahrzeug(fahrzeug);

            vertrag.setExtrasList(ladeExtrasFuerVertrag(id));

            return vertrag;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Mietvertrag> getVertraegeByUser(int userId) {
        List<Mietvertrag> vertraege = vertragsDAO.getVertraegeByUser(userId);
        for (Mietvertrag v : vertraege) {
            v.setExtrasList(ladeExtrasFuerVertrag(v.getId()));
            if (v.getFahrzeug() == null) {
                Fahrzeug f = fahrzeugDAO.getFahrzeugById(v.getFahrzeugId());
                v.setFahrzeug(f);
            }
        }
        return vertraege;
    }

    // Hilfsmethode: Lade alle Extras eines Vertrags als Liste
    private List<Extras> ladeExtrasFuerVertrag(int vertragId) {
        List<Integer> extrasIds = mietvertragExtrasDAO.getExtrasIdsByMietvertrag(vertragId);
        List<Extras> extrasList = new ArrayList<>();
        for (Integer exId : extrasIds) {
            Extras ex = extrasDAO.getExtrasById(exId);
            if (ex != null) extrasList.add(ex);
        }
        return extrasList;
    }
}
