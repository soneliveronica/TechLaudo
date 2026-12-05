package model;

public class Equipamento {
    private int idEquipamento;
    private String tipo;
    private String processador;
    private String placaMae;
    private String memoriaRam;
    private Cliente cliente;

    public Equipamento() {
    }

    public Equipamento(int idEquipamento, String tipo, String processador, String placaMae, String memoriaRam, Cliente cliente) {
        this.idEquipamento = idEquipamento;
        this.tipo = tipo;
        this.processador = processador;
        this.placaMae = placaMae;
        this.memoriaRam = memoriaRam;
        this.cliente = cliente;
    }

    public int getIdEquipamento() {
        return idEquipamento;
    }

    public void setIdEquipamento(int idEquipamento) {
        this.idEquipamento = idEquipamento;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getProcessador() {
        return processador;
    }

    public void setProcessador(String processador) {
        this.processador = processador;
    }

    public String getPlacaMae() {
        return placaMae;
    }

    public void setPlacaMae(String placaMae) {
        this.placaMae = placaMae;
    }

    public String getMemoriaRam() {
        return memoriaRam;
    }

    public void setMemoriaRam(String memoriaRam) {
        this.memoriaRam = memoriaRam;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    
    @Override
    public String toString() {
        String dono = (cliente != null) ? cliente.getNomeCompleto() : "Sem cliente";
        return tipo + " (" + processador + ") - " + dono;
    }
}