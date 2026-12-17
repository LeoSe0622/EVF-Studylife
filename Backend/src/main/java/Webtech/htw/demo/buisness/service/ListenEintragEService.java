package Webtech.htw.demo.buisness.service;

import Webtech.htw.demo.persistence.entity.ArtikelE;
import Webtech.htw.demo.persistence.entity.ListenEintragE;
import Webtech.htw.demo.persistence.repo.ArtikelERepo;
import Webtech.htw.demo.persistence.repo.ListenEintragERepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
public class ListenEintragEService {
    @Autowired
    ListenEintragERepo repo;
    @Autowired
    ArtikelERepo artikelRepo;

    // Alle Einträge einer Liste ("EINKAUF", "STOCK" oder "FAVORIT") holen, die diesem Nutzer gehören
    // (wie getAllOwnedBy im ThingService vom Prof: erst holen, dann in Java filtern)
    public List<ListenEintragE> getListe(String liste, String owner) {
        List<ListenEintragE> ergebnis = new ArrayList<>();
        for (ListenEintragE eintrag : repo.findByListe(liste)) {
            // owner.equals(...) statt eintrag.getOwner().equals(...), weil alte Einträge owner = null haben
            if (owner.equals(eintrag.getOwner())) {
                ergebnis.add(eintrag);
            }
        }
        return ergebnis;
    }

    // Artikel auf die Einkaufsliste setzen
    public ListenEintragE hinzufuegen(String name, int menge, String owner) {
        ArtikelE artikel = artikelRepo.save(new ArtikelE(name));

        // 3. Eintrag auf der Einkaufsliste anlegen
        ListenEintragE eintrag = new ListenEintragE(artikel, menge, "EINKAUF", owner);
        return (ListenEintragE) repo.save(eintrag);
    }

    public void abhaken(Long eintragId) {
        ListenEintragE eintrag = (ListenEintragE) repo.findById(eintragId).get();

        eintrag.setListe("STOCK");
        repo.save(eintrag);

    }

    public void abschließen(List<Long> ids){
        for (Long id : ids){
            abhaken(id);
        }
    }

    //einträge jetzt auch löschen können
    public void löschen(long eintragId){
        repo.deleteById(eintragId);
    }

    // Artikel als Favorit speichern (eigene "Liste" FAVORIT)
    public ListenEintragE favoritHinzufuegen(String name, int menge, String owner) {
        ArtikelE artikel = artikelRepo.save(new ArtikelE(name));
        ListenEintragE eintrag = new ListenEintragE(artikel, menge, "FAVORIT", owner);
        return (ListenEintragE) repo.save(eintrag);
    }
}
