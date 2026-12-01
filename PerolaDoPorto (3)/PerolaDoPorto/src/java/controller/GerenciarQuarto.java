/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Quarto;
import model.QuartoDAO;
import model.TarifaQuarto;

/**
 *
 * @author adm_pfelacio
 */
public class GerenciarQuarto extends HttpServlet {

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        PrintWriter out = response.getWriter();
        String acao = request.getParameter("acao");
        String idQuartoStr = request.getParameter("idQuarto");
        Quarto q = new Quarto();
        
        try {
            QuartoDAO qDAO = new QuartoDAO();
            int idQuarto = 0;
            
            if (acao == null || acao.trim().isEmpty()) {
                acao = "listarTodos";
            }

            if (acao.equals("listarTodos")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    ArrayList<Quarto> listarTodos = new ArrayList<>();
                    listarTodos = qDAO.getLista();
                    if (listarTodos.size() > 0) {
                        RequestDispatcher disp = 
                                getServletContext().getRequestDispatcher("/listar_quarto.jsp");
                        request.setAttribute("listarTodos", listarTodos);
                        disp.forward(request, response);
                    } else {
                        exibirMensagem("Lista vazia", true, "form_quarto.jsp", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            } 
            else if (acao.equals("novo")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    abrirFormulario(request, response, qDAO, q);
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            }
            else if (acao.equals("alterar")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    try {
                        idQuarto = Integer.parseInt(idQuartoStr);
                        q = qDAO.getCarregaPorID(idQuarto);
                        
                        if (q.getIdQuarto() > 0) {
                            abrirFormulario(request, response, qDAO, q);
                        } else {
                            exibirMensagem("Quarto não encontrado", false, "", response);
                        }
                    } catch (NumberFormatException e) {
                        exibirMensagem("ID de Quarto inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            } 
            else if (acao.equals("desativar")) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    try {
                        idQuarto = Integer.parseInt(idQuartoStr);
                        q.setIdQuarto(idQuarto);
                        
                        if (qDAO.desativar(q)) {
                            exibirMensagem("Quarto desativado com sucesso", true, "gerenciar_quarto.do?acao=listarTodos", response);
                        } else {
                            exibirMensagem("Erro ao desativar o Quarto", false, "", response);
                        }
                    } catch (NumberFormatException e) {
                        exibirMensagem("ID de Quarto inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            }
        } catch (Exception e) {
            out.println(e);
            exibirMensagem("Erro ao acessar o banco", false, "", response);
        }
    }

    private void abrirFormulario(HttpServletRequest request, HttpServletResponse response,
            QuartoDAO quartoDAO, Quarto quarto) throws ServletException, IOException {
        Map<Integer, Integer> statusQuartos = new HashMap<>();
        Map<String, Double> tarifasPorTipo = new HashMap<>();
        for (Quarto quartoCadastrado : quartoDAO.getLista()) {
            statusQuartos.put(quartoCadastrado.getNumero(), quartoCadastrado.getStatus());
        }
        for (int tipo = 1; tipo <= 3; tipo++) {
            tarifasPorTipo.put(String.valueOf(tipo), TarifaQuarto.valorPorTipo(tipo));
        }
        if (quarto.getTipo() >= 1 && quarto.getTipo() <= 3) {
            quarto.setValor(TarifaQuarto.valorPorTipo(quarto.getTipo()));
            if (descricaoPadrao(quarto.getDescricao())) {
                quarto.setDescricao(descricaoPadraoTipo(quarto.getTipo()));
            }
        }

        request.setAttribute("quarto", quarto);
        request.setAttribute("statusQuartos", statusQuartos);
        request.setAttribute("tarifasPorTipo", tarifasPorTipo);
        request.getRequestDispatcher("/form_quarto.jsp").forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        PrintWriter out = response.getWriter();
        response.setContentType("text/html");
        ArrayList<String> erros = new ArrayList<String>();
        
        String idQuartoStr = request.getParameter("idQuarto");
        String numeroStr = request.getParameter("numero");
        String tipoStr = request.getParameter("tipo");
        String descricao = request.getParameter("descricao");
        String valorStr = request.getParameter("valor");
        String statusStr = request.getParameter("status");
        
        try {
            QuartoDAO qDAO = new QuartoDAO();
            int status = 0;
            int idQuarto = 0;
            int numero = 0;
            int tipo = 0;
            double valor = 0;
            
            if (idQuartoStr != null && !idQuartoStr.isEmpty()) {
                try {
                    idQuarto = Integer.parseInt(idQuartoStr);
                } catch (NumberFormatException n) {
                    erros.add("ID de Quarto inválido");
                }
            }
            
            if (numeroStr != null && !numeroStr.isEmpty()) {
                try {
                    numero = Integer.parseInt(numeroStr);
                } catch (NumberFormatException n) {
                    erros.add("Número do quarto inválido");
                }
            }
            
            if (tipoStr != null && !tipoStr.isEmpty()) {
                try {
                    tipo = Integer.parseInt(tipoStr);
                    valor = TarifaQuarto.valorPorTipo(tipo);
                    if (descricaoPadrao(descricao)) {
                        descricao = descricaoPadraoTipo(tipo);
                    }
                } catch (NumberFormatException n) {
                    erros.add("Tipo do quarto inválido");
                } catch (IllegalArgumentException e) {
                    erros.add("Tipo do quarto inválido");
                }
            }
            
            if (statusStr != null && !statusStr.isEmpty()) {
                try {
                    status = Integer.parseInt(statusStr);
                } catch (NumberFormatException n) {
                    erros.add("Status do quarto inválido");
                }
            }
            
            if (tipo == 0 && valorStr != null && !valorStr.isEmpty()) {
                try {
                    valor = Double.parseDouble(valorStr.replace(".", "").replace(",", "."));
                } catch (NumberFormatException n) {
                    erros.add("Valor do quarto inválido");
                }
            }
            
            if (descricao == null || descricao.trim().isEmpty()) {
                erros.add("O campo descrição é obrigatório");
            }
            
            if (erros.size() > 0) {
                String campos = "";
                for (String erro : erros) {
                    campos += "\\n - " + erro;
                }
                exibirMensagem("Preencha o(s) campo(s) " + campos, false, "", response);
            } else {
                Quarto q = new Quarto();
                q.setIdQuarto(idQuarto);
                q.setNumero(numero);
                q.setTipo(tipo);
                q.setDescricao(descricao);
                q.setValor(valor);
                q.setStatus(status);
                
                boolean sucesso = qDAO.gravar(q);
                if (sucesso) {
                    exibirMensagem("Quarto gravado com sucesso", true,
                            "gerenciar_quarto.do?acao=listarTodos", response);
                } else {
                    exibirMensagem("Erro ao gravar o Quarto", false, "", response);
                }
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(GerenciarQuarto.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private static boolean descricaoPadrao(String descricao) {
        if (descricao == null || descricao.trim().isEmpty()) {
            return true;
        }
        for (int tipo = 1; tipo <= 3; tipo++) {
            if (descricaoPadraoTipo(tipo).equals(descricao.trim())) {
                return true;
            }
        }
        return false;
    }

    private static String descricaoPadraoTipo(int tipo) {
        return "Quarto " + TarifaQuarto.nomePorTipo(tipo);
    }
    
    private static void 
        exibirMensagem(String mensagem, boolean resposta,
                String link, HttpServletResponse response) throws IOException {
        boolean sucesso = resposta && mensagem != null && mensagem.contains("sucesso");
        DialogoUtil.exibir(response, mensagem, sucesso, resposta ? link : null, !resposta);
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}