package ma.eniad.app.dao;

import java.util.List;
import ma.app.model.Vente;

public interface VenteDao {

    void vendre(long produitId, int quantite);

    List<Vente> lister();
}