package ma.eniad.app.service;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.StockInsuffisantException;
import java.util.List;
import ma.app.model.Vente;
@Stateless
public class VenteService {
    @Inject
    private ProduitDao produitDao;
    @Inject
    private VenteDao venteDao;
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être supérieure à zéro");
        }
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException("Stock insuffisant ou produit introuvable");
        }
        venteDao.enregistrer(produitId, quantite);
    }
    public List<Vente> lister() {
        return venteDao.lister();
    }
}
