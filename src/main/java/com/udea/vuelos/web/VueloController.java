package com.udea.vuelos.web;

import com.udea.vuelos.dto.ErrorRespuesta;
import com.udea.vuelos.dto.PaginaVuelos;
import com.udea.vuelos.dto.VueloDto;
import com.udea.vuelos.dto.VueloRequest;
import com.udea.vuelos.dto.VueloV1;
import com.udea.vuelos.dto.VueloV2;
import com.udea.vuelos.service.VueloService;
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
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/vuelos")
@Tag(name = "Vuelos", description = "Programación de vuelos del Aeropuerto Internacional María José Córdova (MJC)")
public class VueloController {

    private final VueloService servicio;
    private final PagedResourcesAssembler<VueloDto> paginador;

    public VueloController(VueloService servicio, PagedResourcesAssembler<VueloDto> paginador) {
        this.servicio = servicio;
        this.paginador = paginador;
    }

    @GetMapping
    @Operation(summary = "Buscar vuelos",
            description = "Filtra por numeroVuelo o por aerolinea (nombre o código IATA, sin distinguir mayúsculas). "
                    + "Sin filtros lista todos. Paginado con page, size y sort. v2 agrega duracionMinutos y la aerolínea anidada.")
    @ApiResponse(responseCode = "200", description = "Página de vuelos (HAL)")
    @ApiResponse(responseCode = "400", description = "Header de versión faltante o no soportado",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ResponseEntity<PagedModel<EntityModel<Object>>> buscar(
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version,
            @Parameter(description = "Número de vuelo, ej. TO1234") @RequestParam(required = false) String numeroVuelo,
            @Parameter(description = "Nombre o código IATA de la aerolínea, ej. Transoriente o TO") @RequestParam(required = false) String aerolinea,
            @ParameterObject @PageableDefault(size = 10, sort = "fechaHoraSalida") Pageable pageable) {

        int v = ApiVersion.resolver(version);
        PaginaVuelos pagina = servicio.buscar(limpiar(numeroVuelo), limpiar(aerolinea), pageable);
        var page = new PageImpl<>(pagina.contenido(),
                PageRequest.of(pagina.pagina(), pagina.tamano(), pageable.getSort()), pagina.totalElementos());
        return ResponseEntity.ok(paginador.toModel(page, dto -> representar(dto, v)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un vuelo por id")
    @ApiResponse(responseCode = "200", description = "Vuelo encontrado")
    @ApiResponse(responseCode = "404", description = "No existe el vuelo",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ResponseEntity<EntityModel<Object>> obtener(
            @PathVariable Long id,
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version) {
        int v = ApiVersion.resolver(version);
        return ResponseEntity.ok(representar(servicio.obtener(id), v));
    }

    @PostMapping
    @Operation(summary = "Programar un vuelo")
    @ApiResponse(responseCode = "201", description = "Vuelo creado; header Location apunta al recurso")
    @ApiResponse(responseCode = "400", description = "Datos inválidos",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "404", description = "Aerolínea inexistente",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    @ApiResponse(responseCode = "409", description = "Ya existe el mismo número de vuelo con la misma salida",
            content = @Content(schema = @Schema(implementation = ErrorRespuesta.class)))
    public ResponseEntity<EntityModel<Object>> crear(
            @Parameter(in = ParameterIn.HEADER, name = ApiVersion.HEADER, required = true, description = ApiVersion.DESCRIPCION,
                    schema = @Schema(type = "string", allowableValues = {"1", "2"}, defaultValue = "1"))
            @RequestHeader(name = ApiVersion.HEADER, required = false) String version,
            @Valid @RequestBody VueloRequest solicitud) {
        int v = ApiVersion.resolver(version);
        EntityModel<Object> modelo = representar(servicio.crear(solicitud), v);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    private EntityModel<Object> representar(VueloDto dto, int version) {
        Object cuerpo = version == 2 ? VueloV2.desde(dto) : VueloV1.desde(dto);
        return EntityModel.of(cuerpo,
                linkTo(methodOn(VueloController.class).obtener(dto.id(), null)).withSelfRel(),
                linkTo(methodOn(AerolineaController.class).obtener(dto.aerolinea().id(), null)).withRel("aerolinea"),
                linkTo(VueloController.class).withRel("vuelos"));
    }

    private static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
