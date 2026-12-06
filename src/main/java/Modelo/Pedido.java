package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Pedido implements Serializable {

    private static final int MAX_AVALIACOES = 2;
    private static final Random RANDOM = new Random();
    private static final long serialVersionUID = 1L;
    private final int codigo;
    private final Cliente cliente;
    private final Restaurante restaurante;
    private final List<ItemPedido> itens;
    private final Cupom cupom;
    private final double subtotal;
    private final double valorDesconto;
    private final double valorFrete;
    private final double valorTotal;
    private SituacaoPedido situacao;
    private Entrega entrega;
    private boolean confirmado;
    private final List<Avaliacao> avaliacoes = new ArrayList<Avaliacao>();

    public Pedido(int codigo, Cliente cliente, Restaurante restaurante, List<ItemPedido>itens, Cupom cupom)
            throws PedidoInvalidoException {
        if (cliente == null || restaurante == null){
            throw new PedidoInvalidoException("Cliente e Restaurante são obrigatórios");
        }
        if (!restaurante.isAbertoParaPedidos()){
            throw new PedidoInvalidoException("O restaurante está fechado ou atingiu o limite de pedidos");
        }
        if (itens == null || itens.isEmpty()){
            throw new PedidoInvalidoException("Pedido deve conter pelo menos um item");
        }

        double soma = 0.0;
        for (ItemPedido ip : itens){
            soma += ip.calcularSubTotalItem();
        }
        double desconto = calcularDesconto(cupom, soma, restaurante);
        int distancia = restaurante.getEndereco().distanciaAte(cliente.getEndereco());
        double frete = CalculadoraFrete.calcularFrete(distancia);

        this.codigo = codigo;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.itens = Collections.unmodifiableList(new ArrayList<>(itens));
        this.cupom = cupom;
        this.subtotal = soma;
        this.valorDesconto = desconto;
        this.valorFrete = frete;
        this.valorTotal = soma - desconto + frete;
        this.situacao = SituacaoPedido.AGUARDANDO_ACEITE;
        this.confirmado = false;
    }

    private static double calcularDesconto(Cupom cupom, double subtotal, Restaurante restaurante) throws PedidoInvalidoException{
        if (cupom == null){
            return 0.0;
        }
        if (!restaurante.possuiCupom(cupom)){
            throw new PedidoInvalidoException("O cupom não pertence ao restaurante");
        }
        if (!cupom.isValido(LocalDateTime.now())){
            throw new PedidoInvalidoException("O cupom não esta no prazo de validade");
        }
        return Math.min(cupom.calcularDesconto(subtotal),subtotal);
    }

    private void validarSituacao(SituacaoPedido nova) throws SituacaoInvalidaException{
        if(!this.situacao.podeIrPara(nova)){
            throw new SituacaoInvalidaException(
                    "Não é possível alterar a situação de " + this.situacao + " para " + nova);
        }
    }

    public int calcularVolume(){
        int volume = 0;
        for (ItemPedido ip : this.itens){
            volume += ip.getQuantidade();
        }
        return volume;
    }

    public void aceitar()throws SituacaoInvalidaException{
        validarSituacao(SituacaoPedido.EM_PREPARO);
        situacao = SituacaoPedido.EM_PREPARO;
    }

    public void recusar() throws SituacaoInvalidaException, PedidoInvalidoException, DadoInvalidoException {
        validarSituacao(SituacaoPedido.RECUSADO);
        restaurante.finalizarPedido(this);
        cliente.creditar(valorTotal);
        situacao = SituacaoPedido.RECUSADO;
    }

    public Entrega iniciarEntrega(Motoboy motoboy) throws PedidoInvalidoException, DadoInvalidoException, SituacaoInvalidaException {
        if (motoboy == null){
            throw new PedidoInvalidoException("Motoboy é obrigatório");
        }
        if (entrega != null){
            throw new PedidoInvalidoException("O pedido já foi iniciado por um motoboy");
        }
        validarSituacao(SituacaoPedido.EM_ENTREGA);
        Entrega nova = new Entrega(gerarCodigoEntrega(), 0.0, motoboy);
        situacao = SituacaoPedido.EM_ENTREGA;
        entrega = nova;
        return nova;
    }

    public void encerrarEntrega(String codigoInformado)
            throws PedidoInvalidoException, SituacaoInvalidaException, CodigoEntregaInvalidoException {
        if (entrega == null){
            throw new PedidoInvalidoException("O pedido ainda não esta em entrega");
        }
        if (!entrega.confirmaCodigoEntrega(codigoInformado)){
            throw new CodigoEntregaInvalidoException("Código de entrega incorreto");
        }
        validarSituacao(SituacaoPedido.ENTREGUE);
        restaurante.finalizarPedido(this);
        entrega.registrarConclusao(LocalDateTime.now());
        situacao = SituacaoPedido.ENTREGUE;
    }

    private static String gerarCodigoEntrega(){
        return String.format("%04d", RANDOM.nextInt(10000));
    }

    public void avaliar(Avaliavel alvo, int nota) throws PedidoInvalidoException, DadoInvalidoException {
        if (situacao != SituacaoPedido.ENTREGUE){
            throw new PedidoInvalidoException("Só é possível avaliar pedidos entregue");
        }
        if (!isAvaliavelDoPedido(alvo)){
            throw new PedidoInvalidoException("O alvo não faz parte desse pedido");
        }
        if (avaliacoes.size() >= MAX_AVALIACOES){
            throw new PedidoInvalidoException("O pedido já foi avaliada por completo");
        }
        for (Avaliacao existente : avaliacoes){
            if (existente.getAvaliado() == alvo){
                throw new PedidoInvalidoException("Este participante já foi avaliado no pedido");
            }
        }
        Avaliacao nova = new Avaliacao(this, alvo, nota);
        avaliacoes.add(nova);
        alvo.receberAvaliacao(nova);
    }

    private boolean isAvaliavelDoPedido(Avaliavel alvo){
        return alvo == restaurante || (entrega != null && alvo == entrega.getMotoboy());
    }

    public void registrarGorjeta(double valor)
            throws PedidoInvalidoException, DadoInvalidoException, SaldoInsuficienteException {
        if (situacao != SituacaoPedido.ENTREGUE){
            throw new PedidoInvalidoException("Só é possível dar gorjeta ao fim do pedido");
        }
        if (entrega.isGorjetaRegistrada()){
            throw new PedidoInvalidoException("A gorjeta desse pedido já foi paga");
        }
        if (valor <= 0){
            throw new DadoInvalidoException("Valor deve ser maior que 0");
        }
        cliente.pagarGorjeta(valor);
        entrega.registrarGorjeta(valor);
    }

    public void confirmar()
            throws PedidoInvalidoException, SaldoInsuficienteException, DadoInvalidoException {
        if (confirmado) {
            throw new PedidoInvalidoException("Este pedido já foi confirmado.");
        }
        restaurante.adicionarPedido(this);
        try {
            cliente.debitar(valorTotal);
        } catch (SaldoInsuficienteException | DadoInvalidoException e) {
            restaurante.finalizarPedido(this);
            throw e;
        }
        confirmado = true;
    }

    public boolean isFinalizado(){
        return situacao == SituacaoPedido.ENTREGUE || situacao == SituacaoPedido.RECUSADO;
    }
    public double getValorFrete() {return valorFrete;}
    public int getCodigo() {return codigo;}
    public Cliente getCliente() {return cliente;}
    public Restaurante getRestaurante(){return restaurante;}
    public List<ItemPedido> getItens(){return itens;}
    public Cupom getCupom(){return cupom;}
    public double getSubtotal() {return subtotal;}
    public double getValorDesconto() {return valorDesconto;}
    public double getValorTotal() {return valorTotal;}
    public SituacaoPedido getSituacao(){return situacao;}
    public Entrega getEntrega(){return entrega;}
    public List<Avaliacao> getAvaliacoes() {return Collections.unmodifiableList(avaliacoes);}
}
