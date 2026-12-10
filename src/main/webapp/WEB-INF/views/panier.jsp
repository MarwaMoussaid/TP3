<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Mon panier</title>
</head>
<body>
    <h2>Mon panier</h2>
    <c:if test="${not empty message}">
        <p><c:out value="${message}"/></p>
    </c:if>
    <a href="${pageContext.request.contextPath}/produits">Continuer les achats</a>
    <table border="1" cellpadding="8">
        <thead>
            <tr>
                <th>Produit</th>
                <th>Prix unitaire</th>
                <th>Quantité</th>
                <th>Sous-total</th>
                <th>Action</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="ligne" items="${lignes}">
                <tr>
                    <td><c:out value="${ligne.produit.nom}"/></td>
                    <td>
                        <fmt:formatNumber value="${ligne.produit.prix}" minFractionDigits="2"/>
                    </td>
                    <td><c:out value="${ligne.quantite}"/></td>
                    <td>
                        <fmt:formatNumber value="${ligne.sousTotal}" minFractionDigits="2"/>
                    </td>
                    <td>
                        <form action="${pageContext.request.contextPath}/panier" method="post">
                            <input type="hidden" name="action" value="retirer">
                            <input type="hidden" name="produitId" value="${ligne.produit.id}">
                            <button type="submit">Retirer</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty lignes}">
                <tr>
                    <td colspan="5">Votre panier est vide.</td>
                </tr>
            </c:if>
        </tbody>
    </table>
    <h3>Total :
        <fmt:formatNumber value="${total}" minFractionDigits="2"/> DH
    </h3>
    <c:if test="${not empty lignes}">
        <form action="${pageContext.request.contextPath}/panier" method="post">
            <input type="hidden" name="action" value="commander">
            <button type="submit">Commander</button>
        </form>
    </c:if>
</body>
</html>
