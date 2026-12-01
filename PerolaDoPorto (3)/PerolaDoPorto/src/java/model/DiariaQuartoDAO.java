package model;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DiariaQuartoDAO extends DataBaseDAO {

    public enum ResultadoDisponibilidade {
        DISPONIVEL,
        INDISPONIVEL,
        ERRO
    }

    public DiariaQuartoDAO() throws ClassNotFoundException {
    }

    public boolean sincronizarStatusQuartos() {
        String sql = "UPDATE quarto q SET status = CASE "
                + "WHEN EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "INNER JOIN diaria d ON d.idDiaria=dq.diaria_idDiaria "
                + "WHERE dq.quarto_idQuarto=q.idQuarto AND d.statusHospedagem=1 "
                + "AND (dq.checkIn IS NULL OR dq.checkIn<=CURDATE()) "
                + "AND (dq.checkOut IS NULL OR dq.checkOut>CURDATE())) THEN 2 "
                + "WHEN q.status=2 AND EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "WHERE dq.quarto_idQuarto=q.idQuarto) THEN 1 "
                + "ELSE q.status END WHERE q.status<>3";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            return false;
        } finally {
            this.desconectar();
        }
    }

    public boolean sincronizarStatusQuarto(int idQuarto) {
        String sql = "UPDATE quarto q SET status = CASE "
                + "WHEN EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "INNER JOIN diaria d ON d.idDiaria=dq.diaria_idDiaria "
                + "WHERE dq.quarto_idQuarto=q.idQuarto AND d.statusHospedagem=1 "
                + "AND (dq.checkIn IS NULL OR dq.checkIn<=CURDATE()) "
                + "AND (dq.checkOut IS NULL OR dq.checkOut>CURDATE())) THEN 2 "
                + "WHEN q.status=2 AND EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "WHERE dq.quarto_idQuarto=q.idQuarto) THEN 1 "
                + "ELSE q.status END WHERE q.idQuarto=? AND q.status<>3";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idQuarto);
                pstm.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            return false;
        } finally {
            this.desconectar();
        }
    }

    public boolean sincronizarStatusQuartosDaDiaria(int idDiaria) {
        String sql = "UPDATE quarto q SET status = CASE "
                + "WHEN EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "INNER JOIN diaria d ON d.idDiaria=dq.diaria_idDiaria "
                + "WHERE dq.quarto_idQuarto=q.idQuarto AND d.statusHospedagem=1 "
                + "AND (dq.checkIn IS NULL OR dq.checkIn<=CURDATE()) "
                + "AND (dq.checkOut IS NULL OR dq.checkOut>CURDATE())) THEN 2 "
                + "WHEN q.status=2 AND EXISTS (SELECT 1 FROM diaria_quarto dq "
                + "WHERE dq.quarto_idQuarto=q.idQuarto) THEN 1 "
                + "ELSE q.status END WHERE q.status<>3 AND q.idQuarto IN "
                + "(SELECT quarto_idQuarto FROM diaria_quarto WHERE diaria_idDiaria=?)";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                pstm.executeUpdate();
                return true;
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            return false;
        } finally {
            this.desconectar();
        }
    }

    public ResultadoDisponibilidade verificarDisponibilidade(int idQuarto,
            java.util.Date checkIn, java.util.Date checkOut, int idDiariaExcluida) {
        if (idQuarto <= 0 || checkIn == null || checkOut == null || !checkIn.before(checkOut)) {
            return ResultadoDisponibilidade.INDISPONIVEL;
        }
        if (!sincronizarStatusQuarto(idQuarto)) {
            return ResultadoDisponibilidade.ERRO;
        }

        String sql = "SELECT q.status, "
                + "EXISTS (SELECT 1 FROM diaria_quarto atual "
                + "INNER JOIN diaria dAtual ON dAtual.idDiaria=atual.diaria_idDiaria "
                + "WHERE atual.quarto_idQuarto=q.idQuarto AND dAtual.statusHospedagem=1) AS temDiariaAtiva, "
                + "EXISTS (SELECT 1 FROM diaria_quarto conflito "
                + "INNER JOIN diaria dConflito ON dConflito.idDiaria=conflito.diaria_idDiaria "
                + "WHERE conflito.quarto_idQuarto=q.idQuarto AND dConflito.statusHospedagem=1 "
                + "AND (?=0 OR dConflito.idDiaria<>?) "
                + "AND (conflito.checkIn IS NULL OR conflito.checkOut IS NULL "
                + "OR (conflito.checkIn<? AND conflito.checkOut>?))) AS reservado "
                + "FROM quarto q WHERE q.idQuarto=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                definirParametrosPeriodo(pstm, checkIn, checkOut, idDiariaExcluida);
                pstm.setInt(5, idQuarto);
                try (ResultSet rs = pstm.executeQuery()) {
                    if (!rs.next()) {
                        return ResultadoDisponibilidade.INDISPONIVEL;
                    }
                    int status = rs.getInt("status");
                    boolean temDiariaAtiva = rs.getBoolean("temDiariaAtiva");
                    boolean reservado = rs.getBoolean("reservado");
                    if ((status != 1 && status != 2)
                            || (status == 2 && !temDiariaAtiva) || reservado) {
                        return ResultadoDisponibilidade.INDISPONIVEL;
                    }
                    return ResultadoDisponibilidade.DISPONIVEL;
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            return ResultadoDisponibilidade.ERRO;
        } finally {
            this.desconectar();
        }
    }

    public ResultadoDisponibilidade verificarSeExisteQuartoDisponivel(
            java.util.Date checkIn, java.util.Date checkOut, int idDiariaExcluida) {
        if (checkIn == null || checkOut == null || !checkIn.before(checkOut)) {
            return ResultadoDisponibilidade.INDISPONIVEL;
        }
        if (!sincronizarStatusQuartos()) {
            return ResultadoDisponibilidade.ERRO;
        }

        String sql = "SELECT 1 FROM quarto q WHERE (q.status=1 "
                + "OR (q.status=2 AND EXISTS (SELECT 1 FROM diaria_quarto atual "
                + "INNER JOIN diaria dAtual ON dAtual.idDiaria=atual.diaria_idDiaria "
                + "WHERE atual.quarto_idQuarto=q.idQuarto AND dAtual.statusHospedagem=1))) "
                + "AND NOT EXISTS (SELECT 1 FROM diaria_quarto conflito "
                + "INNER JOIN diaria dConflito ON dConflito.idDiaria=conflito.diaria_idDiaria "
                + "WHERE conflito.quarto_idQuarto=q.idQuarto AND dConflito.statusHospedagem=1 "
                + "AND (?=0 OR dConflito.idDiaria<>?) "
                + "AND (conflito.checkIn IS NULL OR conflito.checkOut IS NULL "
                + "OR (conflito.checkIn<? AND conflito.checkOut>?))) LIMIT 1";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                definirParametrosPeriodo(pstm, checkIn, checkOut, idDiariaExcluida);
                try (ResultSet rs = pstm.executeQuery()) {
                    return rs.next()
                            ? ResultadoDisponibilidade.DISPONIVEL
                            : ResultadoDisponibilidade.INDISPONIVEL;
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            return ResultadoDisponibilidade.ERRO;
        } finally {
            this.desconectar();
        }
    }

    private void definirParametrosPeriodo(PreparedStatement pstm,
            java.util.Date checkIn, java.util.Date checkOut, int idDiariaExcluida)
            throws SQLException {
        pstm.setInt(1, idDiariaExcluida);
        pstm.setInt(2, idDiariaExcluida);
        pstm.setDate(3, new Date(checkOut.getTime()));
        pstm.setDate(4, new Date(checkIn.getTime()));
    }

    public boolean vincular(int idDiaria, int idQuarto, double valorAtual, java.util.Date checkIn, java.util.Date checkOut) {
        boolean sucesso = false;
        String sql = "INSERT INTO diaria_quarto (diaria_idDiaria, quarto_idQuarto, valorAtual, checkIn, checkOut) VALUES(?,?,?,?,?)";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                pstm.setInt(2, idQuarto);
                pstm.setDouble(3, valorAtual);

                if (checkIn != null) {
                    pstm.setDate(4, new Date(checkIn.getTime()));
                } else {
                    pstm.setNull(4, Types.DATE);
                }

                if (checkOut != null) {
                    pstm.setDate(5, new Date(checkOut.getTime()));
                } else {
                    pstm.setNull(5, Types.DATE);
                }

                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected > 0) {
                    sucesso = true;
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return sucesso;
    }

    public boolean desvincular(int idDiaria, int idQuarto) {
        String sql = "DELETE FROM diaria_quarto WHERE diaria_idDiaria=? AND quarto_idQuarto=?";
        try {
            this.conectar();
            conn.setAutoCommit(false);
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                pstm.setInt(2, idQuarto);
                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected <= 0) {
                    conn.rollback();
                    return false;
                }
            }
            String atualizarStatus = "UPDATE quarto q SET status = CASE "
                    + "WHEN EXISTS (SELECT 1 FROM diaria_quarto dq "
                    + "INNER JOIN diaria d ON d.idDiaria=dq.diaria_idDiaria "
                    + "WHERE dq.quarto_idQuarto=q.idQuarto AND d.statusHospedagem=1 "
                    + "AND (dq.checkIn IS NULL OR dq.checkIn<=CURDATE()) "
                    + "AND (dq.checkOut IS NULL OR dq.checkOut>CURDATE())) THEN 2 "
                    + "ELSE 1 END WHERE q.idQuarto=? AND q.status<>3";
            try (PreparedStatement pstm = conn.prepareStatement(atualizarStatus)) {
                pstm.setInt(1, idQuarto);
                pstm.executeUpdate();
            }
            conn.commit();
            return true;
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.rollback();
                }
            } catch (SQLException rollbackError) {
                Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, rollbackError);
            }
            return false;
        } finally {
            this.desconectar();
        }
    }

    public ArrayList<DiariaQuarto> quartosVinculadosPorDiaria(int idDiaria) {
        ArrayList<DiariaQuarto> lista = new ArrayList<>();
        String sql = "SELECT dq.*, q.* FROM diaria_quarto as dq, quarto as q "
                   + " WHERE dq.quarto_idQuarto = q.idQuarto "
                   + " AND dq.diaria_idDiaria=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        DiariaQuarto dq = new DiariaQuarto();
                        dq.setValorAtual(rs.getDouble("valorAtual"));
                        dq.setCheckIn(rs.getDate("checkIn"));
                        dq.setCheckOut(rs.getDate("checkOut"));
                        
                        Quarto q = new Quarto();
                        q.setIdQuarto(rs.getInt("idQuarto"));
                        q.setNumero(rs.getInt("numero"));
                        q.setTipo(rs.getInt("tipo"));
                        q.setDescricao(rs.getString("descricao"));
                        q.setValor(rs.getDouble("valor"));
                        q.setStatus(rs.getInt("status"));
                        
                        dq.setQuarto(q);
                        
                        lista.add(dq);
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return lista;
    }

    public ArrayList<Quarto> quartosNaoVinculadosPorDiaria(int idDiaria) {
        ArrayList<Quarto> lista = new ArrayList<>();
        String sql = "SELECT q.* FROM quarto as q "
                   + " WHERE q.idQuarto "
                   + " NOT IN (SELECT quarto_idQuarto FROM diaria_quarto "
                   + "         WHERE diaria_idDiaria=? ) AND q.status IN (1, 2)";
        
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);
                try (ResultSet rs = pstm.executeQuery()) {
                    while (rs.next()) {
                        Quarto q = new Quarto();
                        q.setIdQuarto(rs.getInt("idQuarto"));
                        q.setNumero(rs.getInt("numero"));
                        q.setTipo(rs.getInt("tipo"));
                        q.setDescricao(rs.getString("descricao"));
                        q.setValor(rs.getDouble("valor"));
                        q.setStatus(rs.getInt("status"));
                        
                        lista.add(q);
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaQuartoDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return lista;
    }

    public DiariaQuarto getCarregaQuartosPorDiaria(int idDiaria) {
        DiariaQuarto dq = new DiariaQuarto();
        dq.setQuartosVinculados(quartosVinculadosPorDiaria(idDiaria));
        dq.setQuartosNaoVinculados(quartosNaoVinculadosPorDiaria(idDiaria));
        return dq;
    }
}