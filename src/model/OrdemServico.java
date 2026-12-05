package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class OrdemServico {
    private int idOs;
    private LocalDate dataEntrada;
    private String servicoContratado;
    private String problemaRelatado;
    private String statusOs;
    private Equipamento equipamento;

    public OrdemServico() {
    }

    public OrdemServico(int idOs, LocalDate dataEntrada, String servicoContratado, String problemaRelatado, String statusOs, Equipamento equipamento) {
        this.idOs = idOs;
        this.dataEntrada = dataEntrada;
        this.servicoContratado = servicoContratado;
        this.problemaRelatado = problemaRelatado;
        this.statusOs = statusOs;
        this.equipamento = equipamento;
    }

    public void atualizarStatus(String novoStatus) {
        this.statusOs = novoStatus;
    }

    public String emitirResumoOs() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return "\n================ ORDEM DE SERVIÇO #" + idOs + " ================" +
               "\nData de Entrada: " + dataEntrada.format(fmt) +
               "\nStatus: " + statusOs +
               "\nCliente: " + equipamento.getCliente().getNomeCompleto() + " | WhatsApp: " + equipamento.getCliente().getTelefoneWhatsapp() +
               "\nEquipamento: " + equipamento.getTipo() + " (" + equipamento.getProcessador() + " / " + equipamento.getMemoriaRam() + ")" +
               "\nServiço Contratado: " + servicoContratado +
               "\nProblema Relatado: " + problemaRelatado +
               "\n=======================================================";
    }

    public int getIdOs() {
        return idOs;
    }

    public void setIdOs(int idOs) {
        this.idOs = idOs;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public String getServicoContratado() {
        return servicoContratado;
    }

    public void setServicoContratado(String servicoContratado) {
        this.servicoContratado = servicoContratado;
    }

    public String getProblemaRelatado() {
        return problemaRelatado;
    }

    public void setProblemaRelatado(String problemaRelatado) {
        this.problemaRelatado = problemaRelatado;
    }

    public String getStatusOs() {
        return statusOs;
    }

    public void setStatusOs(String statusOs) {
        this.statusOs = statusOs;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public void setEquipamento(Equipamento equipamento) {
        this.equipamento = equipamento;
    }
}