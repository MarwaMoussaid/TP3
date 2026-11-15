package ma.app.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Vente {

    private long id;
    private String nomProduit;
    private int quantite;
    private BigDecimal prixUnitaire;
    private LocalDateTime dateVente;

    public Vente(long id, String nomProduit, int quantite, BigDecimal prixUnitaire, LocalDateTime dateVente) {
        this.id = id;
        this.nomProduit = nomProduit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.dateVente = dateVente;
    }

    public long getId() {
        return id;
    }

    public String getNomProduit() {
        return nomProduit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public LocalDateTime getDateVente() {
        return dateVente;
    }
}
