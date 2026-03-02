package dev.maria.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.maria.model.CalculationConfig;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class CalculationConfigLoader {

    private CalculationConfig config;

    public CalculationConfigLoader() throws IOException {
        try (InputStream is = new ClassPathResource("calculator-config.json").getInputStream()) {
            ObjectMapper objectMapper = new ObjectMapper();
            this.config = objectMapper.readValue(is, CalculationConfig.class);
        }
    }

    public CalculationConfig getConfig() {
        return config;
    }

}
