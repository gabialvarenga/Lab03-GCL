package com.labGCL03.moeda_estudantil.controllers;

import com.labGCL03.moeda_estudantil.dto.AdvantageRequestDTO;
import com.labGCL03.moeda_estudantil.dto.AdvantageResponseDTO;
import com.labGCL03.moeda_estudantil.dto.AdvantageUpdateDTO;
import com.labGCL03.moeda_estudantil.entities.Advantage;
import com.labGCL03.moeda_estudantil.exception.ErrorResponse;
import com.labGCL03.moeda_estudantil.services.AdvantageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/advantages")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Vantagens", description = "API para gerenciamento de vantagens oferecidas pelas empresas parceiras")
public class AdvantageController {

    private final AdvantageService advantageService;

    /**
     * Converte uma lista de vantagens para DTOs, filtrando por disponibilidade.
     * 
     * @param advantages Lista de vantagens a ser convertida
     * @param showQuantity Se true, mostra quantidade disponível (para empresas)
     * @param filterAvailable Se true, filtra apenas vantagens disponíveis (para alunos)
     * @return Lista de DTOs convertidos e filtrados
     */
    private List<AdvantageResponseDTO> convertToResponseList(
            List<Advantage> advantages, 
            boolean showQuantity, 
            boolean filterAvailable) {
        return advantages.stream()
            .filter(adv -> !filterAvailable || adv.isAvailable())
            .map(adv -> new AdvantageResponseDTO(adv, true, showQuantity))
            .collect(Collectors.toList());
    }

    /**
     * Converte uma lista de vantagens para DTOs no formato para alunos.
     * Filtra apenas vantagens disponíveis e não mostra quantidade.
     * 
     * @param advantages Lista de vantagens a ser convertida
     * @return Lista de DTOs no formato para alunos
     */
    private List<AdvantageResponseDTO> convertToStudentResponseList(List<Advantage> advantages) {
        return convertToResponseList(advantages, false, true);
    }

    /**
     * Converte uma lista de vantagens para DTOs no formato para empresas.
     * Mostra todas as vantagens (incluindo esgotadas) com quantidade disponível.
     * 
     * @param advantages Lista de vantagens a ser convertida
     * @return Lista de DTOs no formato para empresas
     */
    private List<AdvantageResponseDTO> convertToCompanyResponseList(List<Advantage> advantages) {
        return convertToResponseList(advantages, true, false);
    }

