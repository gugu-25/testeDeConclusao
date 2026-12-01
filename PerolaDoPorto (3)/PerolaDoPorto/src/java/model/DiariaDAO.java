package model;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DiariaDAO extends DataBaseDAO {

    public DiariaDAO() throws ClassNotFoundException {
    }
    
    public ArrayList<Diaria> getLista() {
        ArrayList<Diaria> lista = new ArrayList<>();
        String sql = "SELECT * FROM diaria";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql);
                 ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    Diaria d = new Diaria();
                    d.setIdDiaria(rs.getInt("idDiaria"));
                    d.setValorDiaria(rs.getDouble("valorDiaria"));
                    d.setDescricao(rs.getString("descricao"));
                    d.setStatusHospedagem(rs.getInt("statusHospedagem"));
                    d.setValorTotal(rs.getDouble("valorTotal"));
                    d.setStatusPagamento(rs.getInt("statusPagamento"));
                    d.setFeitoEm(rs.getDate("feitoEm"));
                    d.setPagoEm(rs.getDate("pagoEm"));
                    
                    try {
                        ClienteDAO cDAO = new ClienteDAO();
                        d.setCliente(cDAO.getCarregaPorID(rs.getInt("cliente_idCliente")));
                        
                        UsuarioDAO uDAO = new UsuarioDAO();
                        d.setUsuario(uDAO.getCarregaPorID(rs.getInt("usuario_idUsuario")));
                        
                        PendenciasDAO pDAO = new PendenciasDAO();
                        d.setPendencias(pDAO.getListaPorDiaria(d.getIdDiaria()));
                        
                        DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
                        d.setCarrinhoQuarto(dqDAO.quartosVinculadosPorDiaria(d.getIdDiaria())); 
                        
                    } catch (ClassNotFoundException ex) {
                        Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    
                    lista.add(d);
                }  
            }    
        } catch (SQLException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return lista;
    }
    
    public Diaria getCarregaPorID(int idDiaria) {
        Diaria d = new Diaria();
        String sql = "SELECT * FROM diaria WHERE idDiaria=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, idDiaria);    
                try (ResultSet rs = pstm.executeQuery()) {
                    if (rs.next()) {
                        d = new Diaria();
                        d.setIdDiaria(rs.getInt("idDiaria"));
                        d.setValorDiaria(rs.getDouble("valorDiaria"));
                        d.setDescricao(rs.getString("descricao"));
                        d.setStatusHospedagem(rs.getInt("statusHospedagem"));
                        d.setValorTotal(rs.getDouble("valorTotal"));
                        d.setStatusPagamento(rs.getInt("statusPagamento"));
                        d.setFeitoEm(rs.getDate("feitoEm"));
                        d.setPagoEm(rs.getDate("pagoEm"));
                        
                        try {
                            ClienteDAO cDAO = new ClienteDAO();
                            d.setCliente(cDAO.getCarregaPorID(rs.getInt("cliente_idCliente")));
                            
                            UsuarioDAO uDAO = new UsuarioDAO();
                            d.setUsuario(uDAO.getCarregaPorID(rs.getInt("usuario_idUsuario")));
                            
                            PendenciasDAO pDAO = new PendenciasDAO();
                            d.setPendencias(pDAO.getListaPorDiaria(d.getIdDiaria()));
                            
                            DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
                            d.setCarrinhoQuarto(dqDAO.quartosVinculadosPorDiaria(d.getIdDiaria())); 
                            
                        } catch (ClassNotFoundException ex) {
                            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    }  
                }            
            }    
        } catch (SQLException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return d;
    }
    
    public boolean gravar(Diaria d) {
        boolean sucesso = false;
        boolean novaDiaria = d.getIdDiaria() == 0;
        boolean transacaoIniciada = false;
        String sql;
        if (novaDiaria) {
            sql = "INSERT INTO diaria(valorDiaria, descricao, statusHospedagem, valorTotal, statusPagamento, feitoEm, pagoEm, usuario_idUsuario, cliente_idCliente) VALUES(?,?,?,?,?,?,?,?,?)";
        } else {
            sql = "UPDATE diaria SET valorDiaria=?, descricao=?, statusHospedagem=?, valorTotal=?, statusPagamento=?, feitoEm=?, pagoEm=?, usuario_idUsuario=?, cliente_idCliente=? WHERE idDiaria=?";
        }
        
        try {
            this.conectar();
            if (novaDiaria) {
                conn.setAutoCommit(false);
                transacaoIniciada = true;
            }
            try (PreparedStatement pstm = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                pstm.setDouble(1, d.getValorDiaria());
                pstm.setString(2, d.getDescricao());
                pstm.setInt(3, d.getStatusHospedagem());
                pstm.setDouble(4, d.getValorTotal());
                pstm.setInt(5, d.getStatusPagamento());
                
                if (d.getFeitoEm() != null) {
                    pstm.setDate(6, new Date(d.getFeitoEm().getTime()));
                } else {
                    pstm.setNull(6, Types.DATE);
                }
                
                if (d.getPagoEm() != null) {
                    pstm.setDate(7, new Date(d.getPagoEm().getTime()));
                } else {
                    pstm.setNull(7, Types.DATE);
                }
                
                pstm.setInt(8, d.getUsuario().getIdUsuario());
                pstm.setInt(9, d.getCliente().getIdCliente());
                
                if (d.getIdDiaria() > 0) {
                    pstm.setInt(10, d.getIdDiaria());
                }
                
                int rowsAffected = pstm.executeUpdate();
                
                if (rowsAffected > 0) {
                    if (novaDiaria) {
                        try (ResultSet rs = pstm.getGeneratedKeys()) {
                            if (!rs.next()) {
                                throw new SQLException("Não foi possível obter o ID da diária criada.");
                            }
                            d.setIdDiaria(rs.getInt(1));
                        }
                        if (d.getCarrinhoQuarto() != null) {
                            for (DiariaQuarto item : d.getCarrinhoQuarto()) {
                                if (item == null || item.getQuarto() == null
                                        || item.getQuarto().getIdQuarto() <= 0
                                        || !vincularNaConexao(d.getIdDiaria(), item)) {
                                    throw new SQLException("Não foi possível vincular todos os quartos à diária.");
                                }
                            }
                        }
                        conn.commit();
                        transacaoIniciada = false;
                    }
                    sucesso = true;
                    
                    if (d.getPendencias() != null && !d.getPendencias().isEmpty()) {
                        PendenciasDAO pDAO = new PendenciasDAO();
                        for (Pendencias item : d.getPendencias()) {
                            pDAO.gravar(item, d.getIdDiaria());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
            if (transacaoIniciada) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, rollbackError);
                }
            }
            if (novaDiaria && !sucesso) {
                d.setIdDiaria(0);
            }
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, ex);
            if (transacaoIniciada) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, rollbackError);
                }
            }
            if (novaDiaria && !sucesso) {
                d.setIdDiaria(0);
            }
        } finally {
            this.desconectar();
        }
        return sucesso;
    }

    private boolean vincularNaConexao(int idDiaria, DiariaQuarto item) throws SQLException {
        String sql = "INSERT INTO diaria_quarto (diaria_idDiaria, quarto_idQuarto, valorAtual, checkIn, checkOut) VALUES(?,?,?,?,?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, idDiaria);
            pstm.setInt(2, item.getQuarto().getIdQuarto());
            pstm.setDouble(3, item.getValorAtual());
            if (item.getCheckIn() != null) {
                pstm.setDate(4, new Date(item.getCheckIn().getTime()));
            } else {
                pstm.setNull(4, Types.DATE);
            }
            if (item.getCheckOut() != null) {
                pstm.setDate(5, new Date(item.getCheckOut().getTime()));
            } else {
                pstm.setNull(5, Types.DATE);
            }
            return pstm.executeUpdate() > 0;
        }
    }

    public boolean atualizarResumo(int idDiaria) {
        ArrayList<DiariaQuarto> quartos;
        try {
            DiariaQuartoDAO dqDAO = new DiariaQuartoDAO();
            quartos = dqDAO.quartosVinculadosPorDiaria(idDiaria);
        } catch (ClassNotFoundException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
            return false;
        }

        String sql = "UPDATE diaria SET descricao=?, valorDiaria=?, valorTotal=? WHERE idDiaria=?";
        try {
            this.conectar();
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setString(1, ResumoDiaria.descricao(quartos));
                pstm.setDouble(2, ResumoDiaria.valorPorNoite(quartos));
                pstm.setDouble(3, ResumoDiaria.valorTotal(quartos));
                pstm.setInt(4, idDiaria);
                return pstm.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
            return false;
        } finally {
            this.desconectar();
        }
    }
    
    public boolean desativar(Diaria d) {
        boolean sucesso = false;
        try {
            this.conectar();
            String sql = "UPDATE diaria SET statusHospedagem=2 WHERE idDiaria=?";
            try (PreparedStatement pstm = conn.prepareStatement(sql)) {
                pstm.setInt(1, d.getIdDiaria());
                int rowsAffected = pstm.executeUpdate();
                if (rowsAffected > 0) {
                    sucesso = true;
                }
            }
        } catch (SQLException e) {
            Logger.getLogger(DiariaDAO.class.getName()).log(Level.SEVERE, null, e);
        } finally {
            this.desconectar();
        }
        return sucesso;
    }
}