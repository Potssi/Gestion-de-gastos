// persistencia/util/JsonUtil.java
package persistencia.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class JsonUtil {
    
    private static ObjectMapper objectMapper;
    
    static {
        objectMapper = new ObjectMapper();
        // Registrar módulo para manejar LocalDate y LocalDateTime
        objectMapper.registerModule(new JavaTimeModule());
        // Configurar para que no falle con propiedades desconocidas
        objectMapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }
    
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}