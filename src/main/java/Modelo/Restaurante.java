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
import Excecoes.PedidoInvalidoException;
import Excecoes.SituacaoInvalidaException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class Restaurante extends Usuario implements Avaliavel{
    private final String cnpj;
    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();
    private Endereco endereco;
    private String tipoComida;
    private boolean aberto;
    private int limitePedidos;
    private final List<Pedido> pedidosAndamento = new ArrayList<Pedido>();
    private final List<Cupom> cupons = new ArrayList<Cupom>();
    private final List<Secao> secoes = new ArrayList<Secao>();
    private String horarioFuncionamento;
    private static final long serialVersionUID = 1L;
    @Override
    public void receberAvaliacao(Avaliacao avaliacao){
        avaliacoes.add(avaliacao);
    }

    @Override
    public double getMediaAvaliacoes() {
        return Avaliacao.calcularMedia(avaliacoes);
    }

    @Override
    public String getTipoUsuario() {
        return "Restaurante";
    }

    public Restaurante(String nome, String login, String email, String senha,
                       String cnpj, Endereco endereco, String tipoComida, String horarioFuncionamento,
                       boolean aberto, int limitePedidos)
            throws DadoInvalidoException {
        super(nome, login, email, senha);

        if (endereco == null){
            throw new DadoInvalidoException("Endereço é obrigatório");
        }

        if (tipoComida == null || tipoComida.isBlank()){
            throw new DadoInvalidoException("Tipo de Comida é obrigatório");
        }

        if (limitePedidos <= 0){
            throw new DadoInvalidoException("Limite de pedidos deve ser maior que zero");
        }

        if (!ValidadorDocumentos.validarCNPJ(cnpj)){
            throw new DadoInvalidoException("CNPJ inválido");
        }

        if (horarioFuncionamento == null || horarioFuncionamento.isBlank()){
            throw new DadoInvalidoException("Horário de funcionamento é obrigatório");
        }

        this.cnpj = ValidadorDocumentos.somenteDigitos(cnpj);
        this.endereco = endereco;
        this.tipoComida = tipoComida.trim();
        this.aberto = aberto;
        this.limitePedidos = limitePedidos;
        this.horarioFuncionamento = horarioFuncionamento.trim();
    }

    public Endereco getEndereco() {return endereco;}
    public String getCnpj() {return cnpj; }
    public List<Avaliacao> getAvaliacoes() {return Collections.unmodifiableList(avaliacoes);}
    public String getTipoComida() {return tipoComida;}
    public int getLimitePedidos() {return limitePedidos;}
    public boolean isAberto() {return aberto;}
    public List<Pedido> getPedidosAndamento(){return Collections.unmodifiableList(pedidosAndamento);}
    public boolean possuiCupom(Cupom cupom){return cupons.contains(cupom);}
    public List<Cupom> getCupons(){return Collections.unmodifiableList(cupons);}
    public List<Secao> getSecoes() {return Collections.unmodifiableList(secoes);}
    public String getHorarioFuncionamento(){return horarioFuncionamento;}

    public void adicionarPedido(Pedido pedido)throws PedidoInvalidoException {
        if (!isAbertoParaPedidos()){
            throw new PedidoInvalidoException("O restaurante não está recebendo " +
                    "mais pedidos ou não esta em funcionamento");
        }
        pedidosAndamento.add(pedido);
    }

    public void finalizarPedido(Pedido pedido)throws PedidoInvalidoException{
        if (pedido == null || !pedidosAndamento.remove(pedido)){
            throw new PedidoInvalidoException("O pedido não esta em andamento neste restaurante");
        }
    }

    public void adicionarCupom(Cupom cupom)throws DadoInvalidoException{
        if (cupom == null){
            throw new DadoInvalidoException("Cupom é obrigatório");
        }
        for (Cupom existente : cupons){
            if (existente.getCodigo().equals(cupom.getCodigo())){
                throw new DadoInvalidoException("Já existe um cupom com este código");
            }
        }
        cupons.add(cupom);
    }

    public void adicionarSecao(Secao secao)throws DadoInvalidoException{
        if (secao == null){
            throw new DadoInvalidoException("Seção é obrigatório");
        }
        for (Secao existente : secoes){
            if (existente.getNome().equalsIgnoreCase(secao.getNome())){
                throw new DadoInvalidoException("Já existe uma seção com este nome");
            }
        }
        secoes.add(secao);
    }

    public void aceitarPedido(Pedido pedido)
            throws PedidoInvalidoException, SituacaoInvalidaException {
        verificarRestaurantePedido(pedido);
        pedido.aceitar();
    }

    public void recusarPedido(Pedido pedido)
            throws PedidoInvalidoException, SituacaoInvalidaException, DadoInvalidoException {
        verificarRestaurantePedido(pedido);
        pedido.recusar();
    }

    private void verificarRestaurantePedido(Pedido pedido) throws PedidoInvalidoException {
        if (pedido == null || pedido.getRestaurante() != this){
            throw new PedidoInvalidoException("O pedido não pertence a esse restaurante");
        }
    }

    public boolean isAbertoParaPedidos(){return aberto && pedidosAndamento.size() < limitePedidos;}
    public void setEndereco(Endereco endereco) {this.endereco = endereco;}
    public void setTipoComida(String tipoComida)throws DadoInvalidoException {
        if (tipoComida == null || tipoComida.isBlank()){
            throw new DadoInvalidoException("Tipo de comida não pode ser vazia");
        }
        this.tipoComida = tipoComida.trim();
    }
    public void setAberto(boolean aberto) {this.aberto = aberto;}

    public void setHorarioFuncionamento(String horario) throws DadoInvalidoException {
        if (horario == null || horario.isBlank()) {
            throw new DadoInvalidoException("Horário de funcionamento é obrigatório");
        }
        this.horarioFuncionamento = horario.trim();
    }

    public void setLimitePedidos(int limite) throws DadoInvalidoException {
        if (limite <= 0) {
            throw new DadoInvalidoException("Limite de pedidos deve ser maior que zero");
        }
        this.limitePedidos = limite;
    }

    public void removerSecao(Secao secao) throws DadoInvalidoException {
        if (secao == null || !secoes.remove(secao)) {
            throw new DadoInvalidoException("A seção não pertence ao cardápio");
        }
    }

}
