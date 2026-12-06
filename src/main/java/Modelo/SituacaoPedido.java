package Modelo;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
public enum SituacaoPedido {
    AGUARDANDO_ACEITE,
    EM_PREPARO,
    EM_ENTREGA,
    ENTREGUE,
    RECUSADO;

    public boolean podeIrPara(SituacaoPedido proxima){
        return switch (this) {
            case AGUARDANDO_ACEITE -> proxima == EM_PREPARO || proxima == RECUSADO;
            case EM_PREPARO -> proxima == EM_ENTREGA;
            case EM_ENTREGA -> proxima == ENTREGUE;
            case ENTREGUE, RECUSADO -> false;
        };
    }
}
