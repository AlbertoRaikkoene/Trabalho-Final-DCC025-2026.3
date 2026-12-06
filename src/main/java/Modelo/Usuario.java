package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.DadoInvalidoException;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

public abstract class Usuario implements Serializable {
    private static int ContadorID = 0;
    private final int ID;
    private static final long serialVersionUID = 1L;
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(login, usuario.login);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(login);
    }

    public static void atualizarContadorID(int maiorID){
        if (maiorID > ContadorID){
            ContadorID = maiorID;
        }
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

    public void setNome(String nome) throws DadoInvalidoException {
        this.nome = validarNome(nome);
    }

    public void setEmail(String email) throws DadoInvalidoException {
        this.email = validarObrigatorio(email, "Email");
    }

    public void setSenha(String senha) throws DadoInvalidoException {
        this.senha = validarObrigatorio(senha, "Senha");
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
