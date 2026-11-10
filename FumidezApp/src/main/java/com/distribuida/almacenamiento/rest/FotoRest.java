package com.distribuida.almacenamiento.rest;

import com.distribuida.almacenamiento.db.Foto;
import com.distribuida.almacenamiento.dto.FotoDto;
import com.distribuida.almacenamiento.dto.FotoResponseDto;
import com.distribuida.almacenamiento.repository.FotoRepository;
import com.fumidez.storage.StorageService;
import com.fumidez.storage.StoredObject;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping(path = "/almacenamiento")
@Transactional
@RequiredArgsConstructor
public class FotoRest {

    private final FotoRepository fotoRepository;
    private final StorageService storageService;

    @GetMapping(path = "/listar")
    public List<FotoResponseDto> listar() {
        return fotoRepository.findAll().stream().map(this::toDto).toList();
    }

    @GetMapping("/buscarInforme/{id}")
    public List<FotoResponseDto> findByIdInforme(@PathVariable Integer id) {
        return fotoRepository.findByIdInforme(id).stream().map(this::toDto).toList();
    }

    @PostMapping(path = "/guardar")
    public ResponseEntity<String> procesarFoto(@RequestParam(name = "foto") MultipartFile file) {
        String key = storageService.store("fotos", file);
        Foto foto = new Foto();
        foto.setNombre(file.getOriginalFilename());
        foto.setMimeType(file.getContentType());
        foto.setStorageKey(key);
        fotoRepository.save(foto);
        return ResponseEntity.status(HttpStatus.CREATED).body("Foto guardada");
    }

    @PostMapping(path = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> guardarFotos(@ModelAttribute FotoDto fotos) {

        if (fotos.getFotos() == null) {
            return ResponseEntity
                    .badRequest()
                    .body("No se recibieron fotos");
        }

        for (int i = 0; i < fotos.getFotos().size(); i++) {

            MultipartFile file = fotos.getFotos().get(i);

            String key = storageService.store(
                    "fotos/informe-" + fotos.getId(),
                    file
            );

            Foto foto = new Foto();
            foto.setNombre(file.getOriginalFilename());
            foto.setMimeType(file.getContentType());
            foto.setIdInforme(fotos.getId());
            foto.setStorageKey(key);

            String pieImagen = null;

            if (
                    fotos.getPiesImagen() != null &&
                            i < fotos.getPiesImagen().size()
            ) {
                pieImagen = fotos.getPiesImagen().get(i);

                if (pieImagen != null && pieImagen.isBlank()) {
                    pieImagen = null;
                }
            }

            foto.setPieImagen(pieImagen);

            fotoRepository.save(foto);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Fotos guardadas");
    }

    @GetMapping("/{id}/contenido")
    public ResponseEntity<?> contenido(@PathVariable Integer id) {

        Foto foto = fotoRepository.findById(id)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Foto no encontrada"
                        )
                );

        String mime =
                foto.getMimeType() == null
                        ? MediaType.APPLICATION_OCTET_STREAM_VALUE
                        : foto.getMimeType();


        if (
                foto.getStorageKey() != null
                        &&
                        !foto.getStorageKey().isBlank()
        ) {

            StoredObject stored =
                    storageService.load(
                            foto.getStorageKey(),
                            mime,
                            foto.getNombre()
                    );


            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(mime)
                    )
                    .contentLength(
                            stored.size()
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(foto.getNombre())
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    stored.inputStream()
                            )
                    );
        }


        // Compatibilidad con fotos históricas Base64
        if (
                foto.getFotoBase64() != null
                        &&
                        !foto.getFotoBase64().isBlank()
        ) {

            byte[] bytes =
                    Base64.getDecoder()
                            .decode(
                                    foto.getFotoBase64()
                            );


            return ResponseEntity.ok()
                    .contentType(
                            MediaType.parseMediaType(mime)
                    )
                    .contentLength(
                            bytes.length
                    )
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\""
                                    + safeName(foto.getNombre())
                                    + "\""
                    )
                    .body(
                            new InputStreamResource(
                                    new ByteArrayInputStream(bytes)
                            )
                    );
        }


        return ResponseEntity
                .notFound()
                .build();
    }
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> eliminar(
            @PathVariable Integer id
    ) {

        Foto foto =
                fotoRepository.findById(id)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "Foto no encontrada"
                                        )
                        );


        if (
                foto.getStorageKey() != null
                        &&
                        !foto.getStorageKey().isBlank()
        ) {

            storageService.delete(
                    foto.getStorageKey()
            );
        }


        fotoRepository.delete(foto);


        return ResponseEntity.ok(
                "Foto eliminada"
        );
    }
    private FotoResponseDto toDto(Foto foto) {
        return FotoResponseDto.builder()
                .id(foto.getId())
                .nombre(foto.getNombre())
                .idInforme(foto.getIdInforme())
                .mimeType(foto.getMimeType())
                .pieImagen(foto.getPieImagen())
                .contenidoUrl(
                        "/almacenamiento/" +
                                foto.getId() +
                                "/contenido"
                )
                .build();
    }
    private String safeName(String name) {
        return name == null ? "archivo" : name.replace("\"", "");
    }
}
