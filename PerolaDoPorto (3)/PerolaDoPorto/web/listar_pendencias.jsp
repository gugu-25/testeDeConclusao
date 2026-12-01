<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
    <head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Pendências</title><link rel="stylesheet" href="css/estilo.css"></head>
    <body><div class="page-shell"><%@include file="banner.jsp" %><%@include file="menu.jsp" %><main class="content">
        <div class="hero"><div><span class="eyebrow">Diária ${idDiariaSelecionada}</span><h2>Pendências</h2><p>Adicione e acompanhe os valores pendentes desta diária.</p></div><a class="btn btn-primary" href="gerenciar_pendencias.do?acao=nova&idDiaria=${idDiariaSelecionada}">Adicionar pendência</a></div>
        <section class="table-wrap"><table><thead><tr><th>Descrição</th><th>Valor</th><th>Registro</th><th>Status</th><th>Opções</th></tr></thead><tbody>
            <c:forEach var="p" items="${listarTodos}"><tr><td><c:out value="${p.descricao}"/></td><td><fmt:formatNumber value="${p.valor}" type="currency" currencySymbol="R$ " /></td><td><fmt:formatDate value="${p.dataRegistro}" pattern="dd/MM/yyyy" /></td><td>${p.status==1 ? 'Ativa' : 'Inativa'}</td><td><a class="btn btn-primary" href="gerenciar_pendencias.do?acao=alterar&idPendencias=${p.idPendencias}">Editar</a><button class="btn btn-danger" type="button" onclick="desativar(${p.idPendencias})">Desativar</button></td></tr></c:forEach>
            <c:if test="${empty listarTodos}"><tr><td colspan="5">Nenhuma pendência cadastrada para esta diária.</td></tr></c:if>
        </tbody></table></section>
    </main></div><script>function desativar(id){if(confirm('Desativar esta pendência?')){window.location.href='gerenciar_pendencias.do?acao=desativar&idPendencias='+id;}}</script></body>
</html>
