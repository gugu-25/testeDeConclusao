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
import model.DiariaQuarto;
import model.DiariaQuartoDAO;
import model.DiariaDAO;
import model.Diaria;
import model.Quarto;
import model.QuartoDAO;
import model.TarifaQuarto;

/**
 *
 * @author adm_pfelacio
 */
public class GerenciarDiaria_quarto extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        String idDiariaStr = request.getParameter("idDiaria");
        String acao = request.getParameter("acao");
        
        try {
            DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
            int idDiaria = 0;
            
            if ("gerenciar".equals(acao)) {
                if (GerenciarLogin.verificarPermissao(request, response)) { 
                    try {
                        idDiaria = Integer.parseInt(idDiariaStr);
                        if (idDiaria <= 0) {
                            exibirMensagem("idDiaria inválido", false, "", response);
                            return;
                        }
                        if (!dqDAO.sincronizarStatusQuartos()) {
                            exibirMensagem("Não foi possível atualizar os status dos quartos. Tente novamente.", false, "", response);
                            return;
                        }
                        DiariaQuarto dq = dqDAO.getCarregaQuartosPorDiaria(idDiaria);
                        
                        for (Quarto quarto : dq.getQuartosNaoVinculados()) {
                            quarto.setValor(TarifaQuarto.valorPorTipo(quarto.getTipo()));
                        }
                        RequestDispatcher disp = 
                                getServletContext().getRequestDispatcher("/form_diaria_quarto.jsp");
                        request.setAttribute("diaria_quarto", dq);
                        request.setAttribute("idDiaria", idDiaria); 
                        disp.forward(request, response);
                    } catch (NumberFormatException ex) {
                        exibirMensagem("idDiaria inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }    
            }
            
            if ("desvincular".equals(acao)) {
                if (GerenciarLogin.verificarPermissao(request, response)) {
                    String idQuartoStr = request.getParameter("idQuarto");
                    int idQuarto = 0;
                    try {
                        idDiaria = Integer.parseInt(idDiariaStr);
                        if (idQuartoStr == null || idQuartoStr.trim().isEmpty()) {
                            exibirMensagem("O quarto deve ser selecionado", false, "", response);
                            return;
                        } else {
                            idQuarto = Integer.parseInt(idQuartoStr);
                        }
                        if (idDiaria <= 0 || idQuarto <= 0) {
                            exibirMensagem("Diária ou quarto inválido", false, "", response);
                            return;
                        }
                        
                        if (dqDAO.desvincular(idDiaria, idQuarto)) {
                            if (new DiariaDAO().atualizarResumo(idDiaria)) {
                                exibirMensagem("Desvinculado com sucesso", true, "gerenciar_diaria_quarto.do?acao=gerenciar&idDiaria=" + idDiariaStr, response);
                            } else {
                                exibirMensagem("O quarto foi desvinculado, mas não foi possível atualizar o resumo da diária.", false, "", response);
                            }
                        } else {
                            exibirMensagem("Erro ao desvincular", false, "", response);
                        }

                    } catch (NumberFormatException e) {
                        exibirMensagem("idDiaria ou idQuarto inválido", false, "", response);
                    }
                } else {
                    exibirMensagem("Acesso negado", false, "", response);
                }
            }
        
        } catch (Exception e) {
            out.print(e);
            exibirMensagem("Erro ao acessar o banco", false, "", response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        String idQuartoStr = request.getParameter("idQuarto");
        String idDiariaStr = request.getParameter("idDiaria");
        String checkInStr = request.getParameter("checkIn");
        String checkOutStr = request.getParameter("checkOut");
        
        try {
            DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
            
            if (idQuartoStr == null || idQuartoStr.trim().isEmpty() || 
                idDiariaStr == null || idDiariaStr.trim().isEmpty()
                || checkInStr == null || checkInStr.trim().isEmpty()
                || checkOutStr == null || checkOutStr.trim().isEmpty()) {
                exibirMensagem("Campos obrigatórios devem ser preenchidos", false, "", response);
                return;
            } else {
                int idQuarto = Integer.parseInt(idQuartoStr);
                int idDiaria = Integer.parseInt(idDiariaStr);
                if (idQuarto <= 0 || idDiaria <= 0) {
                    exibirMensagem("Diária ou quarto inválido", false, "", response);
                    return;
                }

                Quarto quarto = new QuartoDAO().getCarregaPorID(idQuarto);
                if (quarto.getIdQuarto() <= 0) {
                    exibirMensagem("Quarto não encontrado", false, "", response);
                    return;
                }
                double valorAtual = TarifaQuarto.valorPorTipo(quarto.getTipo());
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                sdf.setLenient(false);
                Date checkIn = sdf.parse(checkInStr);
                Date checkOut = sdf.parse(checkOutStr);
                if (!checkOut.after(checkIn)) {
                    exibirMensagem("O check-out deve ser posterior ao check-in.", false, "", response);
                    return;
                }

                DiariaDAO diariaDAO = new DiariaDAO();
                Diaria diaria = diariaDAO.getCarregaPorID(idDiaria);
                if (diaria.getIdDiaria() <= 0) {
                    exibirMensagem("Diária não encontrada.", false, "", response);
                    return;
                }
                ArrayList<DiariaQuarto> quartosVinculados = dqDAO.quartosVinculadosPorDiaria(idDiaria);
                for (DiariaQuarto item : quartosVinculados) {
                    if (item.getQuarto().getIdQuarto() == idQuarto) {
                        exibirMensagem("Este quarto já está vinculado à diária.", false, "", response);
                        return;
                    }
                }

                DiariaQuartoDAO.ResultadoDisponibilidade disponibilidade =
                        dqDAO.verificarDisponibilidade(idQuarto, checkIn, checkOut, idDiaria);
                if (disponibilidade == DiariaQuartoDAO.ResultadoDisponibilidade.ERRO) {
                    exibirMensagem("Não foi possível verificar a disponibilidade dos quartos. Tente novamente.", false, "", response);
                    return;
                }
                if (disponibilidade == DiariaQuartoDAO.ResultadoDisponibilidade.INDISPONIVEL) {
                    DiariaQuartoDAO.ResultadoDisponibilidade disponibilidadeGeral =
                            dqDAO.verificarSeExisteQuartoDisponivel(checkIn, checkOut, idDiaria);
                    if (disponibilidadeGeral == DiariaQuartoDAO.ResultadoDisponibilidade.ERRO) {
                        exibirMensagem("Não foi possível verificar a disponibilidade dos quartos. Tente novamente.", false, "", response);
                    } else if (disponibilidadeGeral == DiariaQuartoDAO.ResultadoDisponibilidade.INDISPONIVEL) {
                        exibirMensagem("Todos os quartos estão ocupados ou indisponíveis para o período selecionado.", false, "", response);
                    } else {
                        exibirMensagem("O quarto selecionado não está disponível nesse período. Escolha outro quarto ou outras datas.", false, "", response);
                    }
                    return;
                }

                if (dqDAO.vincular(idDiaria, idQuarto, valorAtual, checkIn, checkOut)) {
                    if (!dqDAO.sincronizarStatusQuarto(idQuarto)) {
                        exibirMensagem("Quarto vinculado, mas não foi possível atualizar o status dele.", false, "", response);
                    } else if (diariaDAO.atualizarResumo(idDiaria)) {
                        exibirMensagem("Vinculado com sucesso", true, "gerenciar_diaria_quarto.do?acao=gerenciar&idDiaria=" + idDiariaStr, response);
                    } else {
                        exibirMensagem("O quarto foi vinculado, mas não foi possível atualizar o resumo da diária.", false, "", response);
                    }
                } else {
                    exibirMensagem("Erro ao vincular", false, "", response);
                }
            }
        
        } catch (Exception e) {
            Logger.getLogger(GerenciarDiaria_quarto.class.getName()).log(Level.SEVERE, null, e);
            exibirMensagem("Não foi possível vincular o quarto. Confira os dados e tente novamente.", false, "", response);
        }
    }
    
    private static void 
        exibirMensagem(String mensagem, boolean resposta, String link, HttpServletResponse response)
                throws IOException {
        boolean sucesso = resposta && mensagem != null && mensagem.contains("sucesso");
        DialogoUtil.exibir(response, mensagem, sucesso, resposta ? link : null, !resposta);
    }

    @Override
    public String getServletInfo() {
        return "Controle de vínculo entre Diária e Quarto";
    }

}