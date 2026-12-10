package ma.eniad.app.dao;
import java.util.List;
import ma.app.model.Vente;
public interface VenteDao {
    void enregistrer(long produitId, int quantite);
    long compterPourProduit(long produitId);
    List<Vente> lister();
} 