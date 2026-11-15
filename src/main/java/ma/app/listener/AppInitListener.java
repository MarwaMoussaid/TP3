
package ma.app.listener;

import ma.eniad.app.dao.ProduitDaoJdbc;
import ma.eniad.app.dao.ProduitDao;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        ProduitDao produitDao = new ProduitDaoJdbc();
        context.setAttribute("produitDao", produitDao);
    }
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
    }
}
