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
import java.time.LocalDateTime;

public class PainelRestaurante extends JPanel {

    private final Sistema sistema;
    private final TelaPrincipal frame;
    private final Restaurante restaurante;

    private final JCheckBox chkAberto = new JCheckBox("Restaurante Aberto");
    private final JLabel lblMedia = new JLabel();
    private final DefaultListModel<Pedido> modelPedidos = new DefaultListModel<>();
    private final DefaultListModel<Secao> modelSecoes = new DefaultListModel<>();
    private final DefaultListModel<Item> modelItens = new DefaultListModel<>();
    private final DefaultListModel<Cupom> modelCupons = new DefaultListModel<>();

    private final JList<Pedido> listPedidos = new JList<>(modelPedidos);
    private final JList<Secao> listSecoes = new JList<>(modelSecoes);
    private final JList<Item> listItens = new JList<>(modelItens);

    public PainelRestaurante(Sistema sistema, TelaPrincipal frame, Restaurante restaurante) {
        this.sistema = sistema;
        this.frame = frame;
        this.restaurante = restaurante;

        setLayout(new BorderLayout(8, 8));

        // Topo
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        chkAberto.setSelected(restaurante.isAberto());
        chkAberto.addActionListener(e -> {
            restaurante.setAberto(chkAberto.isSelected());
            sistema.salvarTudo();
        });
        JButton btnConta = new JButton("Minha Conta");
        btnConta.addActionListener(e -> frame.abrirDialogoConta(restaurante));
        topo.add(btnConta);
        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> frame.mostrarLogin());

        topo.add(new JLabel("Restaurante: " + restaurante.getNome() + " | "));
        topo.add(lblMedia);
        topo.add(chkAberto);
        topo.add(btnSair);
        add(topo, BorderLayout.NORTH);

        // Abas
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Pedidos Recebidos", criarAbaPedidos());
        abas.addTab("Cardápio", criarAbaCardapio());
        abas.addTab("Cupons", criarAbaCupons());
        add(abas, BorderLayout.CENTER);

