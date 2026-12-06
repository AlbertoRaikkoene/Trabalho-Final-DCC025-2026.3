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
import Persistencia.RepositorioPedidoArquivo;
import Persistencia.RepositorioUsuarioArquivo;
import Sistema.Sistema;
import Visao.TelaPrincipal;

import javax.swing.*;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        RepositorioUsuarioArquivo repoUsuarios = new RepositorioUsuarioArquivo("usuarios.dat");
        RepositorioPedidoArquivo repoPedidos = new RepositorioPedidoArquivo("pedidos.dat");
        Sistema sistema = new Sistema(repoUsuarios, repoPedidos);

        inicializarDadosSeVazio(sistema);

        SwingUtilities.invokeLater(() -> {
            TelaPrincipal tela = new TelaPrincipal(sistema);
            tela.setVisible(true);
        });
    }

    private static void inicializarDadosSeVazio(Sistema sistema) {
        if (!sistema.listarRestaurantes().isEmpty()) {
            return; // Já existem dados salvos nos arquivos .dat
        }
        try {
            // 1. Cliente inicial (Login: cliente / Senha: 123)
            Cliente cliente = new Cliente(
                    "Caio Silva", "cliente", "caio@ufjf.br", "123",
                    "111.444.777-35", new Endereco(2, 3, "Rua São Pedro, 100")
            );
            cliente.addCredito(150.00);
            sistema.cadastrarUsuario(cliente);

            // 2. Restaurante inicial (Login: ru / Senha: 123)
            Restaurante restaurante = new Restaurante(
                    "Cantina do RU", "ru", "contato@cantinaru.br", "123",
                    "11.222.333/0001-81", new Endereco(5, 7, "Campus UFJF - ICE"),
                    "Brasileira", "08:00 - 22:00", true, 10
            );
            Secao pratos = new Secao("Pratos Principais");
            pratos.addItem(new Item("PF Executivo", "Arroz, feijão, bife e salada", 22.00, true, true));
            pratos.addItem(new Item("Strogonoff de Frango", "Acompanha arroz e batata palha", 25.00, true, false));

            Secao bebidas = new Secao("Bebidas");
            bebidas.addItem(new Item("Suco Natural 500ml", "Laranja ou Limão", 8.00, true, false));

            restaurante.adicionarSecao(pratos);
            restaurante.adicionarSecao(bebidas);
            restaurante.adicionarCupom(new CupomValorFixo("BEMVINDO10", LocalDateTime.now().plusDays(30), 10.00));
            restaurante.adicionarCupom(new CupomPercentual("UFJF15", LocalDateTime.now().plusDays(30), 15.0));
            sistema.cadastrarUsuario(restaurante);

            // 3. Motoboy inicial (Login: moto / Senha: 123)
            Motoboy motoboy = new Motoboy(
                    "Alberto Motos", "moto", "alberto@entregas.br", "123",
                    "529.982.247-25"
            );
            motoboy.setDisponivel(true);
            motoboy.definirPreferencias(5.0, 20);
            sistema.cadastrarUsuario(motoboy);

        } catch (DadoInvalidoException e) {
            JOptionPane.showMessageDialog(null, "Erro ao gerar dados iniciais: " + e.getMessage());
        }
    }
}