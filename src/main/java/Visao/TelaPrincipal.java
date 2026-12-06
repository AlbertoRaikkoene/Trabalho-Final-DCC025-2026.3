package Visao;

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