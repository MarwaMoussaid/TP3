1) si on utilise new on crée un objet normal Java et pas un EJB, alors l'injection des DAO et la gestion automatique des transactions ne fonctionneront pas correctement
4) PanierService est un EJB Stateful, donc il garde les données du panier, la servlet est partagée entre plusieurs utilisateurs si on utilise directement un seul champ injecté, les utilisateurs peuvent partager le même panier 
