package henrryzinho.com.br.controle_financeiro.service;

import henrryzinho.com.br.controle_financeiro.dto.LancamentoRequestDTO;
import henrryzinho.com.br.controle_financeiro.dto.LancamentoResponseDTO;
import henrryzinho.com.br.controle_financeiro.exception.CategoriaNaoEncontradaException;
import henrryzinho.com.br.controle_financeiro.model.Categoria;
import henrryzinho.com.br.controle_financeiro.model.Lancamento;
import henrryzinho.com.br.controle_financeiro.model.TipoLancamento;
import henrryzinho.com.br.controle_financeiro.repository.CategoriaRepository;
import henrryzinho.com.br.controle_financeiro.repository.LancamentoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LancamentoServiceTest {
    @Mock
    private LancamentoRepository lancamentoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;


    @InjectMocks
    private LancamentoService lancamentoService;

    @Test
    void deveCadastrarLancamentoComSucesso() {
        Long categoriaId = 1L;
        Categoria alimento = new Categoria("Alimentação");
        ReflectionTestUtils.setField(alimento, "id", categoriaId);
        LancamentoRequestDTO dto = new LancamentoRequestDTO("Compra no mercado", new BigDecimal("150.00"), LocalDate.of(2026, 11, 14), TipoLancamento.DESPESA, categoriaId);

        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.of(alimento));

        Lancamento lancamentoSalvo = new Lancamento(dto.descricao(), dto.valor(), dto.data(), dto.tipo(), alimento);
        ReflectionTestUtils.setField(lancamentoSalvo, "id", 10L);

        when(lancamentoRepository.save(any(Lancamento.class))).thenReturn(lancamentoSalvo);

        //Act
        LancamentoResponseDTO resposta = lancamentoService.cadastrar(dto);

        //Assert
        assertEquals(10L, resposta.id());
        assertEquals(dto.descricao(), resposta.descricao());
        assertEquals(dto.valor(), resposta.valor());
        assertEquals(dto.data(), resposta.data());
        assertEquals(dto.tipo(), resposta.tipo());
        assertEquals(categoriaId, resposta.categoria().id());
        assertEquals(alimento.getNome(), resposta.categoria().nome());

        verify(categoriaRepository).findById(categoriaId);
        verify(lancamentoRepository).save(any(Lancamento.class));
    }

    @Test
    void deveLancarExcecaoAoCadastrarComCategoriaInexistente() {
        Long categoriaId = 1L;
        LancamentoRequestDTO dto = new LancamentoRequestDTO("Transporte", new BigDecimal("200.00"), LocalDate.of(2026, 11, 18), TipoLancamento.DESPESA, categoriaId);
        when(categoriaRepository.findById(categoriaId)).thenReturn(Optional.empty());

        assertThrows(CategoriaNaoEncontradaException.class, () -> lancamentoService.cadastrar(dto));
        verify(lancamentoRepository, never()).save(any(Lancamento.class));
    }

    @Test
    void deveListarLancamentosComSucesso() {
        Categoria viagem = new Categoria("Viagem");
        Lancamento passagemRecife = new Lancamento("Passagem para recife", new BigDecimal("300.00"), LocalDate.of(2026, 11, 30), TipoLancamento.DESPESA, viagem);
        Lancamento passagemSalvador = new Lancamento("Passagem para Salvador", new BigDecimal("600.00"), LocalDate.of(2027, 02, 10), TipoLancamento.DESPESA, viagem);
        ReflectionTestUtils.setField(viagem, "id", 1L);
        ReflectionTestUtils.setField(passagemRecife, "id", 1L);
        ReflectionTestUtils.setField(passagemSalvador, "id", 10L);
        when(lancamentoRepository.findAll())
                .thenReturn(List.of(passagemRecife, passagemSalvador));

        List<LancamentoResponseDTO> resposta = lancamentoService.listar();

        assertEquals(2, resposta.size());
        assertEquals(passagemRecife.getDescricao(), resposta.get(0).descricao());
        assertEquals(passagemSalvador.getDescricao(), resposta.get(1).descricao());

        assertEquals(1L, resposta.get(0).categoria().id());
        assertEquals(viagem.getNome(), resposta.get(0).categoria().nome());
        assertEquals(viagem.getId(), resposta.get(1).categoria().id());
        assertEquals(viagem.getNome(), resposta.get(1).categoria().nome());

        verify(lancamentoRepository).findAll();
    }

}