    @Operation(
            summary = "Listar todas as vantagens",
            description = "Retorna uma lista com todas as vantagens cadastradas no sistema. Alunos podem acessar (sem ver quantidade disponível)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de vantagens retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "500", description = "Erro interno do servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @GetMapping
    public ResponseEntity<List<AdvantageResponseDTO>> getAllAdvantages() {
        List<Advantage> advantages = advantageService.findAll();
        List<AdvantageResponseDTO> response = convertToStudentResponseList(advantages);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Buscar vantagem por ID",
            description = "Retorna os dados de uma vantagem específica através do seu ID. Alunos podem acessar."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vantagem encontrada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Vantagem não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/{id}")
    public ResponseEntity<AdvantageResponseDTO> getAdvantageById(
            @Parameter(description = "ID da vantagem") @PathVariable Long id) {
        Advantage advantage = advantageService.findById(id);
        AdvantageResponseDTO response = new AdvantageResponseDTO(advantage);
        
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Listar vantagens de uma empresa",
            description = "Retorna todas as vantagens oferecidas por uma empresa específica. Se acessado pela própria empresa, mostra quantidade disponível."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de vantagens retornada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "404", description = "Empresa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<AdvantageResponseDTO>> getAdvantagesByCompany(
            @Parameter(description = "ID da empresa") @PathVariable Long companyId,
            @Parameter(description = "Se true, mostra quantidade disponível (apenas para empresas)") 
            @RequestParam(defaultValue = "false") boolean showQuantity) {
        List<Advantage> advantages = advantageService.findByCompanyId(companyId);
        // Se showQuantity=true (empresa), mostra todas; se false (aluno), apenas disponíveis
        List<AdvantageResponseDTO> response = showQuantity 
            ? convertToCompanyResponseList(advantages)
            : convertToStudentResponseList(advantages);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Buscar vantagens dentro do orçamento",
            description = "Retorna vantagens que custam até o valor especificado em moedas. Alunos podem acessar (apenas disponíveis)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de vantagens retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Valor inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/budget/{maxCost}")
    public ResponseEntity<List<AdvantageResponseDTO>> getAdvantagesWithinBudget(
            @Parameter(description = "Custo máximo em moedas", example = "100") 
            @PathVariable Integer maxCost) {
        List<Advantage> advantages = advantageService.findAdvantagesWithinBudget(maxCost);
        List<AdvantageResponseDTO> response = convertToStudentResponseList(advantages);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Buscar vantagens por nome",
            description = "Retorna vantagens que contém o texto especificado no nome. Alunos podem acessar (apenas disponíveis)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de vantagens retornada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Nome inválido",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @GetMapping("/search")
    public ResponseEntity<List<AdvantageResponseDTO>> searchAdvantagesByName(
            @Parameter(description = "Texto para busca no nome", example = "desconto") 
            @RequestParam String name) {
        List<Advantage> advantages = advantageService.searchByName(name);
        List<AdvantageResponseDTO> response = convertToStudentResponseList(advantages);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Criar nova vantagem",
            description = "Cadastra uma nova vantagem no sistema. Deve ser associada a uma empresa. Requer role COMPANY ou ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vantagem criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão (apenas COMPANY ou ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Empresa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @PostMapping
    public ResponseEntity<AdvantageResponseDTO> createAdvantage(
            @Parameter(description = "Dados da vantagem a ser criada")
            @Valid @RequestBody AdvantageRequestDTO dto) {
        Advantage advantage = advantageService.create(dto);
        // Empresa pode ver a quantidade disponível na resposta
        AdvantageResponseDTO response = new AdvantageResponseDTO(advantage, true, true);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Atualizar vantagem completamente",
            description = "Atualiza todos os dados de uma vantagem existente (PUT). Requer role COMPANY ou ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vantagem atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão (apenas COMPANY ou ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Vantagem não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @PutMapping("/{id}")
    public ResponseEntity<AdvantageResponseDTO> updateAdvantage(
            @Parameter(description = "ID da vantagem") @PathVariable Long id,
            @Parameter(description = "Dados atualizados da vantagem")
            @Valid @RequestBody AdvantageUpdateDTO dto) {
        
        Advantage advantage = advantageService.update(id, dto);
        // Empresa pode ver a quantidade disponível na resposta
        AdvantageResponseDTO response = new AdvantageResponseDTO(advantage, true, true);
        
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Atualizar vantagem parcialmente",
            description = "Atualiza apenas os campos fornecidos de uma vantagem existente (PATCH). Requer role COMPANY ou ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vantagem atualizada com sucesso"),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão (apenas COMPANY ou ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Vantagem não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{id}")
    public ResponseEntity<AdvantageResponseDTO> partialUpdateAdvantage(
            @Parameter(description = "ID da vantagem") @PathVariable Long id,
            @Parameter(description = "Campos a serem atualizados")
            @RequestBody AdvantageUpdateDTO dto) {
        
        Advantage advantage = advantageService.update(id, dto);
        AdvantageResponseDTO response = new AdvantageResponseDTO(advantage);
        
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Deletar vantagem",
            description = "Remove uma vantagem do sistema. Não é possível deletar vantagens que já foram resgatadas. Requer role COMPANY ou ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vantagem deletada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Não é possível deletar vantagem já resgatada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão (apenas COMPANY ou ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Vantagem não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdvantage(
            @Parameter(description = "ID da vantagem") 
            @PathVariable Long id) {
        advantageService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Reativar vantagem esgotada",
            description = "Adiciona mais cupons a uma vantagem que estava esgotada, reativando-a. Requer role COMPANY ou ADMIN."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vantagem reativada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Não autenticado"),
            @ApiResponse(responseCode = "403", description = "Sem permissão (apenas COMPANY ou ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Vantagem não encontrada",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer Authentication")
    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<AdvantageResponseDTO> reactivateAdvantage(
            @Parameter(description = "ID da vantagem") @PathVariable Long id,
            @Parameter(description = "Quantidade de cupons a adicionar", example = "10")
            @RequestParam Integer quantity) {
        
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        
        Advantage advantage = advantageService.reactivateAdvantage(id, quantity);
        AdvantageResponseDTO response = new AdvantageResponseDTO(advantage, true, true);
        
        return ResponseEntity.ok(response);
    }
}
