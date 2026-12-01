package model;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PendenciasDAO extends DataBaseDAO {

    private String ultimoErro;

    public PendenciasDAO() throws ClassNotFoundException {
    }

    public ArrayList<Pendencias> getLista() {
        ArrayList<Pendencias> lista = new ArrayList<>();
        String sql = "SELECT * FROM pendencias";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql);
                 ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    Pendencias p = new Pendencias();
                    p.setIdPendencias(rs.getInt("idPendencias"));
                    p.setDescricao(normalizarDescricao(rs.getString("descricao")));
                    p.setValor(rs.getDouble("valor"));
                    p.setDataRegistro(rs.getDate("dataRegistro"));
                    p.setStatus(rs.getInt("status"));
                    p.setIdDiaria(rs.getInt("diaria_idDiaria"));
                    lista.add(p);
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(PendenciasDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return lista;
    }

    public ArrayList<Pendencias> getListaPorDiaria(int idDiaria) {
        ArrayList<Pendencias> lista = new ArrayList<>();
        String sql = "SELECT * FROM pendencias WHERE diaria_idDiaria=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        Pendencias p = new Pendencias();
                        p.setIdPendencias(rs.getInt("idPendencias"));
                        p.setDescricao(normalizarDescricao(rs.getString("descricao")));
                        p.setValor(rs.getDouble("valor"));
                        p.setDataRegistro(rs.getDate("dataRegistro"));
                        p.setStatus(rs.getInt("status"));
                        p.setIdDiaria(rs.getInt("diaria_idDiaria"));
                        lista.add(p);
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(PendenciasDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return lista;
    }

    public Pendencias getCarregaPorID(int idPendencias) {
        Pendencias p = new Pendencias();
        String sql = "SELECT * FROM pendencias WHERE idPendencias=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idPendencias);
                try (ResultSet rs = pstm.executeQuery()) {
                    if (rs.next()) {
                        p.setIdPendencias(rs.getInt("idPendencias"));
                        p.setDescricao(normalizarDescricao(rs.getString("descricao")));
                        p.setValor(rs.getDouble("valor"));
                        p.setDataRegistro(rs.getDate("dataRegistro"));
                        p.setStatus(rs.getInt("status"));
                        p.setIdDiaria(rs.getInt("diaria_idDiaria"));
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(PendenciasDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return p;
    }

    public boolean gravar(Pendencias p, int idDiaria) {
        boolean sucesso = false;
        ultimoErro = null;
        String sql;
        if (p.getIdPendencias() == 0) {
            sql = "INSERT INTO pendencias (descricao, valor, dataRegistro, status, diaria_idDiaria) VALUES (?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE pendencias SET descricao=?, valor=?, dataRegistro=?, status=?, diaria_idDiaria=? WHERE idPendencias=?";
        }
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, normalizarDescricao(p.getDescricao()));
                pstm.setDouble(2, p.getValor());
                pstm.setDate(3, new Date(p.getDataRegistro().getTime()));
                pstm.setInt(4, p.getStatus());
                pstm.setInt(5, idDiaria);

                if (p.getIdPendencias() > 0) {
                    pstm.setInt(6, p.getIdPendencias());
                }

                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected > 0) {
                    sucesso = true;
                }
            }
        } catch (SQLException e) {
            ultimoErro = e.getMessage();
            Logger.getLogger(PendenciasDAO.class.getName()).log(Level.SEVERE, "Erro ao gravar pendencia. SQL=" + sql + ", idDiaria=" + idDiaria, e);
        } finally {
            this.desconectar();
        }
        return sucesso;
    }

    private String normalizarDescricao(String descricao) {
        if (descricao == null || !(descricao.contains("Ã")
                || descricao.contains("Â") || descricao.contains("â€"))) {
            return descricao;
        }

        String corrigida = new String(descricao.getBytes(Charset.forName("windows-1252")),
                StandardCharsets.UTF_8);
        if (corrigida.indexOf('\uFFFD') >= 0
                || contarMarcadores(corrigida) >= contarMarcadores(descricao)) {
            return descricao;
        }
        return corrigida;
    }

    private int contarMarcadores(String texto) {
        int quantidade = 0;
        for (String marcador : new String[]{"Ã", "Â", "â€"}) {
            int inicio = 0;
            while ((inicio = texto.indexOf(marcador, inicio)) >= 0) {
                quantidade++;
                inicio += marcador.length();
            }
        }
        return quantidade;
    }

    public String getUltimoErro() {
        return ultimoErro;
    }

    public boolean desativar(Pendencias p) {
        boolean sucesso = false;
        String sql = "UPDATE pendencias SET status=2 WHERE idPendencias=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, p.getIdPendencias());
                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected > 0) {
                    sucesso = true;
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(PendenciasDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return sucesso;
    }
}
