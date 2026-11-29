package br.com.oullin.oullin_delivery.config;

import br.com.oullin.oullin_delivery.model.Endereco;
import br.com.oullin.oullin_delivery.model.Entregador;
import br.com.oullin.oullin_delivery.model.Ingrediente;
import br.com.oullin.oullin_delivery.model.Pagamento;
import br.com.oullin.oullin_delivery.model.Pedido;
import br.com.oullin.oullin_delivery.model.PedidoPratos;
import br.com.oullin.oullin_delivery.model.PerfilAlimentar;
import br.com.oullin.oullin_delivery.model.Pratos;
import br.com.oullin.oullin_delivery.model.PreferenciaAlimentar;
import br.com.oullin.oullin_delivery.model.Restaurantes;
import br.com.oullin.oullin_delivery.model.RestricaoAlimentar;
import br.com.oullin.oullin_delivery.model.Usuario;
import br.com.oullin.oullin_delivery.model.Utensilios;
import br.com.oullin.oullin_delivery.repository.EnderecoRepository;
import br.com.oullin.oullin_delivery.repository.EntregadorRepository;
import br.com.oullin.oullin_delivery.repository.IngredienteRepository;
import br.com.oullin.oullin_delivery.repository.PagamentoRepository;
import br.com.oullin.oullin_delivery.repository.PedidoPratosRepository;
import br.com.oullin.oullin_delivery.repository.PedidoRepository;
import br.com.oullin.oullin_delivery.repository.PerfilAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.PratosRepository;
import br.com.oullin.oullin_delivery.repository.PreferenciaAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.RestauranteRepository;
import br.com.oullin.oullin_delivery.repository.RestricaoAlimentarRepository;
import br.com.oullin.oullin_delivery.repository.UsuarioRepository;
import br.com.oullin.oullin_delivery.repository.UtensiliosRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Component
@Profile("!prod")
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final RestauranteRepository restauranteRepository;
    private final EnderecoRepository enderecoRepository;
    private final IngredienteRepository ingredienteRepository;
    private final UtensiliosRepository utensiliosRepository;
    private final RestricaoAlimentarRepository restricaoAlimentarRepository;
    private final PreferenciaAlimentarRepository preferenciaAlimentarRepository;
    private final PerfilAlimentarRepository perfilAlimentarRepository;
    private final PratosRepository pratosRepository;
    private final EntregadorRepository entregadorRepository;
    private final PedidoRepository pedidoRepository;
    private final PedidoPratosRepository pedidoPratosRepository;
    private final PagamentoRepository pagamentoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      RestauranteRepository restauranteRepository,
                      EnderecoRepository enderecoRepository,
                      IngredienteRepository ingredienteRepository,
                      UtensiliosRepository utensiliosRepository,
                      RestricaoAlimentarRepository restricaoAlimentarRepository,
                      PreferenciaAlimentarRepository preferenciaAlimentarRepository,
                      PerfilAlimentarRepository perfilAlimentarRepository,
                      PratosRepository pratosRepository,
                      EntregadorRepository entregadorRepository,
                      PedidoRepository pedidoRepository,
                      PedidoPratosRepository pedidoPratosRepository,
                      PagamentoRepository pagamentoRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.restauranteRepository = restauranteRepository;
        this.enderecoRepository = enderecoRepository;
        this.ingredienteRepository = ingredienteRepository;
        this.utensiliosRepository = utensiliosRepository;
        this.restricaoAlimentarRepository = restricaoAlimentarRepository;
        this.preferenciaAlimentarRepository = preferenciaAlimentarRepository;
        this.perfilAlimentarRepository = perfilAlimentarRepository;
        this.pratosRepository = pratosRepository;
        this.entregadorRepository = entregadorRepository;
        this.pedidoRepository = pedidoRepository;
        this.pedidoPratosRepository = pedidoPratosRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        RestricaoAlimentar gluten = restricao("Glúten",
                RestricaoAlimentar.NivelSensibilidade.Severa_Anafixalia_Celiaca, true,
                "Contém glúten. Risco de contaminação cruzada na cozinha.");
        RestricaoAlimentar lactose = restricao("Lactose",
                RestricaoAlimentar.NivelSensibilidade.Intolerância_Moderada, false,
                "Contém lactose.");
        RestricaoAlimentar amendoim = restricao("Amendoim",
                RestricaoAlimentar.NivelSensibilidade.Severa_Anafixalia_Celiaca, true,
                "Contém amendoim. Alergia severa.");

        Usuario usuario = criarUsuarioSeNecessario(gluten, lactose);

        Restaurantes restaurante = criarRestauranteSeNecessario(gluten, lactose, amendoim);
        criarEntregadorSeNecessario();
        criarPedidoExemploSeNecessario(usuario, restaurante);
    }

    private Usuario criarUsuarioSeNecessario(RestricaoAlimentar... restricoes) {
        if (usuarioRepository.count() > 0) {
            return usuarioRepository.findByEmail("cliente@oullin.com").orElse(null);
        }

        Endereco endereco = endereco("01310100", "Av. Paulista", "1000", "Bela Vista",
                "São Paulo", "SP", "Apto 42", "Casa", -23.5614, -46.6559);

        Usuario usuario = new Usuario();
        usuario.setNome("Cliente");
        usuario.setSobrenome("Oullin");
        usuario.setEmail("cliente@oullin.com");
        usuario.setSenha(passwordEncoder.encode("123456"));
        usuario.setCpf("12345678901");
        usuario.setTelefone("11999999999");
        usuario.setDataNascimento(LocalDate.of(1995, 5, 20));
        usuario.setAtivo(true);
        usuario.setProvedorLogin(Usuario.ProvedorLogin.Local);
        usuario.setDataCadastroUsuario(LocalDateTime.now());
        usuario.getEnderecos().add(endereco);
        usuario.getRestricoesAlimentares().addAll(List.of(restricoes));
        usuario = usuarioRepository.save(usuario);

        PerfilAlimentar perfil = new PerfilAlimentar();
        perfil.setUsuario(usuario);
        perfil.setProcuraDia("Almoço");
        perfil.getPreferenciasAlimentares().add(preferencia("Vegetariano"));
        perfil.getPreferenciasAlimentares().add(preferencia("Comida caseira"));
        perfilAlimentarRepository.save(perfil);

        log.info("Seed: usuário de teste criado -> cliente@oullin.com / 123456");
        return usuario;
    }

    private Restaurantes criarRestauranteSeNecessario(RestricaoAlimentar gluten,
                                                      RestricaoAlimentar lactose,
                                                      RestricaoAlimentar amendoim) {
        if (restauranteRepository.count() > 0) {
            return restauranteRepository.findByCnpj("12345678000199").orElse(null);
        }

        Endereco endereco = endereco("01310100", "Av. Paulista", "1000", "Bela Vista",
                "São Paulo", "SP", "Loja 1", "Oullin Burger", -23.5614, -46.6559);

        Restaurantes restaurante = new Restaurantes();
        restaurante.setCnpj("12345678000199");
        restaurante.setNomeFantasia("Oullin Burger");
        restaurante.setRazaoSocial("Oullin Burger LTDA");
        restaurante.setMarca("Oullin");
        restaurante.setDataCadastroRestaurante(LocalDateTime.now());
        restaurante.setStatus(Restaurantes.StatusOperacionais.ABERTO);
        restaurante.setAtivo(true);
        restaurante.setAceiteTermos(true);
        restaurante.setVersaoTermos("1.0");
        restaurante.setTaxaComissaoPlataforma(new BigDecimal("12.00"));
        restaurante.setTaxaEntrega(new BigDecimal("5.90"));
        restaurante.setTempoEntregaMinuto(35);
        restaurante.setPedidoMinimo(new BigDecimal("20.00"));
        restaurante.setAvaliacaoMedia(new BigDecimal("4.80"));
        restaurante.setTotalAvaliacoes(128);
        restaurante.setEndereco(endereco);
        restaurante = restauranteRepository.save(restaurante);

        Ingrediente pao = ingrediente("Pão");
        Ingrediente carne = ingrediente("Carne bovina");
        Ingrediente queijo = ingrediente("Queijo");
        Ingrediente alface = ingrediente("Alface");
        Ingrediente tomate = ingrediente("Tomate");
        Ingrediente cebola = ingrediente("Cebola");
        Ingrediente batata = ingrediente("Batata");
        Ingrediente leite = ingrediente("Leite");
        Ingrediente amendoimIngrediente = ingrediente("Amendoim");

        pao.getRestricoesAlimentares().add(gluten);
        queijo.getRestricoesAlimentares().add(lactose);
        leite.getRestricoesAlimentares().add(lactose);
        amendoimIngrediente.getRestricoesAlimentares().add(amendoim);
        ingredienteRepository.saveAll(List.of(pao, queijo, leite, amendoimIngrediente));

        Utensilios garfo = utensilio("Garfo");
        Utensilios faca = utensilio("Faca");
        Utensilios copo = utensilio("Copo");
        Utensilios colher = utensilio("Colher");

        prato(restaurante, "Cheeseburger Clássico", "32.90", "Hambúrguer", 20,
                List.of(pao, carne, queijo, alface, tomate), List.of(garfo, faca));

        prato(restaurante, "Veggie Burger", "29.90", "Hambúrguer", 18,
                List.of(pao, queijo, alface, tomate, cebola), List.of(garfo, faca));

        prato(restaurante, "Batata Frita", "15.90", "Acompanhamento", 12,
                List.of(batata), List.of(garfo));

        prato(restaurante, "Milkshake de Chocolate", "18.90", "Bebida", 8,
                List.of(leite), List.of(copo, colher));

        log.info("Seed: restaurante de exemplo criado -> Oullin Burger");
        return restaurante;
    }

    private void criarEntregadorSeNecessario() {
        if (entregadorRepository.count() > 0) {
            return;
        }

        Endereco endereco = endereco("04538133", "Av. Brigadeiro Faria Lima", "1500", "Itaim Bibi",
                "São Paulo", "SP", null, "Base", -23.5859, -46.6820);

        Entregador entregador = new Entregador();
        entregador.setNome("Carlos");
        entregador.setSobrenome("Silva");
        entregador.setCpf("98765432100");
        entregador.setDataNascimento(LocalDate.of(1990, 3, 12));
        entregador.setDataCadastro(LocalDateTime.now());
        entregador.setAtivo(true);
        entregador.setEndereco(endereco);
        entregadorRepository.save(entregador);

        log.info("Seed: entregador de exemplo criado -> Carlos Silva");
    }

    private void criarPedidoExemploSeNecessario(Usuario usuario, Restaurantes restaurante) {
        if (usuario == null || restaurante == null || pedidoRepository.count() > 0) {
            return;
        }

        Pratos prato = pratosRepository.findByRestaurante_IdRestaurante(restaurante.getIdRestaurante())
                .stream()
                .findFirst()
                .orElse(null);

        if (prato == null) {
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        BigDecimal subTotal = prato.getPreco();
        BigDecimal taxaEntrega = restaurante.getTaxaEntrega() == null
                ? BigDecimal.ZERO
                : restaurante.getTaxaEntrega();

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setRestaurante(restaurante);
        pedido.setEnderecoEntrega(usuario.getEnderecos().isEmpty() ? null : usuario.getEnderecos().get(0));
        pedido.setStatus(Pedido.StatusPedido.ENTREGUE);
        pedido.setSubTotal(subTotal);
        pedido.setValorEntrega(taxaEntrega);
        pedido.setValorDesconto(BigDecimal.ZERO);
        pedido.setValorTotal(subTotal.add(taxaEntrega));
        pedido.setCriadoEm(agora.minusDays(1));
        pedido.setPagamentoEm(agora.minusDays(1).plusMinutes(2));
        pedido.setPrevisaoEntrega(agora.minusDays(1).plusMinutes(35));
        pedido.setDespachoEm(agora.minusDays(1).plusMinutes(20));
        pedido.setEntregaEm(agora.minusDays(1).plusMinutes(32));
        pedido.setObservacao("Pedido de exemplo criado pelo seed");
        pedido = pedidoRepository.saveAndFlush(pedido);

        PedidoPratos item = new PedidoPratos();
        item.setIdPedido(pedido.getIdPedido());
        item.setIdPrato(prato.getIdPrato());
        item.setPedido(pedido);
        item.setPrato(prato);
        item.setQuantidade(1);
        item.setPrecoUnitario(prato.getPreco());
        pedidoPratosRepository.save(item);

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setUsuario(usuario);
        pagamento.setValorPago(pedido.getValorTotal());
        pagamento.setMetodo(Pagamento.MetodoPagamento.PIX);
        pagamento.setStatus(Pagamento.StatusPagamento.APROVADO);
        pagamento.setCodigoAutorizacao("SEED-0001");
        pagamento.setTransacaoGatewayId(UUID.randomUUID().toString());
        pagamento.setMensagemRetorno("Pagamento de exemplo aprovado");
        pagamentoRepository.save(pagamento);

        log.info("Seed: pedido de exemplo #{} criado", pedido.getIdPedido());
    }

    private Endereco endereco(String cep, String logradouro, String numero, String bairro,
                              String cidade, String estado, String complementos, String apelido,
                              Double latitude, Double longitude) {
        return enderecoRepository.findFirstByCepAndNumero(cep, numero)
                .orElseGet(() -> {
                    Endereco endereco = new Endereco();
                    endereco.setCep(cep);
                    endereco.setLogradouro(logradouro);
                    endereco.setNumero(numero);
                    endereco.setBairro(bairro);
                    endereco.setCidade(cidade);
                    endereco.setEstado(estado);
                    endereco.setComplementos(complementos);
                    endereco.setApelido(apelido);
                    endereco.setLatitude(latitude);
                    endereco.setLongitude(longitude);
                    return enderecoRepository.save(endereco);
                });
    }

    private Ingrediente ingrediente(String nome) {
        return ingredienteRepository.findByNomeIgnoreCase(nome)
                .orElseGet(() -> {
                    Ingrediente ingrediente = new Ingrediente();
                    ingrediente.setNome(nome);
                    return ingredienteRepository.save(ingrediente);
                });
    }

    private Utensilios utensilio(String nome) {
        return utensiliosRepository.findByNomeIgnoreCase(nome)
                .orElseGet(() -> {
                    Utensilios utensilio = new Utensilios();
                    utensilio.setNome(nome);
                    return utensiliosRepository.save(utensilio);
                });
    }

    private RestricaoAlimentar restricao(String nome,
                                         RestricaoAlimentar.NivelSensibilidade nivel,
                                         boolean contaminacaoCruzada,
                                         String descricao) {
        return restricaoAlimentarRepository.findByNomeIgnoreCase(nome)
                .orElseGet(() -> {
                    RestricaoAlimentar restricao = new RestricaoAlimentar();
                    restricao.setNome(nome);
                    restricao.setNivelSensibilidade(nivel);
                    restricao.setContaminacaoCruzada(contaminacaoCruzada);
                    restricao.setDescricao(descricao);
                    return restricaoAlimentarRepository.save(restricao);
                });
    }

    private PreferenciaAlimentar preferencia(String nome) {
        return preferenciaAlimentarRepository.findByNomeIgnoreCase(nome)
                .orElseGet(() -> {
                    PreferenciaAlimentar preferencia = new PreferenciaAlimentar();
                    preferencia.setNome(nome);
                    return preferenciaAlimentarRepository.save(preferencia);
                });
    }

    private void prato(Restaurantes restaurante,
                       String nome,
                       String preco,
                       String tipo,
                       int tempoPreparo,
                       List<Ingrediente> ingredientes,
                       List<Utensilios> utensilios) {
        Pratos prato = new Pratos();
        prato.setRestaurante(restaurante);
        prato.setNome(nome);
        prato.setPreco(new BigDecimal(preco));
        prato.setTipo(tipo);
        prato.setTempoMedioPreparoMinuto(tempoPreparo);
        prato.getIngredientes().addAll(ingredientes);
        prato.getUtensilios().addAll(utensilios);
        pratosRepository.save(prato);
    }
}
