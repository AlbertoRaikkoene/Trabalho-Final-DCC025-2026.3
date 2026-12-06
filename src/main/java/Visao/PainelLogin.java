package Visao;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.DadoInvalidoException;
import Modelo.*;
import Sistema.Sistema;

import javax.swing.*;
import java.awt.*;

public class PainelLogin extends JPanel {

    private final Sistema sistema;
    private final TelaPrincipal frame;

    public PainelLogin(Sistema sistema, TelaPrincipal frame) {
        this.sistema = sistema;
        this.frame = frame;
        setLayout(new GridBagLayout());

        JPanel card = new JPanel(new GridLayout(0, 1, 8, 8));
        card.setBorder(BorderFactory.createTitledBorder("Acesso ao RUFood"));
        card.setPreferredSize(new Dimension(340, 260));

        JTextField txtLogin = new JTextField();
        JPasswordField txtSenha = new JPasswordField();
        JButton btnEntrar = new JButton("Entrar");
        JButton btnCadastrar = new JButton("Cadastrar Novo Usuário");

        card.add(new JLabel("Login:"));
        card.add(txtLogin);
        card.add(new JLabel("Senha:"));
        card.add(txtSenha);
        card.add(btnEntrar);
        card.add(btnCadastrar);

        add(card);

        btnEntrar.addActionListener(e -> {
            try {
                Usuario u = sistema.autenticar(txtLogin.getText(), new String(txtSenha.getPassword()));
                txtLogin.setText("");
                txtSenha.setText("");
                txtLogin.requestFocusInWindow();
                frame.abrirPainelUsuario(u);
            } catch (DadoInvalidoException ex) {
                frame.exibirErro(ex);
                txtLogin.requestFocusInWindow();
            }
        });

        btnCadastrar.addActionListener(e -> abrirDialogoCadastro());
        txtLogin.addActionListener(e -> txtSenha.requestFocusInWindow());
        txtSenha.addActionListener(e -> btnEntrar.doClick());
    }

    private void abrirDialogoCadastro() {
        String[] tipos = {"Cliente", "Restaurante", "Motoboy"};
        JComboBox<String> cbTipo = new JComboBox<>(tipos);
        JTextField txtNome = new JTextField();
        JTextField txtLogin = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtSenha = new JPasswordField();
        JTextField txtDoc = new JTextField(); // CPF ou CNPJ
        JTextField txtDescEnd = new JTextField("Centro");
        JTextField txtX = new JTextField("0");
        JTextField txtY = new JTextField("0");
        JTextField txtTipoComida = new JTextField("Geral");
        JTextField txtHorario = new JTextField("08:00 - 22:00");
        JTextField txtLimite = new JTextField("10");

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Perfil:")); form.add(cbTipo);
        form.add(new JLabel("Nome:")); form.add(txtNome);
        form.add(new JLabel("Login:")); form.add(txtLogin);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Senha:")); form.add(txtSenha);
        form.add(new JLabel("CPF / CNPJ:")); form.add(txtDoc);
        form.add(new JLabel("Endereço (Desc):")); form.add(txtDescEnd);
        form.add(new JLabel("Coord X:")); form.add(txtX);
        form.add(new JLabel("Coord Y:")); form.add(txtY);
        form.add(new JLabel("Tipo Comida (Rest.):")); form.add(txtTipoComida);
        form.add(new JLabel("Horário (Rest.):")); form.add(txtHorario);
        form.add(new JLabel("Limite Pedidos (Rest.):")); form.add(txtLimite);

        int res = JOptionPane.showConfirmDialog(this, form, "Novo Cadastro", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String tipo = (String) cbTipo.getSelectedItem();
            String nome = txtNome.getText();
            String login = txtLogin.getText();
            String email = txtEmail.getText();
            String senha = new String(txtSenha.getPassword());
            String doc = txtDoc.getText();
            Endereco end = new Endereco(Integer.parseInt(txtX.getText().trim()),
                    Integer.parseInt(txtY.getText().trim()),
                    txtDescEnd.getText());

            Usuario novo;
            if ("Cliente".equals(tipo)) {
                novo = new Cliente(nome, login, email, senha, doc, end);
            } else if ("Restaurante".equals(tipo)) {
                novo = new Restaurante(nome, login, email, senha, doc, end,
                        txtTipoComida.getText(), txtHorario.getText(), true,
                        Integer.parseInt(txtLimite.getText().trim()));
            } else {
                novo = new Motoboy(nome, login, email, senha, doc);
            }

            sistema.cadastrarUsuario(novo);
            frame.exibirInfo("Usuário cadastrado com sucesso!");
        } catch (NumberFormatException ex) {
            frame.exibirErro(new DadoInvalidoException("Coordenadas e limite devem ser números inteiros."));
        } catch (DadoInvalidoException ex) {
            frame.exibirErro(ex);
        }
    }
}