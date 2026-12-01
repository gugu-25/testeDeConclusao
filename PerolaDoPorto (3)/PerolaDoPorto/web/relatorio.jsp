<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Relatórios</title>
        <link rel="stylesheet" href="css/estilo.css">
    </head>
    <body>
        <div class="page-shell">
            <%@include file="banner.jsp" %>
            <%@include file="menu.jsp" %>
            <main class="content">
                <section class="hero dashboard-heading">
                    <div><span class="eyebrow">UC045</span><h1>Emitir relatório</h1><p>Selecione o tipo e informe os filtros desejados.</p></div>
                </section>
                <section class="form-card">
                    <c:if test="${not empty erroRelatorio}"><p class="form-error"><c:out value="${erroRelatorio}"/></p></c:if>
                    <form method="post" action="gerenciar_relatorio.do?acao=geral">
                        <div class="form-grid">
                            <div class="form-field"><label for="tipo">Tipo de relatório</label><select id="tipo" name="tipo" required><option value="">Selecione uma opção</option><c:forEach var="tipo" items="${tiposRelatorio}"><option value="${tipo.key}" <c:if test="${tipo.key==tipoSelecionado}">selected</c:if>>${tipo.value}</option></c:forEach></select></div>
                            <div class="form-field"><label for="filtro">Filtro por texto</label><input id="filtro" name="filtro" type="text" value="${filtroSelecionado}" placeholder="Nome ou descrição"></div>
                            <div class="form-field"><label for="dataInicio">Data inicial</label><input id="dataInicio" name="dataInicio" type="date" value="${dataInicioSelecionada}"></div>
                            <div class="form-field"><label for="dataFim">Data final</label><input id="dataFim" name="dataFim" type="date" value="${dataFimSelecionada}"></div>
                        </div>
                        <button type="submit" class="btn btn-primary">Gerar relatório</button>
                    </form>
                </section>
                <c:if test="${not empty colunasRelatorio}"><section class="table-card"><h2>Resultado</h2><c:choose><c:when test="${empty registrosRelatorio}"><p>Nenhum registro encontrado.</p></c:when><c:otherwise><div class="table-responsive"><table><thead><tr><c:forEach var="coluna" items="${colunasRelatorio}"><th>${coluna}</th></c:forEach></tr></thead><tbody><c:forEach var="registro" items="${registrosRelatorio}"><tr><c:forEach var="coluna" items="${colunasRelatorio}"><td><c:out value="${registro[coluna]}"/></td></c:forEach></tr></c:forEach></tbody></table></div></c:otherwise></c:choose></section></c:if>
            </main>
        </div>
    </body>
</html>
