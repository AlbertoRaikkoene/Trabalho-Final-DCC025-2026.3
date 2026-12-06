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
import Persistencia.Repositorio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Sistema {

    private final Map<String, Usuario> usuarios = new HashMap<String, Usuario>();
    private final List<Pedido> pedidos = new ArrayList<Pedido>();
    private final Repositorio<Usuario> repoUsuario;
    private final Repositorio<Pedido> repoPedido;

    public Sistema(Repositorio<Usuario> repoUsuario, Repositorio<Pedido> repoPedido) {
        this.repoUsuario = repoUsuario;
        this.repoPedido = repoPedido;
        carregarDados();
    }

    public void cadastrarUsuario(Usuario usuario) throws DadoInvalidoException {
        if (usuario == null){
            throw new DadoInvalidoException("Usuário é obrigatório");
        }
        if (usuarios.containsKey(usuario.getLogin())){
            throw new DadoInvalidoException("Já existe um usuário com este login");
        }
        usuarios.put(usuario.getLogin(), usuario);
    }

    public void removerUsuario(Usuario usuario) throws DadoInvalidoException, PedidoInvalidoException {
        if (usuario == null || !usuarios.containsKey(usuario.getLogin())) {
            throw new DadoInvalidoException("Usuário não encontrado");
        }
        for (Pedido pedido : pedidos) {
            if (!pedido.isFinalizado() && pertenceAo(pedido, usuario)) {
                throw new PedidoInvalidoException("Não é possível excluir a conta com pedidos em andamento");
            }
        }
        usuarios.remove(usuario.getLogin());
        salvarTudo();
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

    public List<Restaurante> listarRestaurantes(){
        List<Restaurante> resultado = new ArrayList<>();
        for (Usuario u: usuarios.values()){
            if(u instanceof Restaurante r){
                resultado.add(r);
            }
        }
        return resultado;
    }
    public List<Pedido> listarPedidosDisponiveisEntrega(){
        List<Pedido> disponiveis = new ArrayList<>();
        for (Pedido p: pedidos){
            if (p.getSituacao() == SituacaoPedido.EM_PREPARO && p.getEntrega() == null){
                disponiveis.add(p);
            }
        }
        return disponiveis;
    }
    public void salvarTudo(){
        if (repoUsuario != null){
            repoUsuario.salvar(new ArrayList<>(usuarios.values()));
        }
        if (repoPedido != null){
            repoPedido.salvar(new ArrayList<>(pedidos));
        }
    }
    private void carregarDados(){
        if (repoUsuario != null){
            for(Usuario u : repoUsuario.carregar()){
                usuarios.put(u.getLogin(), u);
                Usuario.atualizarContadorID(u.getID());
            }
        }
        if (repoPedido != null){
            pedidos.addAll(repoPedido.carregar());
        }
    }

}
