<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="pt-BR">
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title><c:choose><c:when test="${sessionScope.diaria.idDiaria > 0}">Editar diária</c:when><c:otherwise>Finalizar diária</c:otherwise></c:choose></title>
        <link rel="stylesheet" href="css/estilo.css">
    </head>
    <body>
        <div class="page-shell">
            <%@include file="banner.jsp" %>
            <%@include file="menu.jsp" %>
            <main class="content">
                <div class="form-card">
                    <div class="form-header"><h3><c:choose><c:when test="${sessionScope.diaria.idDiaria > 0}">Editar diária</c:when><c:otherwise>Dados da diária</c:otherwise></c:choose></h3></div>
                    <form method="POST" action="gerenciar_diaria.do">
                        <input type="hidden" name="acao" value="gravar">
                        <input type="hidden" name="idDiaria" value="${sessionScope.diaria.idDiaria}">
                        <div class="form-grid">
                            <div class="form-field full">
                                <label for="descricao">Descrição</label>
                                <input type="text" id="descricao" name="descricao" maxlength="100" value="<c:out value='${sessionScope.diaria.descricao}'/>" <c:if test="${not empty sessionScope.diaria.carrinhoQuarto}">readonly</c:if> required>
                            </div>
                            <div class="form-field">
                                <label for="valorDiaria">Valor por noite (todos os quartos)</label>
                                <input type="number" id="valorDiaria" name="valorDiaria" min="0" step="0.01" value="${sessionScope.diaria.valorDiaria}" readonly required>
                            </div>
                            <div class="form-field">
                                <label for="valorTotal">Valor total</label>
                                <input type="number" id="valorTotal" name="valorTotal" min="0" step="0.01" value="${sessionScope.diaria.valorTotal}" readonly required>
                            </div>
                            <div class="form-field">
                                <label for="statusHospedagem">Status da hospedagem</label>
                                <select id="statusHospedagem" name="statusHospedagem" required>
                                    <option value="1" <c:if test="${sessionScope.diaria.statusHospedagem==1}">selected</c:if>>Ativa</option>
                                    <option value="2" <c:if test="${sessionScope.diaria.statusHospedagem==2}">selected</c:if>>Inativa</option>
                                </select>
                            </div>
                            <div class="form-field">
                                <label for="statusPagamento">Status do pagamento</label>
                                <select id="statusPagamento" name="statusPagamento" required>
                                    <option value="1" <c:if test="${sessionScope.diaria.statusPagamento==1}">selected</c:if>>Pendente</option>
                                    <option value="2" <c:if test="${sessionScope.diaria.statusPagamento==2}">selected</c:if>>Pago</option>
                                </select>
                            </div>
                            <div class="form-field">
                                <label for="feitoEm">Data do registro</label>
                                <fmt:formatDate value="${sessionScope.diaria.feitoEm}" pattern="yyyy-MM-dd" var="feitoEmFormatado"/>
                                <input type="date" id="feitoEm" name="feitoEm" value="${feitoEmFormatado}" required>
                            </div>
                            <div class="form-field">
                                <label for="pagoEm">Data do pagamento</label>
                                <fmt:formatDate value="${sessionScope.diaria.pagoEm}" pattern="yyyy-MM-dd" var="pagoEmFormatado"/>
                                <input type="date" id="pagoEm" name="pagoEm" value="${pagoEmFormatado}">
                            </div>
                        </div>
                        <section class="stay-summary" aria-labelledby="stay-summary-title">
                            <div class="stay-summary-heading">
                                <div>
                                    <span class="eyebrow">Resumo da reserva</span>
                                    <h3 id="stay-summary-title">Valor da hospedagem</h3>
                                </div>
                                <strong id="stay-summary-total" class="stay-summary-total">R$ 0,00</strong>
                            </div>
                            <div class="stay-summary-rooms" id="stay-summary-rooms">
                                <c:choose>
                                    <c:when test="${not empty sessionScope.diaria.carrinhoQuarto}">
                                        <c:forEach var="item" items="${sessionScope.diaria.carrinhoQuarto}">
                                            <fmt:formatDate value="${item.checkIn}" pattern="yyyy-MM-dd" var="checkInResumo"/>
                                            <fmt:formatDate value="${item.checkOut}" pattern="yyyy-MM-dd" var="checkOutResumo"/>
                                            <fmt:formatNumber value="${item.valorAtual}" type="currency" currencySymbol="R$ " var="valorNoiteResumo"/>
                                            <div class="stay-summary-room"
                                                 data-check-in="${checkInResumo}"
                                                 data-check-out="${checkOutResumo}"
                                                 data-room-number="${item.quarto.numero}"
                                                 data-room-type="${item.quarto.tipo}"
                                                 data-room-rate="${item.valorAtual}">
                                                <span>Quarto ${item.quarto.numero} — ${item.quarto.tipo == 1 ? 'Standard' : item.quarto.tipo == 2 ? 'Luxo' : item.quarto.tipo == 3 ? 'Suíte' : 'Tipo não informado'}</span>
                                                 <small>${checkInResumo} — ${checkOutResumo} · ${valorNoiteResumo}/noite</small>
                                                <strong class="stay-room-subtotal">R$ 0,00</strong>
                                            </div>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="stay-summary-empty">Nenhum quarto vinculado a esta diária.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </section>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-success"><c:choose><c:when test="${sessionScope.diaria.idDiaria > 0}">Salvar alterações</c:when><c:otherwise>Gravar diária</c:otherwise></c:choose></button>
                            <c:choose>
                                <c:when test="${sessionScope.diaria.idDiaria > 0}">
                                    <a href="gerenciar_diaria.do?acao=listarTodos" class="btn btn-warning">Voltar às diárias</a>
                                </c:when>
                                <c:otherwise>
                                    <a href="form_diaria.jsp" class="btn btn-warning">Voltar aos quartos</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </form>
                </div>
            </main>
        </div>
        <script>
            function toggleMenu() {
                document.getElementById("nav-links").classList.toggle("show");
            }

            (function () {
                var valorDiariaInput = document.getElementById("valorDiaria");
                var valorTotalInput = document.getElementById("valorTotal");
                var descricaoInput = document.getElementById("descricao");
                var totalLabel = document.getElementById("stay-summary-total");
                var roomRows = document.querySelectorAll(".stay-summary-room");
                var nomesTipos = {
                    "1": "Standard",
                    "2": "Luxo",
                    "3": "Suíte"
                };

                function parseDateLocal(valor) {
                    if (!valor) {
                        return null;
                    }
                    var partes = valor.split("-");
                    if (partes.length !== 3) {
                        return null;
                    }
                    return new Date(
                        parseInt(partes[0], 10),
                        parseInt(partes[1], 10) - 1,
                        parseInt(partes[2], 10)
                    );
                }

                function calcularNoites(checkIn, checkOut) {
                    var entrada = parseDateLocal(checkIn);
                    var saida = parseDateLocal(checkOut);
                    if (!entrada || !saida) {
                        return 0;
                    }
                    var diferenca = saida.getTime() - entrada.getTime();
                    return Math.max(0, Math.round(diferenca / 86400000));
                }

                function formatarMoeda(valor) {
                    return valor.toLocaleString("pt-BR", {
                        style: "currency",
                        currency: "BRL"
                    });
                }

                function atualizarResumo() {
                    if (roomRows.length === 0) {
                        totalLabel.textContent = formatarMoeda(
                            parseFloat(String(valorTotalInput.value || "0").replace(",", ".")) || 0
                        );
                        return;
                    }

                    var diaria = 0;
                    var total = 0;
                    var quartosPorTipo = {};
                    var ordemTipos = [];

                    roomRows.forEach(function (row) {
                        var tarifa = parseFloat(row.getAttribute("data-room-rate") || "0");
                        if (!isFinite(tarifa) || tarifa < 0) {
                            tarifa = 0;
                        }
                        diaria += tarifa;

                        var noites = calcularNoites(
                            row.getAttribute("data-check-in"),
                            row.getAttribute("data-check-out")
                        );
                        var subtotal = tarifa * noites;
                        total += subtotal;

                        var subtotalLabel = row.querySelector(".stay-room-subtotal");
                        if (subtotalLabel) {
                            subtotalLabel.textContent =
                                formatarMoeda(subtotal) +
                                " · " + noites + (noites === 1 ? " diária" : " diárias");
                        }

                        var numero = row.getAttribute("data-room-number");
                        var tipo = nomesTipos[row.getAttribute("data-room-type")];
                        if (numero && tipo) {
                            var tipoId = row.getAttribute("data-room-type");
                            if (!quartosPorTipo[tipoId]) {
                                quartosPorTipo[tipoId] = [];
                                ordemTipos.push(tipoId);
                            }
                            quartosPorTipo[tipoId].push(numero);
                        }
                    });

                    valorDiariaInput.value = diaria.toFixed(2);
                    valorTotalInput.value = total.toFixed(2);
                    totalLabel.textContent = formatarMoeda(total);
                    if (roomRows.length === 1 && ordemTipos.length === 1) {
                        descricaoInput.value = "Quarto " + nomesTipos[ordemTipos[0]];
                    } else if (ordemTipos.length > 0) {
                        var descricaoCompleta = "Quartos: " + ordemTipos.map(function (tipoId) {
                            return nomesTipos[tipoId] + " (" + quartosPorTipo[tipoId].join(", ") + ")";
                        }).join("; ");
                        if (descricaoCompleta.length <= 100) {
                            descricaoInput.value = descricaoCompleta;
                        } else {
                            descricaoInput.value = "Quartos: " + ordemTipos.map(function (tipoId) {
                                return nomesTipos[tipoId] + " (" + quartosPorTipo[tipoId].length + " quartos)";
                            }).join("; ");
                        }
                    }
                }
                atualizarResumo();
            }());
        </script>
    </body>
</html>
