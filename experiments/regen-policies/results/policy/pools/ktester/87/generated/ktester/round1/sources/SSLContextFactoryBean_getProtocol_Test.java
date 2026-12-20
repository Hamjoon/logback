package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getProtocol_Test {

    private SSLContextFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    @Test
    void getProtocol_returnsDefaultWhenNotSet() {
        // Given: a newly created SSLContextFactoryBean with no protocol configured.
        // When:
        String protocol = factoryBean.getProtocol();
        // Then: the default protocol defined in SSL should be returned.
        assertEquals(SSL.DEFAULT_PROTOCOL, protocol, "Expected the default protocol when none is configured");
    }

    @Test
    void getProtocol_returnsConfiguredValueWhenSet() {
        // Given:
        String expectedProtocol = "TLSv1.2";
        factoryBean.setProtocol(expectedProtocol);
        // When:
        String actualProtocol = factoryBean.getProtocol();
        // Then:
        assertEquals(expectedProtocol, actualProtocol, "Expected the protocol that was explicitly set via setProtocol()");
    }

    /**
     * Scenario 3 – the protocol is set to an empty string.
     * Because the implementation only checks for {@code null}, an empty string
     * is considered a valid value and must be returned unchanged.
     */
    @Test
    void getProtocol_returnsEmptyStringWhenSetToEmpty() {
        // Given
        String expectedProtocol = "";
        factoryBean.setProtocol(expectedProtocol);
        // When
        String actualProtocol = factoryBean.getProtocol();
        // Then
        assertEquals(expectedProtocol, actualProtocol, "Expected the empty string to be returned when set via setProtocol()");
    }
}
