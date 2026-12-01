/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import java.util.Date;

/**
 *
 * @author Hugo
 */
public class Pendencias {
    private int idPendencias;	 			
    private String descricao;				
    private double valor;	                  
    private Date dataRegistro;			
    private int status;
    private int idDiaria;

    public Pendencias() {
    }

    public Pendencias(int idPendencias, String descricao, double valor, Date dataRegistro, int status) {
        this.idPendencias = idPendencias;
        this.descricao = descricao;
        this.valor = valor;
        this.dataRegistro = dataRegistro;
        this.status = status;
    }

    public int getIdPendencias() {
        return idPendencias;
    }

    public void setIdPendencias(int idPendencias) {
        this.idPendencias = idPendencias;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public Date getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(Date dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getIdDiaria() {
        return idDiaria;
    }

    public void setIdDiaria(int idDiaria) {
        this.idDiaria = idDiaria;
    }

    @Override
    public String toString() {
        return "Pendencias{" + "idPendencias=" + idPendencias + ", descricao=" + descricao + ", valor=" + valor + ", dataRegistro=" + dataRegistro + ", status=" + status + ", idDiaria=" + idDiaria + '}';
    }
    
}
