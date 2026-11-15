package ma.app.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.VenteDaoJdbc;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDaoJdbc venteDao = new VenteDaoJdbc();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute("ventes", venteDao.lister());
        req.getRequestDispatcher("/WEB-INF/views/ventes/historique.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession();

        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));

            if (quantite <= 0) {
                session.setAttribute("flash", "La quantité doit être supérieure à zéro");
            } else {
                venteDao.vendre(produitId, quantite);
                session.setAttribute("flash", "Vente effectuée avec succès");
            }

        } catch (StockInsuffisantException e) {
            session.setAttribute("flash", "Stock insuffisant");

        } catch (NumberFormatException e) {
            session.setAttribute("flash", "Identifiant ou quantité invalide");
        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
