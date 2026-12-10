package ma.eniad.app.service;
import java.util.List;
import java.util.Optional;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;
import ma.app.model.Produit;
@Stateless
public class CatalogueService {
    @Inject
    private ProduitDao produitDao;
    public List<Produit> lister() {
        return produitDao.trouverTous();
    }

public List<Produit> rechercher(String motCle, String tri) {
    return produitDao.rechercher(motCle, tri);
}

    public Optional<Produit> trouver(long id) {
        return produitDao.trouverParId(id);
    }
    public Produit enregistrer(Produit produit) {
        if (produit.getNom() == null || produit.getNom().isBlank()) {
            throw new RegleMetierException("Le nom du produit est obligatoire");
        }
        if (produit.getPrix() == null || produit.getPrix().signum() <= 0) {
            throw new RegleMetierException("Le prix doit être supérieur à zéro");
        }
        if (produit.getStock() < 0) {
            throw new RegleMetierException("Le stock ne peut pas être négatif");
        }
        if (produit.getId() == 0) {
            return produitDao.creer(produit);
        }
        produitDao.modifier(produit);
        return produit;
    }
    public void supprimer(long id) {
        produitDao.supprimer(id);
    }
}
