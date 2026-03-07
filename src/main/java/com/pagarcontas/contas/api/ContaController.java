package com.pagarcontas.contas.api;

import com.pagarcontas.contas.application.ContaService;
import com.pagarcontas.contas.api.dto.ContaRequestDTO;
import com.pagarcontas.contas.api.dto.ContaResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/contas")
@CrossOrigin(origins = "*")
public class ContaController {

    private final ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ContaResponseDTO> criar(@RequestBody ContaRequestDTO dto) {
        return ResponseEntity.ok(service.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContaResponseDTO> atualizar(@PathVariable Long id, @RequestBody ContaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PatchMapping("/{id}/pagar")
    public ResponseEntity<ContaResponseDTO> pagar(@PathVariable Long id) {
        return ResponseEntity.ok(service.pagarConta(id));
    }

    @GetMapping
    public ResponseEntity<Page<ContaResponseDTO>> listar(
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim,
            @RequestParam(required = false) String descricao,
            @PageableDefault(page = 0, size = 10, sort = "dataVencimento") Pageable pageable) {
        return ResponseEntity.ok(service.listar(inicio, fim, descricao, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContaResponseDTO> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/relatorio/total-pago")
    public ResponseEntity<BigDecimal> totalPago(
            @RequestParam LocalDate inicio,
            @RequestParam LocalDate fim) {
        return ResponseEntity.ok(service.totalPagoPorPeriodo(inicio, fim));
    }

    @PostMapping("/importar")
    public ResponseEntity<String> importar(@RequestParam("file") MultipartFile file) {
        try {
            service.importarCsv(file);
            return ResponseEntity.ok("Importacao realizada com sucesso!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro: " + e.getMessage());
        }
    }


}