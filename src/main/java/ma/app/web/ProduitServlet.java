
package ma.app.web;

import jakarta.servlet.ServletException;
import ma.eniad.app.dao.DonneesException;
import ma.eniad.app.dao.ContrainteException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import ma.app.model.Produit;
import ma.eniad.app.dao.ProduitDao;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {
    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");

        if (action == null) {
            try {
                String motCle = req.getParameter("motCle");
                String tri = req.getParameter("tri");
                req.setAttribute("produits", dao.rechercher(motCle, tri));
                req.setAttribute("motCle", motCle);
                req.setAttribute("tri", tri == null ? "nom" : tri);
                req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);
            } catch (DonneesException e) {
                req.getRequestDispatcher("/WEB-INF/views/error-bd.jsp").forward(req, resp);
            }
        }
        else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
        }
        else if ("edit".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                Produit produit = dao.trouverParId(id).orElse(null);

                if (produit == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                req.setAttribute("produit", produit);
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                dao.supprimer(id);
                req.getSession().setAttribute("flash", "Produit supprimé avec succès");
                resp.sendRedirect(req.getContextPath() + "/produits");
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            } catch (ContrainteException e) {
                req.getSession().setAttribute("flash", e.getMessage());
                resp.sendRedirect(req.getContextPath() + "/produits");
            }
            return;
        }

        String idParam = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixParam = req.getParameter("prix");
        String stockParam = req.getParameter("stock");
        Long id = null;

        if (idParam != null && !idParam.isBlank()) {
            try {
                id = Long.parseLong(idParam);
                if (dao.trouverParId(id).isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Map<String, String> erreurs = new HashMap<>();

        if (nom == null) {
            nom = "";
        } else {
            nom = nom.trim();
        }

        if (nom.length() < 2 || nom.length() > 50) {
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères!!!");
        }

        if (description == null) {
            description = "";
        }

        if (description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères!!");
        }

        BigDecimal prix = null;

        try {
            if (prixParam == null || prixParam.isBlank()) {
                erreurs.put("prix", "Le prix est obligatoire!!");
            } else {
                prix = new BigDecimal(prixParam);
                if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                    erreurs.put("prix", "Le prix doit être positif!!");
                }
            }
        } catch (NumberFormatException e) {
            erreurs.put("prix", "Le prix doit être un nombre décimal valide!!");
        }

        int stock = 0;

        try {
            if (stockParam != null && !stockParam.isBlank()) {
                stock = Integer.parseInt(stockParam);
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être supérieur ou égal à 0");
                }
            }
        } catch (NumberFormatException e) {
            erreurs.put("stock", "Le stock doit être un entier valide");
        }

        Produit produit = new Produit(id, nom, description, prix, stock);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            return;
        }

        boolean modification = id != null;

        if (modification) {
            dao.modifier(produit);
            req.getSession().setAttribute("flash", "Produit " + nom + " modifié avec succès.");
        } else {
            dao.creer(produit);
            req.getSession().setAttribute("flash", "Produit " + nom + " enregistré");
        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
