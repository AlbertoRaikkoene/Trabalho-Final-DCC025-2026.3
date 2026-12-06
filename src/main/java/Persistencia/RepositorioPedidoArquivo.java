package Persistencia;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Modelo.Pedido;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioPedidoArquivo implements Repositorio<Pedido>{
    private final String caminhoArquivo;

    public RepositorioPedidoArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }

    public RepositorioPedidoArquivo() {
        this("pedidos.dat");
    }

    @Override
    public void salvar(List<Pedido> itens) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            oos.writeObject(new ArrayList<>(itens));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar pedidos no arquivo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pedido> carregar() {
        File arquivo = new File(caminhoArquivo);
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))) {
            return (List<Pedido>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Erro ao carregar pedidos do arquivo: " + e.getMessage(), e);
        }
    }
}
