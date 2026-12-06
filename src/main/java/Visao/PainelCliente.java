package Visao;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.RUFoodException;
import Modelo.*;
import Sistema.Sistema;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PainelCliente extends JPanel {

    JButton btnGorjeta = new JButton("Dar Gorjeta");
    JButton btnAvaliarRest = new JButton("Avaliar Restaurante");
    JButton btnAvaliarMoto = new JButton("Avaliar Motoboy");

    private final Sistema sistema;
    private final TelaPrincipal frame;
    private final Cliente cliente;

    private final JLabel lblSaldo = new JLabel();
    private final DefaultListModel<Restaurante> modelRestaurantes = new DefaultListModel<>();
    private final DefaultListModel<Item> modelItensCardapio = new DefaultListModel<>();
    private final DefaultListModel<ItemPedido> modelCarrinho = new DefaultListModel<>();
    private final DefaultListModel<Pedido> modelPedidos = new DefaultListModel<>();
    private final DefaultListModel<Transacao> modelExtrato = new DefaultListModel<>();

    private final JList<Restaurante> listRestaurantes = new JList<>(modelRestaurantes);
    private final JList<Item> listCardapio = new JList<>(modelItensCardapio);
    private final JList<ItemPedido> listCarrinho = new JList<>(modelCarrinho);
    private final JList<Pedido> listPedidos = new JList<>(modelPedidos);

    private final JTextField txtCupom = new JTextField(10);

    public PainelCliente(Sistema sistema, TelaPrincipal frame, Cliente cliente) {
        this.sistema = sistema;
        this.frame = frame;
        this.cliente = cliente;

        setLayout(new BorderLayout(8, 8));

        // Topo: Boas-vindas, Saldo e Sair
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRecarregar = new JButton("+ Recarregar Saldo");
        JButton btnSair = new JButton("Sair");
        topo.add(new JLabel("Cliente: " + cliente.getNome() + " | "));
        topo.add(lblSaldo);
        topo.add(btnRecarregar);
        JButton btnConta = new JButton("Minha Conta");
        btnConta.addActionListener(e -> frame.abrirDialogoConta(cliente));
        topo.add(btnConta);
        topo.add(btnSair);
        add(topo, BorderLayout.NORTH);

        // Abas principais
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Fazer Pedido", criarAbaNovoPedido());
        abas.addTab("Meus Pedidos", criarAbaMeusPedidos());
        abas.addTab("Extrato", new JScrollPane(new JList<>(modelExtrato)));
        add(abas, BorderLayout.CENTER);

        // Eventos do topo
        btnRecarregar.addActionListener(e -> {
            String val = JOptionPane.showInputDialog(this, "Valor da recarga (R$):");
            if (val == null) return;
            try {
                cliente.addCredito(Double.parseDouble(val.replace(",", ".")));
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Saldo atualizado!");
            } catch (NumberFormatException ex) {
                frame.exibirErro(new Exception("Valor numérico inválido."));
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        btnSair.addActionListener(e -> frame.mostrarLogin());

        atualizarTela();
    }

    private JPanel criarAbaNovoPedido() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 8));

        //Restaurantes
        JPanel pRest = new JPanel(new BorderLayout());
        pRest.setBorder(BorderFactory.createTitledBorder("1. Restaurantes"));
        listRestaurantes.setCellRenderer((list, r, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(r.getNome() + " (" + r.getTipoComida() + ") - Nota: "
                    + String.format("%.1f", r.getMediaAvaliacoes()) + (r.isAberto() ? " [ABERTO]" : " [FECHADO]"));
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });
        listRestaurantes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                modelCarrinho.clear();
                carregarCardapio(listRestaurantes.getSelectedValue());
            }
        });
        pRest.add(new JScrollPane(listRestaurantes), BorderLayout.CENTER);

        //Cardápio
        JPanel pCard = new JPanel(new BorderLayout());
        pCard.setBorder(BorderFactory.createTitledBorder("2. Cardápio"));
        listCardapio.setCellRenderer((list, item, index, isSelected, cellHasFocus) -> {
            String tag = (item.isPratoDoDia() ? " [PRATO DO DIA]" : "") + (item.isDisponivel() ? "" : " [INDISPONÍVEL]");
            JLabel l = new JLabel(item.getNome() + " - R$" + String.format("%.2f", item.getPreco()) + tag);
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });
        JButton btnAddItem = new JButton("Adicionar ao Carrinho ->");
        btnAddItem.addActionListener(e -> {
            Item item = listCardapio.getSelectedValue();
            if (item == null) return;
            String qtdStr = JOptionPane.showInputDialog(this, "Quantidade:", "1");
            if (qtdStr == null) return;
            try {
                int qtd = Integer.parseInt(qtdStr.trim());
                modelCarrinho.addElement(new ItemPedido(item, qtd));
            } catch (NumberFormatException ex) {
                frame.exibirErro(new Exception("Quantidade inválida."));
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });
        pCard.add(new JScrollPane(listCardapio), BorderLayout.CENTER);
        pCard.add(btnAddItem, BorderLayout.SOUTH);

        //Carrinho e Fechamento
        JPanel pCarr = new JPanel(new BorderLayout());
        pCarr.setBorder(BorderFactory.createTitledBorder("3. Carrinho"));
        listCarrinho.setCellRenderer((list, ip, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(ip.getQuantidade() + "x " + ip.getItem().getNome()
                    + " = R$" + String.format("%.2f", ip.calcularSubTotalItem()));
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JPanel pSul = new JPanel(new GridLayout(0, 1, 4, 4));
        JPanel pCupom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pCupom.add(new JLabel("Cupom:"));
        pCupom.add(txtCupom);

        JButton btnLimpar = new JButton("Limpar Carrinho");
        JButton btnFinalizar = new JButton("Confirmar Pedido");

        btnLimpar.addActionListener(e -> modelCarrinho.clear());
        btnFinalizar.addActionListener(e -> finalizarPedido());

        pSul.add(pCupom);
        pSul.add(btnLimpar);
        pSul.add(btnFinalizar);

        pCarr.add(new JScrollPane(listCarrinho), BorderLayout.CENTER);
        pCarr.add(pSul, BorderLayout.SOUTH);

        panel.add(pRest);
        panel.add(pCard);
        panel.add(pCarr);
        return panel;
    }

    private void finalizarPedido() {
        Restaurante r = listRestaurantes.getSelectedValue();
        if (r == null) {
            frame.exibirErro(new Exception("Selecione um restaurante."));
            return;
        }
        List<ItemPedido> itens = new ArrayList<>();
        for (int i = 0; i < modelCarrinho.size(); i++) {
            itens.add(modelCarrinho.get(i));
        }

        Cupom cupomEscolhido = null;
        String codCupom = txtCupom.getText().trim();
        if (!codCupom.isEmpty()) {
            for (Cupom c : r.getCupons()) {
                if (c.getCodigo().equalsIgnoreCase(codCupom)) {
                    cupomEscolhido = c;
                    break;
                }
            }
            if (cupomEscolhido == null) {
                frame.exibirErro(new Exception("Cupom não encontrado neste restaurante."));
                return;
            }
        }

        try {
            Pedido previa = new Pedido(0, cliente, r, itens, cupomEscolhido);

            String resumo = String.format(
                    "Resumo do Pedido - %s\n\n" +
                            "Subtotal: R$ %.2f\n" +
                            "Desconto: - R$ %.2f\n" +
                            "Frete: + R$ %.2f\n" +
                            "----------------------------\n" +
                            "TOTAL: R$ %.2f\n\n" +
                            "Deseja confirmar o pedido?",
                    r.getNome(),
                    previa.getSubtotal(),
                    previa.getValorDesconto(),
                    previa.getValorFrete(),
                    previa.getValorTotal()
            );

            int opcao = JOptionPane.showConfirmDialog(
                    this, resumo, "Confirmar Pedido", JOptionPane.YES_NO_OPTION
            );
            if (opcao != JOptionPane.YES_OPTION) {
                return;
            }

            Pedido p = sistema.realizarPedido(cliente, r, itens, cupomEscolhido);
            modelCarrinho.clear();
            txtCupom.setText("");
            atualizarTela();
            frame.exibirInfo("Pedido #" + p.getCodigo() + " realizado! Total: R$" + String.format("%.2f", p.getValorTotal()));
        } catch (RUFoodException ex) {
            frame.exibirErro(ex);
        }
    }

    private JPanel criarAbaMeusPedidos() {

        JButton btnAtualizar = new JButton("Atualizar");

        btnGorjeta.setEnabled(false);
        btnAvaliarRest.setEnabled(false);
        btnAvaliarMoto.setEnabled(false);

        listPedidos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Pedido selecionado = listPedidos.getSelectedValue();
                boolean entregue = selecionado != null && selecionado.getSituacao() == SituacaoPedido.ENTREGUE;
                btnGorjeta.setEnabled(entregue);
                btnAvaliarRest.setEnabled(entregue);
                btnAvaliarMoto.setEnabled(entregue);
            }
        });
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        listPedidos.setCellRenderer((list, p, index, isSelected, cellHasFocus) -> {
            String codEntrega = (p.getEntrega() != null) ? " | Cód. Entrega: " + p.getEntrega().getCodigoEntrega() : "";
            JLabel l = new JLabel("Pedido #" + p.getCodigo() + " - " + p.getRestaurante().getNome()
                    + " | Total: R$" + String.format("%.2f", p.getValorTotal())
                    + " | Status: " + p.getSituacao() + codEntrega);
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));

        btnAtualizar.addActionListener(e -> atualizarTela());

        btnGorjeta.addActionListener(e -> {
            Pedido p = listPedidos.getSelectedValue();
            if (p == null) return;
            String val = JOptionPane.showInputDialog(this, "Valor da gorjeta (R$):");
            if (val == null) return;
            try {
                p.registrarGorjeta(Double.parseDouble(val.replace(",", ".")));
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Gorjeta registrada!");
            } catch (NumberFormatException ex) {
                frame.exibirErro(new Exception("Valor inválido."));
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        btnAvaliarRest.addActionListener(e -> {
            Pedido p = listPedidos.getSelectedValue();
            if (p != null) avaliarAlvo(p, p.getRestaurante(), "Restaurante");
        });

        btnAvaliarMoto.addActionListener(e -> {
            Pedido p = listPedidos.getSelectedValue();
            if (p == null) return;
            if (p.getEntrega() == null) {
                frame.exibirErro(new Exception("Este pedido não possui entrega associada."));
                return;
            }
            avaliarAlvo(p, p.getEntrega().getMotoboy(), "Motoboy");
        });

        botoes.add(btnAtualizar);
        botoes.add(btnGorjeta);
        botoes.add(btnAvaliarRest);
        botoes.add(btnAvaliarMoto);

        panel.add(new JScrollPane(listPedidos), BorderLayout.CENTER);
        panel.add(botoes, BorderLayout.SOUTH);
        return panel;
    }

    private void avaliarAlvo(Pedido p, Avaliavel alvo, String nomeAlvo) {
        String notaStr = JOptionPane.showInputDialog(this, "Nota para o " + nomeAlvo + " (1 a 5):");
        if (notaStr == null) return;
        try {
            p.avaliar(alvo, Integer.parseInt(notaStr.trim()));
            sistema.salvarTudo();
            atualizarTela();
            frame.exibirInfo("Avaliação registrada!");
        } catch (NumberFormatException ex) {
            frame.exibirErro(new Exception("Digite um número inteiro de 1 a 5."));
        } catch (RUFoodException ex) {
            frame.exibirErro(ex);
        }
    }

    private void carregarCardapio(Restaurante r) {
        modelItensCardapio.clear();
        if (r == null) return;
        for (Secao s : r.getSecoes()) {
            for (Item item : s.getItens()) {
                modelItensCardapio.addElement(item);
            }
        }
    }

    public void atualizarTela() {
        lblSaldo.setText("Saldo: R$ " + String.format("%.2f", cliente.getSaldo()));

        modelRestaurantes.clear();
        for (Restaurante r : sistema.listarRestaurantes()) {
            modelRestaurantes.addElement(r);
        }

        modelPedidos.clear();
        try {
            for (Pedido p : sistema.listarPedidos(cliente)) {
                modelPedidos.addElement(p);
            }
        } catch (RUFoodException ignored) {}

        modelExtrato.clear();
        for (Transacao t : cliente.getTransacoes()) {
            modelExtrato.addElement(t);
        }
        btnGorjeta.setEnabled(false);
        btnAvaliarRest.setEnabled(false);
        btnAvaliarMoto.setEnabled(false);
    }
}