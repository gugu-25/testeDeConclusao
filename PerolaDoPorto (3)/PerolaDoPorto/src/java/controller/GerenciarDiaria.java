package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Cliente;
import model.ClienteDAO;
import model.Diaria;
import model.DiariaDAO;
import model.DiariaQuarto;
import model.DiariaQuartoDAO;
import model.Pendencias;
import model.PendenciasDAO;
import model.Quarto;
import model.QuartoDAO;
import model.ResumoDiaria;
import model.TarifaQuarto;
import model.Usuario;

public class GerenciarDiaria extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession sessao = request.getSession();
        Usuario ulogado = (Usuario) sessao.getAttribute("ulogado");
        String acao = request.getParameter("acao");
        
        try {
            DiariaDAO dDAO = new DiariaDAO();
            ClienteDAO cDAO = new ClienteDAO();
            
            if (acao == null) {
                acao = "listarTodos";
            }
            
            if (acao.equals("listarTodos")) {
                ArrayList<Diaria> listarTodos = dDAO.getLista();
                RequestDispatcher disp = getServletContext().getRequestDispatcher("/listar_diaria.jsp");
                request.setAttribute("listarTodos", listarTodos);
                disp.forward(request, response);
            } 
            else if (acao.equals("novaDiaria")) {
                int idCliente = Integer.parseInt(request.getParameter("idCliente"));
                Cliente c = cDAO.getCarregaPorID(idCliente);
                
                Diaria d = new Diaria();
                d.setCliente(c);
                d.setUsuario(ulogado);
                d.setFeitoEm(new Date());
                d.setCarrinhoQuarto(new ArrayList<DiariaQuarto>());
                d.setPendencias(new ArrayList<Pendencias>());
                
                sessao.setAttribute("diaria", d);
                response.sendRedirect("form_diaria.jsp");
            } 
            else if (acao.equals("retirarQuarto")) {
                Diaria d = (Diaria) sessao.getAttribute("diaria");
                int index = Integer.parseInt(request.getParameter("index"));
                
                if (d != null) {
                    ArrayList<DiariaQuarto> carrinho = d.getCarrinhoQuarto();
                    if (carrinho != null && index >= 0 && index < carrinho.size()) {
                        carrinho.remove(index);
                        d.setCarrinhoQuarto(carrinho);
                        sessao.setAttribute("diaria", d);
                    }
                }
                response.sendRedirect("form_finalizar_diaria.jsp");
            } 
            else if (acao.equals("alterar")) {
                int idDiaria = Integer.parseInt(request.getParameter("idDiaria"));
                Diaria d = dDAO.getCarregaPorID(idDiaria);
                
                if (d.getIdDiaria() > 0) {
                    sessao.setAttribute("diaria", d);
                    RequestDispatcher disp = getServletContext().getRequestDispatcher("/form_diaria.jsp");
                    request.setAttribute("diaria", d);
                    disp.forward(request, response);
                } else {
                    exibirMensagem("Diária não encontrada!", null, response);
                }
            } 
            else if (acao.equals("desativar")) {
                int idDiaria = Integer.parseInt(request.getParameter("idDiaria"));
                Diaria d = new Diaria();
                d.setIdDiaria(idDiaria);
                
                if (dDAO.desativar(d)) {
                    if (!new DiariaQuartoDAO().sincronizarStatusQuartosDaDiaria(idDiaria)) {
                        exibirMensagem("Diária desativada, mas não foi possível atualizar o status dos quartos.", null, response);
                        return;
                    }
                    exibirMensagem("Diária desativada com sucesso!",
                            "gerenciar_diaria.do?acao=listarTodos", response);
                } else {
                    exibirMensagem("Erro ao desativar a diária!", null, response);
                }
            }
            
        } catch (Exception e) {
            out.println("Erro no doGet: " + e.getMessage());
            Logger.getLogger(GerenciarDiaria.class.getName()).log(Level.SEVERE, null, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        HttpSession sessao = request.getSession();
        Usuario ulogado = (Usuario) sessao.getAttribute("ulogado");
        String acao = request.getParameter("acao");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        
        try {
            QuartoDAO qDAO = new QuartoDAO();
            ClienteDAO cDAO = new ClienteDAO();
            DiariaDAO dDAO = new DiariaDAO();
            DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
            
            if (acao != null && acao.equals("adicionarQuarto")) {
                Diaria d = (Diaria) sessao.getAttribute("diaria");
                if (d == null) {
                    d = new Diaria();
                }

                String idQuartoStr = request.getParameter("idQuarto");
                String checkInStr = request.getParameter("checkIn");
                String checkOutStr = request.getParameter("checkOut");
                if (idQuartoStr == null || idQuartoStr.trim().isEmpty()
                        || checkInStr == null || checkInStr.trim().isEmpty()
                        || checkOutStr == null || checkOutStr.trim().isEmpty()) {
                    exibirMensagem("Selecione o quarto e informe as datas da hospedagem.", null, response);
                    return;
                }

                int idQuarto = Integer.parseInt(idQuartoStr);
                Date checkIn = sdf.parse(checkInStr);
                Date checkOut = sdf.parse(checkOutStr);
                if (!checkOut.after(checkIn)) {
                    exibirMensagem("O check-out deve ser posterior ao check-in.", null, response);
                    return;
                }

                Quarto q = qDAO.getCarregaPorID(idQuarto);
                if (q.getIdQuarto() <= 0) {
                    exibirMensagem("Quarto não encontrado.", null, response);
                    return;
                }
                
                ArrayList<DiariaQuarto> carrinho = d.getCarrinhoQuarto();
                if (carrinho == null) {
                    carrinho = new ArrayList<>();
                }
                for (DiariaQuarto item : carrinho) {
                    if (item.getQuarto() != null && item.getQuarto().getIdQuarto() == idQuarto) {
                        exibirMensagem("Este quarto já foi adicionado à diária.", null, response);
                        return;
                    }
                }
                if (!validarDisponibilidade(dqDAO, idQuarto, checkIn, checkOut, d.getIdDiaria(), response)) {
                    return;
                }
                
                DiariaQuarto dq = new DiariaQuarto();
                dq.setQuarto(q);
                dq.setValorAtual(TarifaQuarto.valorPorTipo(q.getTipo()));
                dq.setCheckIn(checkIn);
                dq.setCheckOut(checkOut);
                
                carrinho.add(dq);
                d.setCarrinhoQuarto(carrinho);
                sessao.setAttribute("diaria", d);
                
                response.sendRedirect("form_diaria.jsp");
            } 
            else if (acao != null && acao.equals("gravar")) {
                Diaria d = (Diaria) sessao.getAttribute("diaria");
                if (d == null) {
                    d = new Diaria();
                }
                
                String idDiariaStr = request.getParameter("idDiaria");
                if (idDiariaStr != null && !idDiariaStr.trim().isEmpty()) {
                    d.setIdDiaria(Integer.parseInt(idDiariaStr));
                }

                String idClienteStr = request.getParameter("idCliente");
                if (idClienteStr != null && !idClienteStr.trim().isEmpty()) {
                    d.setCliente(cDAO.getCarregaPorID(Integer.parseInt(idClienteStr)));
                }
                if (d.getUsuario() == null && ulogado != null) {
                    d.setUsuario(ulogado);
                }

                ArrayList<DiariaQuarto> quartos = d.getCarrinhoQuarto();
                int statusHospedagem = Integer.parseInt(request.getParameter("statusHospedagem"));
                if (statusHospedagem == 1 && quartos != null && !quartos.isEmpty()) {
                    Set<Integer> quartosVerificados = new HashSet<>();
                    for (DiariaQuarto item : quartos) {
                        if (item == null || item.getQuarto() == null
                                || item.getCheckIn() == null || item.getCheckOut() == null
                                || !item.getCheckOut().after(item.getCheckIn())) {
                            exibirMensagem("Confira o quarto e o período de cada reserva.", null, response);
                            return;
                        }
                        int idQuarto = item.getQuarto().getIdQuarto();
                        if (!quartosVerificados.add(idQuarto)) {
                            exibirMensagem("O mesmo quarto não pode ser adicionado mais de uma vez à diária.", null, response);
                            return;
                        }
                        if (!validarDisponibilidade(dqDAO, idQuarto, item.getCheckIn(),
                                item.getCheckOut(), d.getIdDiaria(), response)) {
                            return;
                        }
                    }
                }
                if (quartos != null && !quartos.isEmpty()) {
                    d.setDescricao(ResumoDiaria.descricao(quartos));
                    d.setValorDiaria(ResumoDiaria.valorPorNoite(quartos));
                    d.setValorTotal(ResumoDiaria.valorTotal(quartos));
                } else {
                    d.setDescricao(request.getParameter("descricao"));
                    d.setValorDiaria(Double.parseDouble(request.getParameter("valorDiaria").replace(",", ".")));
                    d.setValorTotal(Double.parseDouble(request.getParameter("valorTotal").replace(",", ".")));
                }
                d.setStatusHospedagem(statusHospedagem);
                d.setStatusPagamento(Integer.parseInt(request.getParameter("statusPagamento")));

                String feitoEmStr = request.getParameter("feitoEm");
                if (feitoEmStr != null && !feitoEmStr.trim().isEmpty()) {
                    d.setFeitoEm(sdf.parse(feitoEmStr));
                }
                
                String pagoEmStr = request.getParameter("pagoEm");
                if (pagoEmStr != null && !pagoEmStr.trim().isEmpty()) {
                    d.setPagoEm(sdf.parse(pagoEmStr));
                }

                String idPendenciasStr = request.getParameter("idPendencias");
                if (idPendenciasStr != null && !idPendenciasStr.trim().isEmpty() && !idPendenciasStr.equals("0")) {
                    PendenciasDAO pDAO = new PendenciasDAO();
                    Pendencias p = pDAO.getCarregaPorID(Integer.parseInt(idPendenciasStr));
                    
                    ArrayList<Pendencias> listaPendencias = d.getPendencias();
                    if (listaPendencias == null) {
                        listaPendencias = new ArrayList<>();
                    }
                    listaPendencias.add(p);
                    d.setPendencias(listaPendencias);
                }

                if (dDAO.gravar(d)) {
                    sessao.removeAttribute("diaria");
                    if (!dqDAO.sincronizarStatusQuartos()) {
                        exibirMensagem("Diária gravada, mas não foi possível atualizar o status dos quartos.", null, response);
                        return;
                    }
                    exibirMensagem("Diária gravada com sucesso!", "gerenciar_diaria.do?acao=listarTodos", response);
                } else {
                    exibirMensagem("Erro ao gravar a diária!", null, response);
                }

            }
            
        } catch (Exception e) {
            Logger.getLogger(GerenciarDiaria.class.getName()).log(Level.SEVERE, null, e);
            exibirMensagem("Não foi possível processar a diária. Confira os dados e tente novamente.", null, response);
        }
    }

    private boolean validarDisponibilidade(DiariaQuartoDAO dqDAO, int idQuarto,
            Date checkIn, Date checkOut, int idDiariaExcluida,
            HttpServletResponse response) throws IOException {
        DiariaQuartoDAO.ResultadoDisponibilidade resultado =
                dqDAO.verificarDisponibilidade(idQuarto, checkIn, checkOut, idDiariaExcluida);
        if (resultado == DiariaQuartoDAO.ResultadoDisponibilidade.DISPONIVEL) {
            return true;
        }
        if (resultado == DiariaQuartoDAO.ResultadoDisponibilidade.ERRO) {
            exibirMensagem("Não foi possível verificar a disponibilidade dos quartos. Tente novamente.", null, response);
            return false;
        }

        DiariaQuartoDAO.ResultadoDisponibilidade resultadoGeral =
                dqDAO.verificarSeExisteQuartoDisponivel(checkIn, checkOut, idDiariaExcluida);
        if (resultadoGeral == DiariaQuartoDAO.ResultadoDisponibilidade.ERRO) {
            exibirMensagem("Não foi possível verificar a disponibilidade dos quartos. Tente novamente.", null, response);
        } else if (resultadoGeral == DiariaQuartoDAO.ResultadoDisponibilidade.INDISPONIVEL) {
            exibirMensagem("Todos os quartos estão ocupados ou indisponíveis para o período selecionado.", null, response);
        } else {
            exibirMensagem("O quarto selecionado não está disponível nesse período. Escolha outro quarto ou outras datas.", null, response);
        }
        return false;
    }

    private static void exibirMensagem(String mensagem, String linkRedirecionamento,
            HttpServletResponse response) throws IOException {
        boolean sucesso = mensagem != null && mensagem.contains("sucesso");
        String destino = linkRedirecionamento == null || linkRedirecionamento.trim().isEmpty()
                ? null : linkRedirecionamento;
        DialogoUtil.exibir(response, mensagem, sucesso, destino, destino == null);
    }

    @Override
    public String getServletInfo() {
        return "Gerenciador de Diárias";
    }
}