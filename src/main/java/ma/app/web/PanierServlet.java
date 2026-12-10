package ma.app.web;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import ma.eniad.app.service.PanierService;
import ma.eniad.app.service.RegleMetierException;
@WebServlet("/panier")
public class PanierServlet extends HttpServlet {
    private static final String PANIER_SESSION = "panier";
    private PanierService obtenirPanier(HttpServletRequest req)
            throws ServletException {
        HttpSession session = req.getSession();
        PanierService panier = (PanierService) session.getAttribute(PANIER_SESSION);
        if (panier == null) {
            try {
                InitialContext contexte = new InitialContext();
                panier = (PanierService) contexte.lookup("java:module/PanierService");
                session.setAttribute(PANIER_SESSION, panier);
            } catch (NamingException e) {
                throw new ServletException("Impossible de récupérer le panier", e);
            }
        }
        return panier;
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = obtenirPanier(req);
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        HttpSession session = req.getSession();
        req.setAttribute("message", session.getAttribute("flash"));
        session.removeAttribute("flash");
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        try {
            PanierService panier = obtenirPanier(req);
            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(produitId, quantite);
                session.setAttribute("flash", "Produit ajouté au panier");
            } else if ("retirer".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                panier.retirer(produitId);
                session.setAttribute("flash", "Produit retiré du panier");
            } else if ("commander".equals(action)) {
                panier.commander();
                session.removeAttribute(PANIER_SESSION);
                session.setAttribute("flash", "Commande effectuée avec succès");
            } else {
                session.setAttribute("flash", "Action invalide");
            }
        } catch (RegleMetierException e) {
            session.setAttribute("flash", e.getMessage());
        } catch (NumberFormatException e) {
            session.setAttribute("flash", "Identifiant ou quantité invalide");
        }
        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}