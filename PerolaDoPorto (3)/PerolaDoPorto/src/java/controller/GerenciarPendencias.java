package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Pendencias;
import model.PendenciasDAO;

public class GerenciarPendencias extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");
        String idPendenciasStr = request.getParameter("idPendencias");
        String idDiariaStr = request.getParameter("idDiaria");
        Pendencias p = new Pendencias();
        
        try {
            PendenciasDAO pDAO = new PendenciasDAO();
            int idPendencias = 0;
            
            if (acao == null) {
                acao = "listarTodos";
            }
            
            if (acao.equals("listarTodos")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    int idDiaria = idDiariaStr == null || idDiariaStr.trim().isEmpty() ? 0 : Integer.parseInt(idDiariaStr);
                    ArrayList<Pendencias> listarTodos = idDiaria > 0 ? pDAO.getListaPorDiaria(idDiaria) : pDAO.getLista();
                    request.setAttribute("idDiariaSelecionada", idDiaria);
                    if (true) {
                        RequestDispatcher disp = 
                                getServletContext().getRequestDispatcher("/listar_pendencias.jsp");
                        request.setAttribute("listarTodos", listarTodos);
                        disp.forward(request, response);
                    } else {
                        exibirMensagem("Lista de pendências vazia", true, "form_pendencias.jsp", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            } 
            else if (acao.equals("nova")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    request.setAttribute("idDiariaSelecionada", idDiariaStr);
                    getServletContext().getRequestDispatcher("/form_pendencias.jsp").forward(request, response);
                }
            }
            else if (acao.equals("alterar")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    try {
                        idPendencias = Integer.parseInt(idPendenciasStr);
                        p = pDAO.getCarregaPorID(idPendencias);
                        
                        if (p.getIdPendencias() > 0) {
                            RequestDispatcher disp = 
                                    getServletContext().getRequestDispatcher("/form_pendencias.jsp");
                            request.setAttribute("pendencias", p);
                            request.setAttribute("idDiariaSelecionada", p.getIdDiaria());
                            disp.forward(request, response);
                        } else {
                            exibirMensagem("Pendência não encontrada", false, "", response);
                        }
                    } catch (NumberFormatException e) {
                        exibirMensagem("ID de Pendência inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            } 
            else if (acao.equals("desativar")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    try {
                        idPendencias = Integer.parseInt(idPendenciasStr);
                        p.setIdPendencias(idPendencias);
                        
                        if (pDAO.desativar(p)) {
                            exibirMensagem("Pendência desativada com sucesso", true, "gerenciar_pendencias.do?acao=listarTodos", response);
                        } else {
                            exibirMensagem("Erro ao desativar a Pendência", false, "", response);
                        }
                    } catch (NumberFormatException e) {
                        exibirMensagem("ID de Pendência inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            }
            
        } catch (Exception e) {
            Logger.getLogger(GerenciarPendencias.class.getName()).log(Level.SEVERE,
                    "Erro ao acessar pendencias", e);
            String detalhe = e.getMessage() == null ? e.toString() : e.getMessage();
            exibirMensagem("Erro ao acessar o banco\\n\\n" + detalhe, false, "", response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        ArrayList<String> erros = new ArrayList<>();
        
        String idPendenciasStr = request.getParameter("idPendencias");
        String descricao = request.getParameter("descricao");
        String valorStr = request.getParameter("valor");
        String dataRegistroStr = request.getParameter("dataRegistro");
        String statusStr = request.getParameter("status");
        String idDiariaStr = request.getParameter("idDiaria");
        
        try {
            PendenciasDAO pDAO = new PendenciasDAO();
            int idPendencias = 0;
            double valor = 0.0;
            int status = 0;
            int idDiaria = 0;
            Date dataRegistro = new Date();
            
            if (idPendenciasStr != null && !idPendenciasStr.trim().isEmpty()) {
                try {
                    idPendencias = Integer.parseInt(idPendenciasStr);
                } catch (NumberFormatException n) {
                    erros.add("ID de Pendência inválido");
                }
            }
            
            if (valorStr != null && !valorStr.trim().isEmpty()) {
                try {
                    String valorNormalizado = valorStr.trim().replace(",", ".");
                    valor = Double.parseDouble(valorNormalizado);
                } catch (NumberFormatException n) {
                    erros.add("Valor inválido");
                }
            } else {
                erros.add("O campo valor é obrigatório");
            }
            
            if (statusStr != null && !statusStr.trim().isEmpty()) {
                try {
                    status = Integer.parseInt(statusStr);
                } catch (NumberFormatException n) {
                    erros.add("Status inválido");
                }
            }
            
            if (idDiariaStr != null && !idDiariaStr.trim().isEmpty()) {
                try {
                    idDiaria = Integer.parseInt(idDiariaStr);
                    if (idDiaria <= 0) {
                        erros.add("Selecione uma Diária válida");
                    }
                } catch (NumberFormatException n) {
                    erros.add("ID da Diária inválido");
                }
            } else {
                erros.add("A Diária é obrigatória");
            }
            
            if (descricao == null || descricao.trim().isEmpty()) {
                erros.add("O campo descrição é obrigatório");
            }
            
            if (dataRegistroStr != null && !dataRegistroStr.trim().isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    dataRegistro = sdf.parse(dataRegistroStr);
                } catch (Exception e) {
                    erros.add("Data de registro inválida");
                }
            }
            
            if (erros.size() > 0) {
                StringBuilder campos = new StringBuilder();
                for (String erro : erros) {
                    campos.append("\\n - ").append(erro);
                }
                exibirMensagem("Preencha o(s) campo(s):" + campos.toString(), false, "", response);
            } else {
                Pendencias p = new Pendencias();
                p.setIdPendencias(idPendencias);
                p.setDescricao(descricao);
                p.setValor(valor);
                p.setDataRegistro(dataRegistro);
                p.setStatus(status);
                
                boolean sucesso = pDAO.gravar(p, idDiaria);
                if (sucesso) {
                    exibirMensagem("Pendência gravada com sucesso", true,
                            "gerenciar_pendencias.do?acao=listarTodos&idDiaria=" + idDiaria, response);
                } else {
                    exibirMensagem("Erro ao gravar a Pendência", false, "", response);
                }
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(GerenciarPendencias.class.getName()).log(Level.SEVERE, null, ex);
            exibirMensagem("Erro na classe de conexão", false, "", response);
        }
    }

    private static void exibirMensagem(String mensagem, boolean resposta,
                String link, HttpServletResponse response) throws IOException {
        boolean sucesso = resposta && mensagem != null && mensagem.contains("sucesso");
        DialogoUtil.exibir(response, mensagem, sucesso, resposta ? link : null, !resposta);
    }

    @Override
    public String getServletInfo() {
        return "Gerenciador de Pendências";
    }
}
