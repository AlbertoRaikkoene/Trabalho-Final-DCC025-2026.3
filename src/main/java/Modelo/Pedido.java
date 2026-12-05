package Modelo;

import Excecoes.DadoInvalidoException;
import Excecoes.PedidoInvalidoException;
import Excecoes.SaldoInsuficienteException;
import Excecoes.SituacaoInvalidaException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class Pedido {

    private static final int MAX_AVALIACOES = 2;
    private static final Random RANDOM = new Random();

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
    private final List<Avaliacao> avaliacaos = new ArrayList<Avaliacao>();

    public Pedido(int codigo, Cliente cliente, Restaurante restaurante, List<ItemPedido>itens, Cupom cupom)
            throws PedidoInvalidoException, DadoInvalidoException, SaldoInsuficienteException {
        if (cliente == null || restaurante == null){
            throw new PedidoInvalidoException("Cliente é obrigatório");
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
        double total = soma - desconto + frete;

        cliente.debitar(total);

        this.codigo = codigo;
        this.cliente = cliente;
        this.restaurante = restaurante;
        this.situacao = SituacaoPedido.AGUARDANDO_ACEITE;
        this.itens = Collections.unmodifiableList(new ArrayList<>(itens));
        this.cupom = cupom;
        this.subtotal = soma;
        this.valorDesconto = desconto;
        this.valorFrete = CalculadoraFrete.calcularFrete(distancia);
        this.valorTotal = total;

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

    public void avancarSituacao(SituacaoPedido nova) throws SituacaoInvalidaException{
        if(!this.situacao.podeIrPara(nova)){
            throw new SituacaoInvalidaException(
                    "Não é possível alterar a situação de " + this.situacao + " para " + nova);
        }
        this.situacao = nova;
    }

    public int calcularVolume(){
        int volume = 0;
        for (ItemPedido ip : this.itens){
            volume += ip.getQuantidade();
        }
        return volume;
    }

    public void aceitar()throws SituacaoInvalidaException{
        avancarSituacao(SituacaoPedido.EM_PREPARO);
    }

    public void recusar() throws SituacaoInvalidaException, PedidoInvalidoException, DadoInvalidoException {
        if (!situacao.podeIrPara(SituacaoPedido.RECUSADO)){
            throw new SituacaoInvalidaException("Não é possível recusar um pedido em " + situacao);
        }
        restaurante.finalizarPedido(this);
        situacao = SituacaoPedido.RECUSADO;
        cliente.creditar(valorTotal);
    }

    public Entrega iniciarEntrega(Motoboy motoboy) throws PedidoInvalidoException, DadoInvalidoException, SituacaoInvalidaException {
        if (motoboy == null){
            throw new PedidoInvalidoException("Motoboy é obrigatório");
        }
        if (entrega != null){
            throw new PedidoInvalidoException("O pedido já foi iniciado por um motoboy");
        }
        if (!situacao.podeIrPara(SituacaoPedido.EM_ENTREGA)){
            throw new SituacaoInvalidaException("Não é possível iniciar entrega com pedido em " + situacao);
        }
        Entrega nova = new Entrega(gerarCodigoEntrega(), 0.0, motoboy);
        situacao = SituacaoPedido.EM_ENTREGA;
        entrega = nova;
        return nova;
    }

    public void encerrarEntrega(String codigoInformado) throws PedidoInvalidoException, SituacaoInvalidaException {
        if (entrega == null){
            throw new PedidoInvalidoException("O pedido ainda não esta em entrega");
        }
        if (!entrega.confirmaCodigoEntrega(codigoInformado)){
            throw new PedidoInvalidoException("Código de entrega incorreto");
        }
        if (!situacao.podeIrPara(SituacaoPedido.ENTREGUE)){
            throw new SituacaoInvalidaException("Não é possível finalizar entrega em " + situacao);
        }
        restaurante.finalizarPedido(this);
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
        if (avaliacaos.size() >= MAX_AVALIACOES){
            throw new PedidoInvalidoException("O pedido já foi avaliada por completo");
        }
        for (Avaliacao existente : avaliacaos){
            if (existente.getAvaliado() == alvo){
                throw new PedidoInvalidoException("Este participante já foi avaliado no pedido");
            }
        }
        Avaliacao nova = new Avaliacao(this, alvo, nota);
        avaliacaos.add(nova);
        alvo.receberAvaliacao(nova);
    }

    private boolean isAvaliavelDoPedido(Avaliavel alvo){
        return alvo == restaurante || (entrega != null && alvo == entrega.getMotoboy());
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
    public List<Avaliacao> getAvaliacaos() {return Collections.unmodifiableList(avaliacaos);}
}
