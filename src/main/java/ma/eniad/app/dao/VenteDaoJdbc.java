package ma.eniad.app.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import ma.app.model.Vente;
@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {
	@Resource(name = "mon-app/jdbc/boutique")
    private DataSource dataSource;
    @Override
    public void enregistrer(long produitId, int quantite) {
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) SELECT id, ?, prix FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, produitId);
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit introuvable", new SQLException("Produit introuvable"));
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de l'enregistrement de la vente", e);
        }
    }
    @Override
    public long compterPourProduit(long produitId) {
        String sql = "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, produitId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors du comptage des ventes", e);
        }
        return 0;
    }
    @Override
    public List<Vente> lister() {
        List<Vente> ventes = new ArrayList<>();
        String sql = "SELECT v.id, p.nom, v.quantite, v.prix_unitaire, v.date_vente " +
                     "FROM vente v JOIN produit p ON v.produit_id = p.id " +
                     "ORDER BY v.date_vente DESC";
        try (Connection connexion = dataSource.getConnection();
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
