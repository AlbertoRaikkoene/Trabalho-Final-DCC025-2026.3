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

public class PainelMotoboy extends JPanel {

    private final Sistema sistema;
    private final TelaPrincipal frame;
    private final Motoboy motoboy;

    private final JCheckBox chkDisponivel = new JCheckBox("Disponível para Entregas");
    private final JLabel lblInfo = new JLabel();
    private final DefaultListModel<Pedido> modelDisponiveis = new DefaultListModel<>();
    private final DefaultListModel<Pedido> modelMinhasEntregas = new DefaultListModel<>();

    private final JList<Pedido> listDisponiveis = new JList<>(modelDisponiveis);
    private final JList<Pedido> listMinhasEntregas = new JList<>(modelMinhasEntregas);

    public PainelMotoboy(Sistema sistema, TelaPrincipal frame, Motoboy motoboy) {
        this.sistema = sistema;
        this.frame = frame;
        this.motoboy = motoboy;

        setLayout(new BorderLayout(8, 8));

        // Topo
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        chkDisponivel.setSelected(motoboy.isDisponivel());
        chkDisponivel.addActionListener(e -> {
            motoboy.setDisponivel(chkDisponivel.isSelected());
            sistema.salvarTudo();
        });

        JButton btnPrefs = new JButton("Preferências");
        btnPrefs.addActionListener(e -> abrirPreferencias());

        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> frame.mostrarLogin());

        topo.add(new JLabel("Motoboy: " + motoboy.getNome() + " | "));
        topo.add(lblInfo);
        topo.add(chkDisponivel);
        topo.add(btnPrefs);
        JButton btnConta = new JButton("Minha Conta");
        btnConta.addActionListener(e -> frame.abrirDialogoConta(motoboy));
        topo.add(btnConta);
        topo.add(btnSair);
        add(topo, BorderLayout.NORTH);

        // Centro dividido: Pedidos Prontos vs Minhas Entregas
        JPanel centro = new JPanel(new GridLayout(1, 2, 8, 8));

        // Esquerda: Disponíveis (EM_PREPARO)
        JPanel pDisp = new JPanel(new BorderLayout());
        pDisp.setBorder(BorderFactory.createTitledBorder("Pedidos Prontos para Coleta"));
        listDisponiveis.setCellRenderer((list, p, index, isSelected, cellHasFocus) -> {
            JLabel l = new JLabel("Pedido #" + p.getCodigo() + " - " + p.getRestaurante().getNome()
                    + " | Frete: R$" + String.format("%.2f", p.getValorFrete())
                    + " | Vol: " + p.calcularVolume());
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JPanel bDisp = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAtualizar = new JButton("Atualizar Listas");
        JButton btnAssumir = new JButton("Assumir Entrega");

        btnAtualizar.addActionListener(e -> atualizarTela());
        btnAssumir.addActionListener(e -> {
            Pedido p = listDisponiveis.getSelectedValue();
            if (p == null) return;
            try {
                motoboy.assumirEntrega(p);
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Entrega do Pedido #" + p.getCodigo() + " assumida!");
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        bDisp.add(btnAtualizar);
        bDisp.add(btnAssumir);
        pDisp.add(new JScrollPane(listDisponiveis), BorderLayout.CENTER);
        pDisp.add(bDisp, BorderLayout.SOUTH);

        // Direita: Minhas Entregas
        JPanel pMinhas = new JPanel(new BorderLayout());
        pMinhas.setBorder(BorderFactory.createTitledBorder("Minhas Entregas"));
        listMinhasEntregas.setCellRenderer((list, p, index, isSelected, cellHasFocus) -> {
            double gorjeta = (p.getEntrega() != null) ? p.getEntrega().getGorjeta() : 0.0;
            JLabel l = new JLabel("Pedido #" + p.getCodigo() + " -> " + p.getCliente().getNome()
                    + " | Status: " + p.getSituacao()
                    + " | Frete: R$" + String.format("%.2f", p.getValorFrete())
                    + (gorjeta > 0 ? " + Gorjeta: R$" + String.format("%.2f", gorjeta) : ""));
            if (isSelected) { l.setOpaque(true); l.setBackground(list.getSelectionBackground()); }
            return l;
        });

        JButton btnEncerrar = new JButton("Concluir Entrega (Código 4 dígitos)");
        btnEncerrar.addActionListener(e -> {
            Pedido p = listMinhasEntregas.getSelectedValue();
            if (p == null) return;
            String cod = JOptionPane.showInputDialog(this, "Informe o código de 4 dígitos do cliente:");
            if (cod == null) return;
            try {
                p.encerrarEntrega(cod);
                sistema.salvarTudo();
                atualizarTela();
                frame.exibirInfo("Entrega concluída com sucesso!");
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        });

        pMinhas.add(new JScrollPane(listMinhasEntregas), BorderLayout.CENTER);
        pMinhas.add(btnEncerrar, BorderLayout.SOUTH);

        centro.add(pDisp);
        centro.add(pMinhas);
        add(centro, BorderLayout.CENTER);

        atualizarTela();
    }

    private void abrirPreferencias() {
        JTextField txtFrete = new JTextField(String.valueOf(motoboy.getValorMinimoFrete()));
        JTextField txtVol = new JTextField(String.valueOf(motoboy.getVolumeMax()));
        JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
        form.add(new JLabel("Frete Mínimo (R$):")); form.add(txtFrete);
        form.add(new JLabel("Volume Máximo:")); form.add(txtVol);

        if (JOptionPane.showConfirmDialog(this, form, "Preferências de Entrega", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                double frete = Double.parseDouble(txtFrete.getText().replace(",", "."));
                int vol = Integer.parseInt(txtVol.getText().trim());
                motoboy.definirPreferencias(frete, vol);
                sistema.salvarTudo();
                frame.exibirInfo("Preferências atualizadas!");
            } catch (NumberFormatException ex) {
                frame.exibirErro(new Exception("Valores numéricos inválidos."));
            } catch (RUFoodException ex) {
                frame.exibirErro(ex);
            }
        }
    }

    public void atualizarTela() {
        lblInfo.setText("Nota: " + String.format("%.1f", motoboy.getMediaAvaliacoes())
                + " | Ganhos hoje: R$" + String.format("%.2f", motoboy.calcularGanhos(LocalDateTime.now())) + " | ");

        modelDisponiveis.clear();
        for (Pedido p : sistema.listarPedidosDisponiveisEntrega()) {
            modelDisponiveis.addElement(p);
        }

        modelMinhasEntregas.clear();
        try {
            for (Pedido p : sistema.listarPedidos(motoboy)) {
                modelMinhasEntregas.addElement(p);
            }
        } catch (RUFoodException ignored) {}
    }
}