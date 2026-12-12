package com.sacco;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

// Reads application-prod.properties directly. Starting the app under the prod
// profile needs a real database, so this guards the file's content instead.
class ProdProfileConfigTest {

    @Test
    void apiDocsAndSwaggerUiAreDisabledInProd() throws IOException {
        Properties prod =
                PropertiesLoaderUtils.loadProperties(
                        new ClassPathResource("application-prod.properties"));

        assertThat(prod.getProperty("springdoc.api-docs.enabled")).isEqualTo("false");
        assertThat(prod.getProperty("springdoc.swagger-ui.enabled")).isEqualTo("false");
    }
}
