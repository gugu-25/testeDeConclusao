/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.RequestDispatcher;
import model.Menu;
import model.Usuario;
import model.UsuarioDAO;

/**
 *
 * @author adm_pfelacio
 */
public class GerenciarLogin extends HttpServlet {

    private static HttpServletResponse response;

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
        
        GerenciarLogin.response=response;
        request.getSession().removeAttribute("ulogado");
        response.sendRedirect("form_login.jsp");
        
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
        
        GerenciarLogin.response = response;
        String login = request.getParameter("login");
        String senha = request.getParameter("senha");
        
        ArrayList<String> erros = new ArrayList<>();
        if(login==null || login.trim().isEmpty())
            erros.add("Preencha o login");
        if(senha==null || senha.trim().isEmpty())
            erros.add("Preencha a senha");
        
        if(erros.size()>0){
            String campos="";
            for(String erro: erros){
                campos+="\\n - "+erro;
            }
            exibirMensagem("Preecnha o(s) campo(s)"+campos);
        }else{
            Usuario u =new Usuario();
            try{
                UsuarioDAO uDAO = new UsuarioDAO();
                u = uDAO.getRecuperarUsuario(login);
                if((u.getIdUsuario()>0)&&(u.getSenha().equals(senha))){
                    HttpSession sessao = request.getSession();
                    sessao.setAttribute("ulogado", u);
                    response.sendRedirect("index.jsp");
                }else{
                    exibirMensagem("Login ou senha inválidos");
                }
            
            }catch(Exception e){
                exibirMensagem("Erro ao acessar o banco");
            }
        }
    }
    
    private static void exibirMensagem(String mensagem){
            try{
                PrintWriter out = response.getWriter();
                out.println("<script type='text/javascript'>");
                out.println("alert('"+mensagem+"')");
                out.println("history.back();");
                out.println("</script>");
                out.close();
            }catch(Exception e){
                e.printStackTrace();
            }
    }
    
    public static Usuario verificarAcesso(HttpServletRequest request,
            HttpServletResponse response){
    
        Usuario u = null;
        GerenciarLogin.response= response;
        try{
            HttpSession sessao = request.getSession();
            if(sessao.getAttribute("ulogado")==null){
                response.sendRedirect("form_login.jsp");
            }else{
                String uri = resolverUriPermissao(request);
                u = (Usuario) request.getSession().getAttribute("ulogado");
                if(u==null){
                    sessao.setAttribute("mensagem", "Você não está autenticado");
                    response.sendRedirect("form_login.jsp");
                }else{
                    if (isAdministrador(u)) {
                        return u;
                    }
                    boolean possuiAcesso = false;
                    for(Menu m: u.getPerfil().getMenus().getMenusVinculados()){
                        if(uri.contains(m.getLink())){
                            possuiAcesso = true;
                            break;
                        }
                    }
                    if(!possuiAcesso){
                        exibirMensagem("Acesso Negado!");
                    }
                }
            }
        }catch(Exception e){
            exibirMensagem("Exceção: "+e);
        }
        return u;
    
    }
    
     public static boolean verificarPermissao(HttpServletRequest request,
            HttpServletResponse response){
    
        Usuario u = null;
        GerenciarLogin.response= response;
        boolean possuiAcesso = false;
        try{
            HttpSession sessao = request.getSession();
            if(sessao.getAttribute("ulogado")==null){
                response.sendRedirect("form_login.jsp");
            }else{
                String uri = resolverUriPermissao(request);
                u = (Usuario) request.getSession().getAttribute("ulogado");
                if(u==null){
                    sessao.setAttribute("mensagem", "Você não está autenticado");
                    response.sendRedirect("form_login.jsp");
                }else{
                    if (isAdministrador(u)) {
                        return true;
                    }
                    for(Menu m: u.getPerfil().getMenus().getMenusVinculados()){
                        if(uri.contains(m.getLink())){
                            possuiAcesso = true;
                            break;
                        }
                    }
                    if(!possuiAcesso){
                        exibirMensagem("Acesso Negado!");
                    }
                }
            }
        }catch(Exception e){
            exibirMensagem("Exceção: "+e);
        }
        return possuiAcesso;
    
    }

    private static boolean isAdministrador(Usuario usuario) {
        return usuario != null
                && usuario.getPerfil() != null
                && "Administrador".equalsIgnoreCase(usuario.getPerfil().getNome());
    }

    private static String resolverUriPermissao(HttpServletRequest request) {
        String uri = request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) != null
                ? (String) request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI)
                : request.getRequestURI();
        String queryString = request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING) != null
                ? (String) request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING)
                : request.getQueryString();
        if (queryString != null && !queryString.trim().isEmpty()) {
            return uri + "?" + queryString;
        }

        Object caminhoForward = request.getAttribute(RequestDispatcher.FORWARD_SERVLET_PATH);
        String caminho = caminhoForward == null
                ? request.getServletPath() : (String) caminhoForward;
        if (caminho.endsWith(".jsp")) {
            String permissao = permissaoDaPagina(caminho);
            return permissao == null ? uri : permissao;
        }
        if (!caminho.endsWith(".do")) {
            return uri;
        }

        String acao = request.getParameter("acao");
        if (acao == null || acao.trim().isEmpty()) {
            if ("POST".equals(request.getMethod())) {
                acao = acaoDoFormulario(caminho, request);
            } else {
                acao = "/gerenciar_relatorio.do".equals(caminho) ? "geral" : "listarTodos";
            }
        }
        return caminho.substring(1) + "?acao=" + acao;
    }

    private static String permissaoDaPagina(String caminho) {
        switch (caminho) {
            case "/listar_cliente.jsp":
                return "gerenciar_cliente.do?acao=listarTodos";
            case "/form_cliente.jsp":
                return "gerenciar_cliente.do?acao=cadastrar";
            case "/listar_quarto.jsp":
                return "gerenciar_quarto.do?acao=listarTodos";
            case "/form_quarto.jsp":
                return "gerenciar_quarto.do?acao=novo";
            case "/listar_servico.jsp":
                return "gerenciar_servico.do?acao=listarTodos";
            case "/form_servico.jsp":
                return "gerenciar_servico.do?acao=cadastrar";
            case "/listar_usuario.jsp":
                return "gerenciar_usuario.do?acao=listarTodos";
            case "/form_usuario.jsp":
                return "gerenciar_usuario.do?acao=cadastrar";
            case "/listar_perfil.jsp":
                return "gerenciar_perfil.do?acao=listarTodos";
            case "/form_perfil.jsp":
                return "gerenciar_perfil.do?acao=cadastrar";
            case "/listar_menu.jsp":
                return "gerenciar_menu.do?acao=listarTodos";
            case "/form_menu.jsp":
                return "gerenciar_menu.do?acao=cadastrar";
            case "/form_menu_perfil.jsp":
                return "gerenciar_menu_perfil.do?acao=gerenciar";
            case "/form_diaria.jsp":
                return "gerenciar_diaria.do?acao=novaDiaria";
            case "/form_finalizar_diaria.jsp":
                return "gerenciar_diaria.do?acao=gravar";
            case "/listar_diaria.jsp":
                return "gerenciar_diaria.do?acao=listarTodos";
            case "/form_diaria_quarto.jsp":
                return "gerenciar_diaria_quarto.do?acao=gerenciar";
            case "/form_diaria_quarto_servico.jsp":
                return "gerenciar_diaria_quarto_servico.do?acao=gerenciar";
            case "/listar_pendencias.jsp":
                return "gerenciar_pendencias.do?acao=listarTodos";
            case "/form_pendencias.jsp":
                return "gerenciar_pendencias.do?acao=cadastrar";
            case "/relatorio.jsp":
                return "gerenciar_relatorio.do?acao=geral";
            default:
                return null;
        }
    }

    private static String acaoDoFormulario(String caminho, HttpServletRequest request) {
        if ("/gerenciar_diaria.do".equals(caminho)) {
            return "gravar";
        }
        if ("/gerenciar_diaria_quarto.do".equals(caminho)
                || "/gerenciar_diaria_quarto_servico.do".equals(caminho)
                || "/gerenciar_menu_perfil.do".equals(caminho)) {
            return "vincular";
        }

        String id = null;
        if ("/gerenciar_cliente.do".equals(caminho)) {
            id = request.getParameter("idCliente");
        } else if ("/gerenciar_quarto.do".equals(caminho)) {
            id = request.getParameter("idQuarto");
        } else if ("/gerenciar_servico.do".equals(caminho)) {
            id = request.getParameter("idServico");
        } else if ("/gerenciar_usuario.do".equals(caminho)) {
            id = request.getParameter("idUsuario");
        } else if ("/gerenciar_pendencias.do".equals(caminho)) {
            id = request.getParameter("idPendencias");
        } else if ("/gerenciar_perfil.do".equals(caminho)) {
            id = request.getParameter("idPerfil");
        } else if ("/gerenciar_menu.do".equals(caminho)) {
            id = request.getParameter("idMenu");
        }
        return id == null || id.trim().isEmpty() || "0".equals(id)
                ? "cadastrar" : "alterar";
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
