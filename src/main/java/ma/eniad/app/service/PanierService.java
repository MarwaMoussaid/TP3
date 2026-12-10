
package ma.eniad.app.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import ma.app.model.LignePanier;
import ma.app.model.Produit;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.StockInsuffisantException;

@Stateful
public class PanierService implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    private Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être supérieure à zéro");
        }

        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable"));

        LignePanier ligne = lignes.get(produitId);

        if (ligne == null) {
            lignes.put(produitId, new LignePanier(produit, quantite));
        } else {
            ligne.ajouterQuantite(quantite);
        }
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (LignePanier ligne : lignes.values()) {
            total = total.add(ligne.getSousTotal());
        }

        return total;
    }

    @Remove(retainIfException = true)
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void commander() {
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Le panier est vide");
        }

        for (LignePanier ligne : lignes.values()) {
            long produitId = ligne.getProduit().getId();
            int quantite = ligne.getQuantite();

            if (!produitDao.diminuerStock(produitId, quantite)) {
                throw new StockInsuffisantException("Stock insuffisant ou produit introuvable");
            }

            venteDao.enregistrer(produitId, quantite);
        }

        lignes.clear();
    }
}

