
package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ma.app.model.Vente;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        String sqlProduit = "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE";
        String sqlStock = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        String sqlVente = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection connexion = FabriqueConnexion.obtenirConnexion()) {
            connexion.setAutoCommit(false);
            try {
                BigDecimal prix;
                int stock;

                try (PreparedStatement ps = connexion.prepareStatement(sqlProduit)) {
                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DonneesException("Produit introuvable", new SQLException("Produit introuvable"));
                        }

                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }

                if (stock < quantite) {
                    throw new StockInsuffisantException("Stock insuffisant");
                }

                try (PreparedStatement ps = connexion.prepareStatement(sqlStock)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = connexion.prepareStatement(sqlVente)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }

                connexion.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    connexion.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }

    @Override
    public List<Vente> lister() {

        List<Vente> ventes = new ArrayList<>();

        String sql = "SELECT v.id, p.nom, v.quantite, v.prix_unitaire, v.date_vente " +
                     "FROM vente v JOIN produit p ON v.produit_id = p.id " +
                     "ORDER BY v.date_vente DESC";

        try (Connection connexion = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ventes.add(new Vente(
                    rs.getLong("id"),
                    rs.getString("nom"),
                    rs.getInt("quantite"),
                    rs.getBigDecimal("prix_unitaire"),
                    rs.getTimestamp("date_vente").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la récupération de l'historique des ventes", e);
        }

        return ventes;
    }
}
