<%@ page contentType="text/html; charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Erreur de connexion</title>
</head>
<body>
    <h2>Impossible de se connecter à la base de données</h2>
    <p>Veuillez vérifier que le serveur MySQL est démarré.</p>
    <a href="${pageContext.request.contextPath}/produits">Réessayer</a>
</body>
</html>