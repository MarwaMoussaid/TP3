package ma.eniad.app.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import ma.app.model.Produit;
@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {
	@Resource(name = "mon-app/jdbc/boutique")
    private DataSource dataSource;
    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
            rs.getLong("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getBigDecimal("prix"),
            rs.getInt("stock")
        );
    }
    @Override
    public List<Produit> trouverTous() {
        String sql = "SELECT id, nom, description, prix, stock FROM produit ORDER BY id";
        List<Produit> produits = new ArrayList<>();
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                produits.add(versProduit(rs));
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la récupération des produits", e);
        }
        return produits;
    }
    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche du produit", e);
        }
        return Optional.empty();
    }
    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        if (motCle == null) {
            motCle = "";
        }
        String colonne = switch (tri == null ? "nom" : tri) {
            case "prix" -> "prix ASC";
            case "prix_desc" -> "prix DESC";
            case "stock" -> "stock ASC";
            default -> "nom ASC";
        };
        String sql = "SELECT id, nom, description, prix, stock FROM produit "
                + "WHERE nom LIKE ? OR description LIKE ? ORDER BY " + colonne;
        List<Produit> produits = new ArrayList<>();
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche des produits", e);
        }
        return produits;
    }
    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création du produit", e);
        }
    }
    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification du produit", e);
        }
    }
    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                throw new ContrainteException("Impossible de supprimer ce produit car il est utilisé dans une vente", e);
            }
            throw new DonneesException("Erreur lors de la suppression du produit", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection connexion = dataSource.getConnection();
             PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la diminution du stock", e);
        }
    }

}
