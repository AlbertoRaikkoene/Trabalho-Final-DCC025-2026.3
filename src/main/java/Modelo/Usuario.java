package Modelo;

import Excecoes.DadoInvalidoException;

import java.util.Map;

public abstract class Usuario {
    private static int ContadorID = 0;
    private final int ID;

    private String nome;
    private String login;
    private String email;
    private String senha;

    public Usuario(String nome, String login, String email, String senha) throws DadoInvalidoException {
        this.nome = validarNome(nome);
        this.login = validarObrigatorio(login, "Loguin");
        this.email = validarObrigatorio(email, "Email");
        this.senha = validarObrigatorio(senha, "Senha");
        this.ID = ++ContadorID;
    }

    private static String validarNome(String nome) throws DadoInvalidoException {
        if (nome == null || nome.trim().length() < 2){
            throw new DadoInvalidoException("Nome deve conter pelo menos 2 caracteres");
        }
        return nome.trim();
    }

    private static String validarObrigatorio(String valor, String campo) throws DadoInvalidoException {
        if (valor == null || valor.isBlank()){
            throw new DadoInvalidoException(campo + " é obrigatório");
        }
        return valor;
    }

    public int getID(){
        return ID;
    }

    public String getNome() {
        return nome;
    }

    public String getLogin() {
        return login;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public abstract String getTipoUsuario();
}
