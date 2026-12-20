package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getProvider_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in larger suites
        factoryBean = null;
    }

    @Test
    void providerIsNullByDefault() {
        // Given: a newly constructed SSLContextFactoryBean (set up in @BeforeEach)
        // When: the provider getter is invoked without any prior configuration
        String provider = factoryBean.getProvider();
        // Then: the result must be null
        assertNull(provider, "Provider should be null when not configured");
    }

    @Test
    void setProviderThenGetProviderReturnsSameValue() {
        // Given: a specific provider name
        String expectedProvider = "MyCustomProvider";
        // When: we configure the bean and retrieve the value
        factoryBean.setProvider(expectedProvider);
        String actualProvider = factoryBean.getProvider();
        // Then: the getter must return exactly what was set
        assertEquals(expectedProvider, actualProvider, "Getter should return the provider that was set via setProvider");
    }
}
