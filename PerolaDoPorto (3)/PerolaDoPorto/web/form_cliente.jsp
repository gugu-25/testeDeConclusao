<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Cadastro de Cliente</title>
        <link rel="stylesheet" href="css/estilo.css">
        <script src="js/app-dialog.js"></script>
    </head>
    <body>
        <div class="page-shell">
            <%@include file="banner.jsp" %>
            <%@include file="menu.jsp" %>

            <div class="content">
                <div class="form-card">
                    <div class="form-header">
                        <div>
                            <span class="eyebrow">Cadastro hoteleiro</span>
                            <h3>Dados do Cliente</h3>
                            <p>Preencha as informações para registrar o hóspede ou empresa.</p>
                        </div>
                        <span class="form-header-icon" aria-hidden="true">
                            <svg viewBox="0 0 24 24" focusable="false">
                                <path d="M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm-7 8a7 7 0 0 1 14 0" fill="none" stroke="currentColor" stroke-linecap="round" stroke-width="1.8"/>
                            </svg>
                        </span>
                    </div>

                    <form id="form-cliente" method="POST" action="gerenciar_cliente.do">
                        <input type="hidden" name="idCliente" id="idCliente" value="${cliente.idCliente}"/>
                        <c:choose>
                            <c:when test="${cliente.idCliente > 0}">
                                <input type="hidden" name="acao" value="alterar"/>
                            </c:when>
                            <c:otherwise>
                                <input type="hidden" name="acao" value="cadastrar"/>
                            </c:otherwise>
                        </c:choose>

                        <div class="form-grid">
                            <div class="form-field full">
                                <label for="nomeRazao">Nome/Razão Social</label>
                                <input type="text" name="nomeRazao" id="nomeRazao" value="${cliente.nomeRazao}" required/>
                            </div>

                            <div class="form-row document-row">
                                <div class="form-field">
                                    <label for="documento">CPF ou CNPJ</label>
                                    <input type="text" id="documento" name="cpfCnpj" maxlength="18"
                                           inputmode="numeric" autocomplete="off"
                                           value="${cliente.cpfCnpj}"
                                           oninput="aplicarMascaraCpfCnpj(this)" />
                                </div>

                                <div class="form-field">
                                    <label for="rgIe">RG/IE</label>
                                    <input type="text" name="rgIe" id="rgIe" value="${cliente.rgIe}"/>
                                </div>

                                <div class="form-field">
                                    <label for="dataNascAbertura">Data de Nascimento/Abertura</label>
                                    <input type="date" name="dataNascAbertura" id="dataNascAbertura" value="${cliente.dataNascAbertura}"/>
                                </div>
                            </div>
                            
                            <div class="form-field">
                                <label for="tipo">Tipo</label>
                                <select name="tipo" id="tipo" required>
                                    <option value="">Selecione</option>
                                    <option value="1" <c:if test="${cliente.tipo==1}">selected</c:if>>Pessoa Física</option>
                                    <option value="2" <c:if test="${cliente.tipo==2}">selected</c:if>>Pessoa Jurídica</option>
                                </select>
                            </div>

                            <div class="form-field">
                                <label for="status">Status</label>
                                <select name="status" id="status" required>
                                    <option value="">Selecione</option>
                                    <option value="1" <c:if test="${cliente.status==1}">selected</c:if>>Ativo</option>
                                    <option value="2" <c:if test="${cliente.status==2}">selected</c:if>>Inativo</option>
                                </select>
                            </div>
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn-success">
                                ${cliente.idCliente > 0 ? 'Salvar alterações' : 'Cadastrar'}
                            </button>
                            <a href="gerenciar_cliente.do?acao=listarTodos" class="btn btn-warning">Voltar</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <script>
            function aplicarMascaraCpfCnpj(campo) {
                var quantidadeDigitos = campo.value.replace(/\D/g, '').length;
                var valor = campo.value.replace(/\D/g, '');

                if (valor.length <= 11) {
                    valor = valor.replace(/(\d{3})(\d)/, '$1.$2');
                    valor = valor.replace(/(\d{3})(\d)/, '$1.$2');
                    valor = valor.replace(/(\d{3})(\d{1,2})$/, '$1-$2');
                } else {
                    valor = valor.replace(/^(\d{2})(\d)/, '$1.$2');
                    valor = valor.replace(/^(\d{2})\.(\d{3})(\d)/, '$1.$2.$3');
                    valor = valor.replace(/\.(\d{3})(\d)/, '.$1/$2');
                    valor = valor.replace(/(\d{4})(\d)/, '$1-$2');
                }
                campo.value = valor;

                var tipo = document.getElementById("tipo");
                tipo.value = quantidadeDigitos === 0 ? ""
                        : quantidadeDigitos <= 11 ? "1" : "2";
            }

            var documentoInicial = document.getElementById("documento");
            if (documentoInicial.value.replace(/\D/g, '').length > 0) {
                aplicarMascaraCpfCnpj(documentoInicial);
            }

            function validarCPF(valor) {
                var cpf = valor.replace(/\D/g, '');
                if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {
                    return false;
                }
                var soma = 0;
                for (var i = 0; i < 9; i++) {
                    soma += Number(cpf.charAt(i)) * (10 - i);
                }
                var primeiroDigito = (soma * 10) % 11;
                if (primeiroDigito === 10) {
                    primeiroDigito = 0;
                }
                if (primeiroDigito !== Number(cpf.charAt(9))) {
                    return false;
                }
                soma = 0;
                for (var j = 0; j < 10; j++) {
                    soma += Number(cpf.charAt(j)) * (11 - j);
                }
                var segundoDigito = (soma * 10) % 11;
                if (segundoDigito === 10) {
                    segundoDigito = 0;
                }
                return segundoDigito === Number(cpf.charAt(10));
            }

            function validarCNPJ(valor) {
                var cnpj = valor.replace(/\D/g, '');
                if (cnpj.length !== 14 || /^(\d)\1{13}$/.test(cnpj)) {
                    return false;
                }
                var pesosPrimeiroDigito = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
                var soma = 0;
                for (var i = 0; i < pesosPrimeiroDigito.length; i++) {
                    soma += Number(cnpj.charAt(i)) * pesosPrimeiroDigito[i];
                }
                var resto = soma % 11;
                var primeiroDigito = resto < 2 ? 0 : 11 - resto;
                if (primeiroDigito !== Number(cnpj.charAt(12))) {
                    return false;
                }
                var pesosSegundoDigito = [6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2];
                soma = 0;
                for (var j = 0; j < pesosSegundoDigito.length; j++) {
                    soma += Number(cnpj.charAt(j)) * pesosSegundoDigito[j];
                }
                resto = soma % 11;
                var segundoDigito = resto < 2 ? 0 : 11 - resto;
                return segundoDigito === Number(cnpj.charAt(13));
            }

            document.getElementById("form-cliente").addEventListener("submit", function (event) {
                var tipo = document.getElementById("tipo").value;
                var documento = document.getElementById("documento").value;
                var valido = tipo === "1" ? validarCPF(documento)
                        : tipo === "2" ? validarCNPJ(documento) : true;
                if (!valido) {
                    event.preventDefault();
                    appMessage(tipo === "1" ? "CPF inválido." : "CNPJ inválido.", {
                        title: "Documento inválido",
                        type: "error"
                    });
                }
            });

            function toggleMenu() {
                var menu = document.getElementById("nav-links");
                menu.classList.toggle("show");
            }
        </script>
        <c:if test="${not empty mensagemErro}">
            <div id="mensagem-erro-cliente" hidden><c:out value="${mensagemErro}"/></div>
            <script>
                appMessage(document.getElementById("mensagem-erro-cliente").textContent, {
                    title: "Dados inválidos",
                    type: "error"
                });
            </script>
        </c:if>
    </body>
</html>
