
package ma.eniad.app.dao;

import ma.app.model.Produit;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDaoMemoire implements ProduitDao {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Clavier", "Clavier de haute qualité permettant de saisir facilement des textes", new BigDecimal("200.00"), 5));
        creer(new Produit(null, "Souris", "Souris optique USB", new BigDecimal("100.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        List<Produit> liste = new ArrayList<>(produits.values());
        liste.sort(Comparator.comparing(Produit::getId));
        return liste;
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String recherche = motCle == null ? "" : motCle.trim().toLowerCase();
        List<Produit> liste = new ArrayList<>();

        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase().contains(recherche)) {
                liste.add(p);
            }
        }

        Comparator<Produit> comparateur;
        switch (tri == null ? "nom" : tri) {
            case "prix":
                comparateur = Comparator.comparing(Produit::getPrix);
                break;
            case "prix_desc":
                comparateur = Comparator.comparing(Produit::getPrix).reversed();
                break;
            case "stock":
                comparateur = Comparator.comparingInt(Produit::getStock);
                break;
            default:
                comparateur = Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        }

        liste.sort(comparateur);
        return liste;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
