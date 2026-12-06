package Persistencia;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Modelo.Usuario;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioUsuarioArquivo implements Repositorio<Usuario> {
    private final String caminhoArquivo;

    public RepositorioUsuarioArquivo(String caminhoArquivo) {
        this.caminhoArquivo = caminhoArquivo;
    }
    public RepositorioUsuarioArquivo(){
        this("usuario.dat");
    }

    @Override
    public void salvar(List<Usuario> itens){
        try (ObjectOutputStream oss = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))){
            oss.writeObject(new ArrayList<>(itens));
        } catch (IOException e ){
            throw new RuntimeException("Erro ao salvar usuário no arquivo: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Usuario> carregar() {
        File arquivo = new File(caminhoArquivo);
        if(!arquivo.exists()){
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(arquivo))){
            return (List<Usuario>) ois.readObject();
        }catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("Erro ao carregar usuário do arquivo: " + e.getMessage(), e);
        }
    }
}
