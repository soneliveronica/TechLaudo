package model;

public class Cliente {
    private int idCliente;
    private String nomeCompleto;
    private String telefoneWhatsapp;
    private String email;

    public Cliente() {
    }

    public Cliente(int idCliente, String nomeCompleto, String telefoneWhatsapp, String email) {
        this.idCliente = idCliente;
        this.nomeCompleto = nomeCompleto;
        this.telefoneWhatsapp = telefoneWhatsapp;
        this.email = email;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getTelefoneWhatsapp() {
        return telefoneWhatsapp;
    }

    public void setTelefoneWhatsapp(String telefoneWhatsapp) {
        this.telefoneWhatsapp = telefoneWhatsapp;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    @Override
    public String toString() {
        return idCliente + " - " + nomeCompleto;
    }
}
