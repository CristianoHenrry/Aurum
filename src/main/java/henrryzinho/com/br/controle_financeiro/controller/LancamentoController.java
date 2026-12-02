package henrryzinho.com.br.controle_financeiro.controller;

import henrryzinho.com.br.controle_financeiro.dto.LancamentoRequestDTO;
import henrryzinho.com.br.controle_financeiro.dto.LancamentoResponseDTO;
import henrryzinho.com.br.controle_financeiro.service.LancamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/lancamentos")
public class LancamentoController {
    private final LancamentoService lancamentoService;

    public LancamentoController(LancamentoService lancamentoService) {
        this.lancamentoService = lancamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LancamentoResponseDTO cadastrar(@RequestBody @Valid LancamentoRequestDTO dto) {
        return lancamentoService.cadastrar(dto);
    }

    @GetMapping
    public List<LancamentoResponseDTO> listar() {
        return lancamentoService.listar();
    }

}