        atualizarTela();
    }

    private JPanel criarAbaPedidos() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        listPedidos.setCellRenderer((list, p, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel("Pedido #" + p.getCodigo() + " - Cliente: " + p.getCliente().getNome()
                    + " | Total: R$" + String.format("%.2f", p.getValorTotal())
                    + " | Itens: " + p.calcularVolume()
                    + " | Status: " + p.getSituacao());
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAtualizar = new JButton("Atualizar");
        JButton btnAceitar = new JButton("Aceitar Pedido");
        JButton btnRecusar = new JButton("Recusar Pedido");

        btnAtualizar.addActionListener(e -> atualizarTela());

        btnAceitar.addActionListener(e -> {
            Pedido p = listPedidos.getSelectedValue();
            if (p == null) return;
            try {
                restaurante.aceitarPedido(p);
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Pedido #" + p.getCodigo() + " aceito (EM_PREPARO).");
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        btnRecusar.addActionListener(e -> {
            Pedido p = listPedidos.getSelectedValue();
            if (p == null) return;
            try {
                restaurante.recusarPedido(p);
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Pedido #" + p.getCodigo() + " recusado e estornado.");
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        botoes.add(btnAtualizar);
        botoes.add(btnAceitar);
        botoes.add(btnRecusar);

        panel.add(new JScrollPane(listPedidos), BorderLayout.CENTER);
        panel.add(botoes, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel criarAbaCardapio() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 8, 8));

        // Esquerda: Seções
        JPanel pSec = new JPanel(new BorderLayout());
        pSec.setBorder(BorderFactory.createTitledBorder("Seções"));
        listSecoes.setCellRenderer((list, s, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(s.getNome() + " (" + s.getItens().size() + " itens)");
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });
        listSecoes.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) carregarItensSecao(listSecoes.getSelectedValue());
        });

        JButton btnNovaSecao = new JButton("+ Nova Seção");
        btnNovaSecao.addActionListener(e -> {
            String nome = JOptionPane.showInputDialog(this, "Nome da seção:");
            if (nome == null) return;
            try {
                restaurante.adicionarSecao(new Secao(nome));
                sistema.salvarTudo();
                atualizarTela();
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        JButton btnRemoverSecao = new JButton("Remover Seção");
        btnRemoverSecao.addActionListener(e -> {
            Secao s = listSecoes.getSelectedValue();
            if (s == null) return;
            try {
                restaurante.removerSecao(s);
                sistema.salvarTudo();
                atualizarTela();
                carregarItensSecao(null);
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        JPanel bSec = new JPanel(new GridLayout(1, 2, 4, 4));
        bSec.add(btnNovaSecao);
        bSec.add(btnRemoverSecao);

        pSec.add(new JScrollPane(listSecoes), BorderLayout.CENTER);
        pSec.add(bSec, BorderLayout.SOUTH);

        // Direita: Itens da seção selecionada
        JPanel pItens = new JPanel(new BorderLayout());
        pItens.setBorder(BorderFactory.createTitledBorder("Itens da Seção"));
        listItens.setCellRenderer((list, it, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel(it.getNome() + " - R$" + String.format("%.2f", it.getPreco())
                    + (it.isDisponivel() ? " [Disp.]" : " [Indisp.]")
                    + (it.isPratoDoDia() ? " [Prato do Dia]" : ""));
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JPanel bItens = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovoItem = new JButton("+ Item");
        JButton btnEditarItem = new JButton("Editar Item");
        JButton btnRemoverItem = new JButton("Remover Item");
        JButton btnToggleDisp = new JButton("Alternar Disp.");
        JButton btnToggleDia = new JButton("Prato do Dia");

        btnNovoItem.addActionListener(e -> {
            Secao s = listSecoes.getSelectedValue();
            if (s == null) {
                frame.exibirErro(new Exception("Selecione uma seção primeiro."));
                return;
            }
            JTextField txtNome = new JTextField();
            JTextField txtDesc = new JTextField();
            JTextField txtPreco = new JTextField();
            JCheckBox chkDia = new JCheckBox("Prato do Dia");
            JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
            form.add(new JLabel("Nome:")); form.add(txtNome);
            form.add(new JLabel("Descrição:")); form.add(txtDesc);
            form.add(new JLabel("Preço (R$):")); form.add(txtPreco);
            form.add(new JLabel("Destaque:")); form.add(chkDia);

            if (JOptionPane.showConfirmDialog(this, form, "Novo Item", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
                    s.addItem(new Item(txtNome.getText(), txtDesc.getText(), preco, true, chkDia.isSelected()));
                    sistema.salvarTudo();
                    carregarItensSecao(s);
                } catch (NumberFormatException ex) {
                    frame.exibirErro(new Exception("Preço inválido."));
                } catch (RUFoodException ex) {
                    frame.exibirErro(ex);
                }
            }
        });

        btnEditarItem.addActionListener(e -> {
            Item it = listItens.getSelectedValue();
            if (it == null) return;
            JTextField txtNome = new JTextField(it.getNome());
            JTextField txtDesc = new JTextField(it.getDescricao());
            JTextField txtPreco = new JTextField(String.valueOf(it.getPreco()));
            JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
            form.add(new JLabel("Nome:")); form.add(txtNome);
            form.add(new JLabel("Descrição:")); form.add(txtDesc);
            form.add(new JLabel("Preço (R$):")); form.add(txtPreco);

            if (JOptionPane.showConfirmDialog(this, form, "Editar Item", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    double preco = Double.parseDouble(txtPreco.getText().replace(",", "."));
                    it.atualizar(txtNome.getText(), txtDesc.getText(), preco);
                    sistema.salvarTudo();
                    carregarItensSecao(listSecoes.getSelectedValue());
                } catch (NumberFormatException ex) {
                    frame.exibirErro(new Exception("Preço inválido."));
                } catch (RUFoodException ex) {
                    frame.exibirErro(ex);
                }
            }
        });

        btnRemoverItem.addActionListener(e -> {
            Secao s = listSecoes.getSelectedValue();
            Item it = listItens.getSelectedValue();
            if (s == null || it == null) return;
            try {
                s.removerItem(it);
                sistema.salvarTudo();
                carregarItensSecao(s);
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        btnToggleDisp.addActionListener(e -> {
            Item it = listItens.getSelectedValue();
            if (it == null) return;
            it.setDisponivel(!it.isDisponivel());
            sistema.salvarTudo();
            carregarItensSecao(listSecoes.getSelectedValue());
        });

        btnToggleDia.addActionListener(e -> {
            Item it = listItens.getSelectedValue();
            if (it == null) return;
            it.setPratoDoDia(!it.isPratoDoDia());
            sistema.salvarTudo();
            carregarItensSecao(listSecoes.getSelectedValue());
        });

        bItens.add(btnNovoItem);
        bItens.add(btnEditarItem);
        bItens.add(btnRemoverItem);
        bItens.add(btnToggleDisp);
        bItens.add(btnToggleDia);

        pItens.add(new JScrollPane(listItens), BorderLayout.CENTER);
        pItens.add(bItens, BorderLayout.SOUTH);

        panel.add(pSec);
        panel.add(pItens);
        return panel;
    }

    private JPanel criarAbaCupons() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JList<Cupom> listCupons = new JList<>(modelCupons);
        listCupons.setCellRenderer((list, c, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel("Código: " + c.getCodigo() + " | Validade: " + c.getValidade().toLocalDate());
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JButton btnNovoCupom = new JButton("+ Cadastrar Cupom");
        btnNovoCupom.addActionListener(e -> {
            String[] tipos = {"Valor Fixo (R$)", "Percentual (%)"};
            JComboBox<String> cbTipo = new JComboBox<>(tipos);
            JTextField txtCod = new JTextField();
            JTextField txtVal = new JTextField();
            JTextField txtDias = new JTextField("30");

            JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
            form.add(new JLabel("Tipo:")); form.add(cbTipo);
            form.add(new JLabel("Código:")); form.add(txtCod);
            form.add(new JLabel("Valor / %:")); form.add(txtVal);
            form.add(new JLabel("Válido por (dias):")); form.add(txtDias);

            if (JOptionPane.showConfirmDialog(this, form, "Novo Cupom", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    double valor = Double.parseDouble(txtVal.getText().replace(",", "."));
                    int dias = Integer.parseInt(txtDias.getText().trim());
                    LocalDateTime validade = LocalDateTime.now().plusDays(dias);
                    Cupom cupom = (cbTipo.getSelectedIndex() == 0)
                            ? new CupomValorFixo(txtCod.getText(), validade, valor)
                            : new CupomPercentual(txtCod.getText(), validade, valor);
                    restaurante.adicionarCupom(cupom);
                    sistema.salvarTudo();
                    atualizarTela();
                } catch (NumberFormatException ex) {
                    frame.exibirErro(new Exception("Valores numéricos inválidos."));
                } catch (RUFoodException ex) {
                    frame.exibirErro(ex);
                }
            }
        });

        panel.add(new JScrollPane(listCupons), BorderLayout.CENTER);
        panel.add(btnNovoCupom, BorderLayout.SOUTH);
        return panel;
    }

    private void carregarItensSecao(Secao s) {
        modelItens.clear();
        if (s == null) return;
        for (Item it : s.getItens()) {
            modelItens.addElement(it);
        }
    }

    public void atualizarTela() {
        lblMedia.setText("Média: " + String.format("%.1f", restaurante.getMediaAvaliacoes()) + " | ");

        modelPedidos.clear();
        try {
            for (Pedido p : sistema.listarPedidos(restaurante)) {
                modelPedidos.addElement(p);
            }
        } catch (RUFoodException ignored) {}

        modelSecoes.clear();
        for (Secao s : restaurante.getSecoes()) {
            modelSecoes.addElement(s);
        }

        modelCupons.clear();
        for (Cupom c : restaurante.getCupons()) {
            modelCupons.addElement(c);
        }
    }
}