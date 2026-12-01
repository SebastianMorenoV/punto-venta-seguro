package com.curso.pv.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConfiguracionControlador {

    private final ConfiguracionRepositorio repositorio;
    private final ConfiguracionConsultasInseguras consultas;

    public ConfiguracionControlador(ConfiguracionRepositorio repositorio,
                                    ConfiguracionConsultasInseguras consultas) {
        this.repositorio = repositorio;
        this.consultas = consultas;
    }

    // Mitigacion V-02: enmascara claves sensibles y solo accesible para ROL_ADMIN
    @GetMapping("/configuracion")
    public List<Map<String, Object>> listar() {
        return repositorio.findAll().stream().map(this::sanearConfiguracion).toList();
    }

    @GetMapping("/configuracion/categoria/{categoria}")
    public List<?> porCategoria(@PathVariable String categoria) {
        return consultas.porCategoria(categoria).stream()
                .map(obj -> obj instanceof Configuracion cfg ? sanearConfiguracion(cfg) : obj)
                .toList();
    }

    // Mitigacion V-02: elimina la exposicion de variables de entorno, credenciales de BD y configuracion secreta
    @GetMapping("/diagnostico")
    public Map<String, Object> diagnostico() {
        Map<String, Object> info = new HashMap<>();
        info.put("estado", "operativo");
        info.put("servicio", "punto-venta-backend");
        return info;
    }

    // Mitigacion V-02: bloquea el volcado de variables de entorno del servidor
    @GetMapping("/configuracion/variables")
    public ResponseEntity<Map<String, Object>> variables(@RequestParam(defaultValue = "todos") String filtro) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("error", "La lectura directa de variables de entorno esta deshabilitada por seguridad"));
    }

    private Map<String, Object> sanearConfiguracion(Configuracion cfg) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", cfg.getId());
        item.put("clave", cfg.getClave());
        item.put("categoria", cfg.getCategoria());
        String claveLower = cfg.getClave() != null ? cfg.getClave().toLowerCase(Locale.ROOT) : "";
        boolean esSensible = claveLower.contains("password")
                || claveLower.contains("secret")
                || claveLower.contains("key")
                || claveLower.contains("token");
        item.put("valor", esSensible ? "********" : cfg.getValor());
        return item;
    }
}
