package com.ulix11.cyberinsight_explorer.controller;

import com.ulix11.cyberinsight_explorer.dto.AtaqueFiltroDto;
import com.ulix11.cyberinsight_explorer.dto.AtaqueRequestDto;
import com.ulix11.cyberinsight_explorer.dto.AtaqueResponseDto;
import com.ulix11.cyberinsight_explorer.dto.EstatisticaAtaqueDto;
import com.ulix11.cyberinsight_explorer.dto.PaginaResponseDto;
import com.ulix11.cyberinsight_explorer.service.AtaqueService;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Endpoints REST para consulta paginada, filtros, estatísticas e CRUD com exclusão lógica.
 */
@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {

    private final AtaqueService ataqueService;

    public AtaqueController(AtaqueService ataqueService) {
        this.ataqueService = ataqueService;
    }

    @GetMapping
    public PaginaResponseDto<AtaqueResponseDto> listar(
            @ModelAttribute AtaqueFiltroDto filtro,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @SortDefault(sort = "id", direction = Sort.Direction.ASC) Sort sort) {
        return PaginaResponseDto.from(ataqueService.listar(filtro, page, size, sort));
    }

    @GetMapping("/{id}")
    public AtaqueResponseDto buscarPorId(@PathVariable Long id) {
        return ataqueService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<AtaqueResponseDto> criar(@RequestBody AtaqueRequestDto dto) {
        AtaqueResponseDto criado = ataqueService.criar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public AtaqueResponseDto atualizar(
            @PathVariable Long id, @RequestBody AtaqueRequestDto dto) {
        return ataqueService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        ataqueService.excluirLogicamente(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/estatisticas")
    public List<EstatisticaAtaqueDto> estatisticas() {
        return ataqueService.buscarEstatisticas();
    }
}
