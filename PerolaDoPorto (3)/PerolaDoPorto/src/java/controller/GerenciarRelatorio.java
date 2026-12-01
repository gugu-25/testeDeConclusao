package controller;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.DataBaseDAO;

public class GerenciarRelatorio extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(GerenciarRelatorio.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, javax.servlet.ServletException {
        if (GerenciarLogin.verificarPermissao(request, response)) {
            prepararTela(request);
            request.getRequestDispatcher("/relatorio.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, javax.servlet.ServletException {
        if (!GerenciarLogin.verificarPermissao(request, response)) return;
        String tipo = request.getParameter("tipo");
        String filtro = request.getParameter("filtro");
        String inicio = request.getParameter("dataInicio");
        String fim = request.getParameter("dataFim");
        if (tipo == null || tipo.trim().isEmpty()) {
            request.setAttribute("erroRelatorio", "Selecione um tipo de relatório.");
            prepararTela(request);
            request.getRequestDispatcher("/relatorio.jsp").forward(request, response);
            return;
        }
        DataBaseDAO database = null;
        try {
            database = new DataBaseDAO();
            database.conectar();
            List<String> colunas = new ArrayList<>();
            List<Map<String, Object>> registros = consultar(database, tipo, filtro, inicio, fim, colunas);
            request.setAttribute("tipoSelecionado", tipo);
            request.setAttribute("filtroSelecionado", filtro);
            request.setAttribute("dataInicioSelecionada", inicio);
            request.setAttribute("dataFimSelecionada", fim);
            request.setAttribute("colunasRelatorio", colunas);
            request.setAttribute("registrosRelatorio", registros);
            prepararTela(request);
            request.getRequestDispatcher("/relatorio.jsp").forward(request, response);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Erro ao gerar relatório do tipo " + tipo, e);
            request.setAttribute("erroRelatorio", "Não foi possível gerar o relatório.");
            prepararTela(request);
            request.getRequestDispatcher("/relatorio.jsp").forward(request, response);
        } finally {
            if (database != null) {
                database.desconectar();
            }
        }
    }

    private void prepararTela(HttpServletRequest request) {
        Map<String, String> tipos = new HashMap<>();
        tipos.put("clientes", "Clientes"); tipos.put("diarias", "Diárias");
        tipos.put("quartos", "Quartos"); tipos.put("servicos", "Serviços");
        tipos.put("pendencias", "Pendências"); tipos.put("usuarios", "Usuários");
        request.setAttribute("tiposRelatorio", tipos);
    }

    private List<Map<String, Object>> consultar(DataBaseDAO db, String tipo, String filtro, String inicio, String fim, List<String> colunas) throws Exception {
        String sql;
        if ("clientes".equals(tipo)) {
            sql = "SELECT nomeRazao AS nome, cpfCnpj AS documento, numero, status FROM cliente WHERE 1=1";
            colunas.add("nome"); colunas.add("documento"); colunas.add("numero"); colunas.add("status");
        } else if ("diarias".equals(tipo)) {
            sql = "SELECT d.idDiaria AS id, c.nomeRazao AS cliente, d.feitoEm AS data, d.valorTotal AS total, d.statusHospedagem AS hospedagem FROM diaria d INNER JOIN cliente c ON c.idCliente=d.cliente_idCliente WHERE 1=1";
            colunas.add("id"); colunas.add("cliente"); colunas.add("data"); colunas.add("total"); colunas.add("hospedagem");
        } else if ("quartos".equals(tipo)) {
            sql = "SELECT numero, tipo, valor, status FROM quarto WHERE 1=1";
            colunas.add("numero"); colunas.add("tipo"); colunas.add("valor"); colunas.add("status");
        } else if ("servicos".equals(tipo)) {
            sql = "SELECT nome, valor, status FROM servico WHERE 1=1";
            colunas.add("nome"); colunas.add("valor"); colunas.add("status");
        } else if ("pendencias".equals(tipo)) {
            sql = "SELECT descricao, valor, dataRegistro AS data, status FROM pendencias WHERE 1=1";
            colunas.add("descricao"); colunas.add("valor"); colunas.add("data"); colunas.add("status");
        } else if ("usuarios".equals(tipo)) {
            sql = "SELECT u.nome, u.login, p.nome AS perfil, u.status FROM usuario u INNER JOIN perfil p ON p.idPerfil=u.perfil_idPerfil WHERE 1=1";
            colunas.add("nome"); colunas.add("login"); colunas.add("perfil"); colunas.add("status");
        } else throw new IllegalArgumentException("Tipo inválido");

        List<Object> parametros = new ArrayList<>();
        String campo = "clientes".equals(tipo) ? "nomeRazao" : "servicos".equals(tipo) ? "nome" : "pendencias".equals(tipo) ? "descricao" : "usuarios".equals(tipo) ? "u.nome" : null;
        if (campo != null && filtro != null && !filtro.trim().isEmpty()) {
            sql += " AND " + campo + " LIKE ?";
            parametros.add("%" + filtro.trim() + "%");
        }
        String campoData = "diarias".equals(tipo) ? "d.feitoEm" : "pendencias".equals(tipo) ? "dataRegistro" : null;
        if (campoData != null && inicio != null && !inicio.isEmpty()) { sql += " AND " + campoData + " >= ?"; parametros.add(java.sql.Date.valueOf(inicio)); }
        if (campoData != null && fim != null && !fim.isEmpty()) { sql += " AND " + campoData + " <= ?"; parametros.add(java.sql.Date.valueOf(fim)); }
        sql += " ORDER BY 1";
        List<Map<String, Object>> registros = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) ps.setObject(i + 1, parametros.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> registro = new HashMap<>();
                    for (String coluna : colunas) registro.put(coluna, rs.getObject(coluna));
                    registros.add(registro);
                }
            }
        }
        return registros;
    }
}
