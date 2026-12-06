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

public class TelaPrincipal extends JFrame {

    private final Sistema sistema;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    private final PainelLogin painelLogin;
    private PainelCliente painelCliente;
    private PainelRestaurante painelRestaurante;
    private PainelMotoboy painelMotoboy;

    public TelaPrincipal(Sistema sistema) {
        this.sistema = sistema;

        setTitle("RUFood - Sistema de Delivery");
        setSize(900, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        painelLogin = new PainelLogin(sistema, this);
        container.add(painelLogin, "LOGIN");

        add(container);
        mostrarLogin();
    }

    public void abrirPainelUsuario(Usuario usuario) {
        if (usuario instanceof Cliente c) {
            painelCliente = new PainelCliente(sistema, this, c);
            container.add(painelCliente, "CLIENTE");
            cardLayout.show(container, "CLIENTE");
        } else if (usuario instanceof Restaurante r) {
            painelRestaurante = new PainelRestaurante(sistema, this, r);
            container.add(painelRestaurante, "RESTAURANTE");
            cardLayout.show(container, "RESTAURANTE");
        } else if (usuario instanceof Motoboy m) {
            painelMotoboy = new PainelMotoboy(sistema, this, m);
            container.add(painelMotoboy, "MOTOBOY");
            cardLayout.show(container, "MOTOBOY");
        }
    }

    public void abrirDialogoConta(Usuario usuario) {
        JTextField txtNome = new JTextField(usuario.getNome());
        JTextField txtEmail = new JTextField(usuario.getEmail());
        JPasswordField txtSenha = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 2, 4, 4));
        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("Nova senha:"));
        form.add(txtSenha);
        form.add(new JLabel("(vazio mantém a atual)"));
        form.add(new JLabel(""));

        Object[] opcoes = {"Salvar", "Excluir conta", "Cancelar"};
        int op = JOptionPane.showOptionDialog(this, form, "Minha Conta",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
        try {
            if (op == 0) {
                usuario.setNome(txtNome.getText());
                usuario.setEmail(txtEmail.getText());
                String novaSenha = new String(txtSenha.getPassword());
                if (!novaSenha.isEmpty()) usuario.setSenha(novaSenha);
                sistema.salvarTudo();
                exibirInfo("Dados atualizados!");
            } else if (op == 1) {
                int confirma = JOptionPane.showConfirmDialog(this,
                        "Excluir a conta permanentemente?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirma == JOptionPane.YES_OPTION) {
                    sistema.removerUsuario(usuario);
                    mostrarLogin();
                }
            }
        } catch (RUFoodException ex) {
            exibirErro(ex);
        }
    }

    public void mostrarLogin() {
        sistema.salvarTudo();
        cardLayout.show(container, "LOGIN");
    }

    public void exibirErro(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public void exibirInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "RUFood", JOptionPane.INFORMATION_MESSAGE);
    }
}