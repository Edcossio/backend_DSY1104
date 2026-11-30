package com.figuras.pos.controller;

import com.figuras.pos.dto.response.ApiResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")  // ← Sin /api
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Listado de categorías de figuras coleccionables (público)")
public class CategoriaController {

    @GetMapping
    @Operation(summary = "Listar categorías", description = "Catálogo fijo de categorías disponibles para productos")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lista de categorías",
            content = @Content(schema = @Schema(implementation = ApiResponseDTO.class)))
    })
    public ResponseEntity<ApiResponseDTO<List<String>>> listar() {
        List<String> categorias = List.of(
                "Pokemon", "Anime", "Vocaloid", "Hunter x Hunter",
                "Naruto", "One Piece", "Dragon Ball", "Jujutsu Kaisen",
                "Re:Zero", "Spy x Family", "Chainsaw Man", "Otros"
        );
        return ResponseEntity.ok(ApiResponseDTO.<List<String>>ok("Categorías", categorias));
    }
}