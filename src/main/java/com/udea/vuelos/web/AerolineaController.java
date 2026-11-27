package com.udea.vuelos.web;

import com.udea.vuelos.dto.AerolineaDto;
import com.udea.vuelos.dto.AerolineaRequest;
import com.udea.vuelos.dto.ErrorRespuesta;
import com.udea.vuelos.dto.PaginaAerolineas;
import com.udea.vuelos.service.AerolineaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/aerolineas")
@Tag(name = "Aerolíneas", description = "Aerolíneas que operan en el aeropuerto")
public class AerolineaController {

    private final AerolineaService servicio;
    private final PagedResourcesAssembler<AerolineaDto> paginador;

    public AerolineaController(AerolineaService servicio, PagedResourcesAssembler<AerolineaDto> paginador) {
        this.servicio = servicio;
        this.paginador = paginador;
    }

    @GetMapping
    @Operation(summary = "Listar aerolíneas (paginado)")
    @ApiResponse(responseCode = "200", description = "Página de aerolíneas (HAL)")
    public ResponseEntity<PagedModel<EntityModel<AerolineaDto>>> listar(
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        ApiVersion.resolver(version);
        PaginaAerolineas pagina = servicio.listar(pageable);
        var page = new PageImpl<>(pagina.contenido(),
                PageRequest.of(pagina.pagina(), pagina.tamano(), pageable.getSort()), pagina.totalElementos());
        return ResponseEntity.ok(paginador.toModel(page, this::representar));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una aerolínea por id")
    @ApiResponse(responseCode = "200", description = "Aerolínea encontrada")
    @ApiResponse(responseCode = "404", description = "No existe la aerolínea",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ResponseEntity<EntityModel<AerolineaDto>> obtener(
            @PathVariable Long id,
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version) {
        ApiVersion.resolver(version);
        return ResponseEntity.ok(representar(servicio.obtener(id)));
    }

    @PostMapping
    @Operation(summary = "Registrar una aerolínea")
    @ApiResponse(responseCode = "201", description = "Aerolínea creada; header Location apunta al recurso")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Código IATA repetido",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ResponseEntity<EntityModel<AerolineaDto>> crear(
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version,
            @Valid @RequestBody AerolineaRequest solicitud) {
        ApiVersion.resolver(version);
        EntityModel<AerolineaDto> modelo = representar(servicio.crear(solicitud));
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    private EntityModel<AerolineaDto> representar(AerolineaDto dto) {
        return EntityModel.of(dto,
                linkTo(methodOn(AerolineaController.class).obtener(dto.id(), null)).withSelfRel(),
                Link.of(linkTo(VueloController.class).toUriComponentsBuilder()
                        .queryParam("aerolinea", dto.codigoIata()).toUriString(), "vuelos"),
                linkTo(AerolineaController.class).withRel("aerolineas"));
    }
}
