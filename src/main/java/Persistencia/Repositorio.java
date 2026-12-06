package Persistencia;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import java.util.List;

public interface Repositorio<T> {
    void salvar (List<T> itens);
    List<T> carregar();
}
