<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Historique des ventes</title>
</head>
<body>

    <h2>Historique des ventes</h2>

    <a href="${pageContext.request.contextPath}/produits">Retour aux produits</a>

    <table border="1" cellpadding="8">
        <thead>
            <tr>
                <th>ID</th>
                <th>Produit</th>
                <th>Quantité</th>
                <th>Prix unitaire</th>
                <th>Date de vente</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="vente" items="${ventes}">
                <tr>
                    <td><c:out value="${vente.id}"/></td>
                    <td><c:out value="${vente.nomProduit}"/></td>
                    <td><c:out value="${vente.quantite}"/></td>
                    <td>
                        <fmt:formatNumber value="${vente.prixUnitaire}" minFractionDigits="2"/>
                    </td>
                    <td>
                        <c:out value="${vente.dateVente}"/>
                    </td>
                </tr>
            </c:forEach>

            <c:if test="${empty ventes}">
                <tr>
                    <td colspan="5">Aucune vente enregistrée.</td>
                </tr>
            </c:if>
        </tbody>
    </table>

</body>
</html>
