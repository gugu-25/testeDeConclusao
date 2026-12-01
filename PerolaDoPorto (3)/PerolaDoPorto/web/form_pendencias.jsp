<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Adicionar pendência</title><link rel="stylesheet" href="css/estilo.css"></head>
<body>
    <div class="page-shell">
        <%@include file="banner.jsp" %>
        <%@include file="menu.jsp" %>
        <main class="content">
            <section class="form-card">
                <div class="form-header">
                    <h2><c:choose><c:when test="${not empty pendencias}">Editar pendência</c:when><c:otherwise>Adicionar pendência</c:otherwise></c:choose></h2>
                    <p>Diária ${idDiariaSelecionada}</p>
                </div>
                <jsp:useBean class="model.ServicoDAO" id="servicosDAO"/>
                <fmt:formatDate value="${pendencias.dataRegistro}" pattern="yyyy-MM-dd" var="dataRegistroFormatada"/>
                <form method="post" action="gerenciar_pendencias.do">
                    <input type="hidden" name="idPendencias" value="${pendencias.idPendencias}">
                    <input type="hidden" name="idDiaria" value="${idDiariaSelecionada}">
                    <input type="hidden" name="status" value="${empty pendencias ? 1 : pendencias.status}">
                    <input type="hidden" name="descricao" id="descricao" value="<c:out value='${pendencias.descricao}'/>">
                    <div class="form-grid">
                        <div class="form-field full">
                            <label for="idServico">Serviço ativo</label>
                            <select id="idServico" name="idServico" onchange="atualizarServico()">
                                <option value="">Manter descrição atual</option>
                                <c:forEach var="servico" items="${servicosDAO.lista}">
                                    <c:if test="${servico.status==1}">
                                        <option value="${servico.idServico}" data-nome="${servico.nome}" data-valor="${servico.valor}">
                                            ${servico.nome} - R$ ${servico.valor}
                                        </option>
                                    </c:if>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-field">
                            <label for="quantidade">Quantidade</label>
                            <input id="quantidade" name="quantidade" type="number" min="1" step="1" value="1" oninput="atualizarServico()">
                        </div>
                        <div class="form-field">
                            <label for="valor">Valor total</label>
                            <input id="valor" name="valor" type="number" min="0" step="0.01" value="${pendencias.valor}" required>
                        </div>
                        <div class="form-field">
                            <label for="dataRegistro">Data de registro</label>
                            <input id="dataRegistro" name="dataRegistro" type="date" value="${dataRegistroFormatada}" required>
                        </div>
                    </div>
                    <div class="form-actions">
                        <button class="btn btn-success" type="submit">Salvar pendência</button>
                        <a class="btn btn-warning" href="gerenciar_pendencias.do?acao=listarTodos&idDiaria=${idDiariaSelecionada}">Voltar</a>
                    </div>
                </form>
            </section>
        </main>
    </div>
    <script>
        function atualizarServico() {
            var servico = document.getElementById('idServico');
            var opcao = servico.options[servico.selectedIndex];
            if (!opcao.value) {
                return;
            }
            var quantidade = Number(document.getElementById('quantidade').value) || 0;
            var valor = Number(opcao.getAttribute('data-valor')) || 0;
            document.getElementById('valor').value = (valor * quantidade).toFixed(2);
            document.getElementById('descricao').value =
                    'Serviço: ' + opcao.getAttribute('data-nome') + ' (x' + quantidade + ')';
        }
    </script>
</body>
</html>
