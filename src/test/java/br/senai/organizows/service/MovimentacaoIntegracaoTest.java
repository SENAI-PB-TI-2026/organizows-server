package br.senai.organizows.service;

import br.senai.organizows.OrganizowsApplication;
import br.senai.organizows.controller.MovimentacaoController;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import br.senai.organizows.enums.CategoriaMaterial;
import br.senai.organizows.model.Localizacao;
import br.senai.organizows.model.Material;
import br.senai.organizows.repository.LocalizacaoRepository;
import br.senai.organizows.repository.MaterialRepository;
import br.senai.organizows.repository.MovimentacaoRepository;
import org.junit.jupiter.api.*;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static br.senai.organizows.model.TipoMovimentacao.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MovimentacaoIntegracaoTest {

    private ConfigurableApplicationContext contexto;
    private MaterialService service;
    private MaterialRepository materiais;
    private MovimentacaoRepository movimentos;
    private Localizacao sala;

    @BeforeAll
    void iniciarBancoIsolado() {
        contexto = new SpringApplicationBuilder(OrganizowsApplication.class)
                .web(WebApplicationType.NONE)
                .run("--spring.profiles.active=h2", "--spring.datasource.url=jdbc:h2:mem:movimentos",
                        "--spring.jpa.show-sql=false");
        service = contexto.getBean(MaterialService.class);
        materiais = contexto.getBean(MaterialRepository.class);
        movimentos = contexto.getBean(MovimentacaoRepository.class);
        sala = contexto.getBean(LocalizacaoRepository.class)
                .save(Localizacao.builder().codigo("S1").nome("Sala").build());
    }

    @AfterAll
    void encerrarBanco() {
        if (contexto != null) {
            contexto.close();
        }
    }

    private Long cadastrar(String codigo) {
        Material item = Material.builder().codigo(codigo).nome(codigo).descricao("Teste")
                .grupo("Hardware").categoria(CategoriaMaterial.HARDWARE).localizacao(sala).build();
        return materiais.save(item).getId();
    }

    @Test
    void gravaSaldoESeparaHistoricoPorMaterial() {
        Long id = cadastrar("A");
        Long outro = cadastrar("B");
        service.registrarMovimentacao(id, ENTRADA, 20);
        service.registrarMovimentacao(outro, ENTRADA, 7);
        service.registrarMovimentacao(id, SAIDA, 10);

        assertEquals(10, materiais.findById(id).orElseThrow().getQuantidadeDisponivel());
        var historico = movimentos.findByMaterialIdOrderByDataHoraDesc(id);
        assertEquals(2, historico.size());
        for (var registro : historico) {
            var salvo = movimentos.findById(registro.getId()).orElseThrow();
            assertEquals(id, salvo.getMaterial().getId());
            assertNotNull(salvo.getDataHora());
            assertEquals(salvo.getTipo() == ENTRADA ? 20 : 10, salvo.getQuantidade().intValueExact());
        }
    }

    @Test
    void apiRegistraBaixaComOperadorDoServidor() throws Exception {
        Long id = cadastrar("D");
        service.registrarMovimentacao(id, ENTRADA, 20);
        var mvc = MockMvcBuilders.standaloneSetup(new MovimentacaoController(service)).build();

        var resposta = mvc.perform(post("/api/v1/materiais/{id}/movimentacoes", id)
                .contentType("application/json")
                .content("""
                        {"tipo":"BAIXA","quantidade":10}
                        """)).andReturn().getResponse();

        assertEquals(201, resposta.getStatus());
        assertEquals(10, materiais.findById(id).orElseThrow().getQuantidadeDisponivel());
        var baixa = movimentos.findByMaterialIdOrderByDataHoraDesc(id).stream()
                .filter(registro -> registro.getTipo() == BAIXA).findFirst().orElseThrow();
        assertEquals("operador-teste", baixa.getAtor());
    }

    @Test
    void falhaAoInserirHistoricoDesfazSaldo() {
        Long id = cadastrar("C");
        JdbcTemplate banco = contexto.getBean(JdbcTemplate.class);
        banco.execute("ALTER TABLE movimentacao ADD CONSTRAINT falha_teste CHECK (quantidade <> 13)");
        try {
            assertThrows(DataIntegrityViolationException.class,
                    () -> service.registrarMovimentacao(id, ENTRADA, 13));
            assertEquals(0, materiais.findById(id).orElseThrow().getQuantidadeDisponivel());
            assertTrue(movimentos.findByMaterialIdOrderByDataHoraDesc(id).isEmpty());
        } finally {
            banco.execute("ALTER TABLE movimentacao DROP CONSTRAINT falha_teste");
        }
    }
}
