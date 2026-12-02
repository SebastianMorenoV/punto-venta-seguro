package com.curso.pv.integracion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class IntegracionServicio {

    private static final Logger log = LoggerFactory.getLogger(IntegracionServicio.class);

    // Los destinos que llegan a RestTemplate son constantes, nunca URLs del usuario.
    private static final URI GITHUB_API_ROOT = URI.create("https://api.github.com/");
    private static final URI EXCHANGE_RATES_USD = URI.create("https://api.exchangerate-api.com/v4/latest/USD");

    private static final Set<String> ESQUEMAS_PERMITIDOS = Set.of("https");

    private final RestTemplate cliente = crearClienteSinRedirecciones();

    private RestTemplate crearClienteSinRedirecciones() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                connection.setInstanceFollowRedirects(false);
                super.prepareConnection(connection, httpMethod);
            }
        };
        return new RestTemplate(requestFactory);
    }

    public URI validarUrlPermitida(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL vacia o invalida");
        }

        URI uri;
        try {
            uri = URI.create(url.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Formato de URL invalido");
        }

        String esquema = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.ROOT) : "";
        if (!ESQUEMAS_PERMITIDOS.contains(esquema)) {
            throw new IllegalArgumentException("Solo se permite el esquema HTTPS");
        }

        if (uri.getUserInfo() != null) {
            throw new IllegalArgumentException("No se permiten credenciales embebidas en la URL");
        }

        int puerto = uri.getPort();
        if (puerto != -1 && puerto != 443) {
            throw new IllegalArgumentException("Solo se permite el puerto HTTPS estandar (443)");
        }

        if (uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw new IllegalArgumentException("No se permiten query strings ni fragmentos en el destino");
        }

        String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.ROOT) : "";
        String ruta = uri.getRawPath() != null ? uri.getRawPath() : "";
        URI destinoFijo = switch (host + ruta) {
            case "api.github.com", "api.github.com/" -> GITHUB_API_ROOT;
            case "api.exchangerate-api.com/v4/latest/USD" -> EXCHANGE_RATES_USD;
            default -> throw new IllegalArgumentException("Destino no autorizado por la lista blanca de integraciones");
        };

        validarIpNoInterna(host);
        return destinoFijo;
    }

    private void validarIpNoInterna(String host) {
        try {
            InetAddress[] direcciones = InetAddress.getAllByName(host);
            for (InetAddress ip : direcciones) {
                if (esIpInternaOReservada(ip)) {
                    throw new IllegalArgumentException("Bloqueado acceso a direccion IP interna o reservada");
                }
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException("No fue posible resolver el host externo de forma segura");
        }
    }

    static boolean esIpInternaOReservada(InetAddress ip) {
        if (ip.isAnyLocalAddress()
                || ip.isLoopbackAddress()
                || ip.isLinkLocalAddress()
                || ip.isSiteLocalAddress()
                || ip.isMulticastAddress()) {
            return true;
        }
        byte[] bytes = ip.getAddress();
        if (bytes.length == 4) {
            int b0 = bytes[0] & 0xFF;
            int b1 = bytes[1] & 0xFF;
            // 100.64.0.0/10 (CGNAT) y 169.254.0.0/16 (cloud metadata)
            if (b0 == 100 && (b1 >= 64 && b1 <= 127)) {
                return true;
            }
            if (b0 == 169 && b1 == 254) {
                return true;
            }
        }
        return false;
    }

    public Map<String, Object> consultarUrl(String url) {
        URI destinoSeguro = validarUrlPermitida(url);
        Map<String, Object> respuesta = new HashMap<>();

        try {
            String cuerpo = cliente.getForObject(destinoSeguro, String.class);
            respuesta.put("host", destinoSeguro.getHost());
            respuesta.put("estado", "OK");
            respuesta.put("longitud", cuerpo != null ? cuerpo.length() : 0);
        } catch (Exception error) {
            log.warn("No se pudo consultar la integracion externa autorizada");
            respuesta.put("host", destinoSeguro.getHost());
            respuesta.put("estado", "ERROR");
            respuesta.put("error", "Error al comunicarse con el servicio externo autorizado");
        }

        return respuesta;
    }

    public Map<String, Object> enviarPost(String url, Map<String, Object> cuerpo) {
        throw new IllegalArgumentException("Las integraciones POST externas estan deshabilitadas");
    }

    // Mitigacion V-04: deshabilitar el escaneo arbitrario de puertos internos
    public Map<String, Object> verificarHost(String host, Integer puerto) {
        throw new SecurityException("El escaneo de hosts y puertos internos esta deshabilitado por seguridad");
    }
}
