package Sistema;
/*
Nomes:
1. Alberto Raikkoene Briguenti de Sá
2. Caio Silva de Oliveira

Matrículas:
1. 202565122a
2. 202565132ab
 */
import Excecoes.DadoInvalidoException;
import Excecoes.PedidoInvalidoException;
import Excecoes.SaldoInsuficienteException;
import Modelo.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sistema {

    private final Map<String, Usuario> usuarios = new HashMap<String, Usuario>();
    private final List<Pedido> pedidos = new ArrayList<Pedido>();


    public void cadastrarUsuario(Usuario usuario) throws DadoInvalidoException {
        if (usuario == null){
            throw new DadoInvalidoException("Usuário é obrigatório");
        }
        if (usuarios.containsKey(usuario.getLogin())){
            throw new DadoInvalidoException("Já existe um usuário com este login");
        }
        usuarios.put(usuario.getLogin(), usuario);
    }

    public Usuario autenticar(String login, String senha) throws DadoInvalidoException {
        if (login == null || senha == null){
            throw new DadoInvalidoException("Login e senha são obrigatórios");
        }
        Usuario usuario = usuarios.get(login.trim());
        if (usuario == null || !senha.equals(usuario.getSenha())){
            throw new DadoInvalidoException("Login ou senha inválidos");
        }
        return usuario;
    }

    public Pedido realizarPedido(Cliente cliente, Restaurante restaurante,
                                 List<ItemPedido> itens, Cupom cupom)
            throws PedidoInvalidoException, SaldoInsuficienteException, DadoInvalidoException {
        Pedido pedido = new Pedido(proximoCodigoPedido(), cliente, restaurante, itens, cupom);
        pedido.confirmar();
        pedidos.add(pedido);
        return pedido;
    }

    public Pedido realizarPedido(Cliente cliente, Restaurante restaurante, List<ItemPedido> itens)
            throws PedidoInvalidoException, SaldoInsuficienteException, DadoInvalidoException {
        return realizarPedido(cliente, restaurante, itens, null);
    }

    public List<Pedido> listarPedidos(Usuario usuario) throws DadoInvalidoException {
        if (usuario == null){
            throw new DadoInvalidoException("Usuário é obrigatório");
        }
        List<Pedido> resultado = new ArrayList<Pedido>();
        for (Pedido pedido : pedidos){
            if (pertenceAo(pedido, usuario)){
                resultado.add(pedido);
            }
        }
        return resultado;
    }

    private int proximoCodigoPedido(){
        return pedidos.size()+1;
    }

    private boolean pertenceAo(Pedido pedido, Usuario usuario){
        if (usuario instanceof Cliente){
            return pedido.getCliente().getLogin().equals(usuario.getLogin());
        }
        if (usuario instanceof Restaurante){
            return pedido.getRestaurante().getLogin().equals(usuario.getLogin());
        }
        if (usuario instanceof Motoboy){
            Entrega entrega = pedido.getEntrega();
            return entrega != null && entrega.getMotoboy().getLogin().equals(usuario.getLogin());
        }
        return false;
    }
}
