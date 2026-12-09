1) Les classes que j'ai modifiées sont :
ProduitServlet 
AppInitListener 
AuthFilter 
Les classes qui ne sont pas changées sont :
Produit 
LoginServlet 
LogoutServlet
avec la création de nouvelles classes
le MVC et l'interface DAO permettent de séparer les responsabilités, si on veut modifier quelque chose on fait les changements sans modifier tout le projet
2)On ne peut pas utiliser ORDER BY? pour remplacer un nom de colonne, car PreparedStatement n'utilise pas les noms des colonnes, elles utilise le paramètre : "?"
le test avec ' OR '1'='1 a montré que aucun produit n'a été affiché comme résultat, donc la recherche utilise des paramètres sécurisés par PreparedStatement,
au lieu de concaténer directement la saisie de l'utilisateur dans la requête SQL
3) avec la transaction: l'insertion échoue car la table ventes n'existe pas, la méthode rollback() annule aussi la diminution du stock
sans la transaction: l'insertion échoue car la table ventes n'existe pas, mais le stock diminue
 4)  on enregistre le prix unitaire dans la table vente pour conserver le prix exact du produit au moment de la vente
