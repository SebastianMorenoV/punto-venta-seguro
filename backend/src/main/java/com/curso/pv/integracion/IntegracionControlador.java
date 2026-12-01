package com.curso.pv.integracion;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/integraciones")
public class IntegracionControlador {

    private final IntegracionServicio servicio;

    public IntegracionControlador(IntegracionServicio servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/consultar-url")
    public ResponseEntity<Map<String, Object>> consultar(@RequestParam String url) {
        try {
            return ResponseEntity.ok(servicio.consultarUrl(url));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("estado", "BLOQUEADO", "error", e.getMessage()));
        }
    }

    @PostMapping("/enviar")
    public ResponseEntity<Map<String, Object>> enviar(@RequestParam String url,
                                                      @RequestBody Map<String, Object> cuerpo) {
        try {
            return ResponseEntity.ok(servicio.enviarPost(url, cuerpo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("estado", "BLOQUEADO", "error", e.getMessage()));
        }
    }

    @GetMapping("/verificar-host")
    public ResponseEntity<Map<String, Object>> verificar(@RequestParam String host,
                                                         @RequestParam(defaultValue = "80") Integer puerto) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("estado", "BLOQUEADO",
                        "error", "La verificacion arbitraria de hosts y puertos esta deshabilitada"));
    }
}
