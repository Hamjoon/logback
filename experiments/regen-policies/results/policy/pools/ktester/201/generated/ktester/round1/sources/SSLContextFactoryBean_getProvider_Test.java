package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link SSLContextFactoryBean#getProvider()}.
 *
 * The {@code getProvider()} method simply returns the value of the
 * {@code provider} property that can be set via {@link SSLContextFactoryBean#setProvider(String)}.
 * These tests verify the default state (null) and that the value set through the
 * setter is correctly returned.
 */
@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getProvider_Test{

    private SSLContextFactoryBean factoryBean;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        factoryBean = new SSLContextFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factoryBean = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    void getProvider_returnsNullWhenNotSet() {
        // Given: a newly created factory bean with no provider configured.
        // When: we invoke getProvider().
        String provider = factoryBean.getProvider();

        // Then: the result should be null.
        assertNull(provider, "Provider should be null when not configured");
    }

    @Test
    void getProvider_returnsValueSetViaSetter() {
        // Given: a provider name we want to configure.
        String expectedProvider = "MyCustomProvider";

        // When: we set the provider and then retrieve it.
        factoryBean.setProvider(expectedProvider);
        String actualProvider = factoryBean.getProvider();

        // Then: the retrieved value should match what we set.
        assertEquals(expectedProvider, actualProvider,
                "Provider returned by getProvider() should match the value set via setProvider()");
    }

    @Test
    void getProvider_canBeResetToNull() {
        // Given: a provider is set and then cleared.
        factoryBean.setProvider("TempProvider");
        assertNotNull(factoryBean.getProvider(), "Provider should be non‑null after setting it");

        // When: we reset the provider to null.
        factoryBean.setProvider(null);
        String providerAfterReset = factoryBean.getProvider();

        // Then: the provider should be null again.
        assertNull(providerAfterReset, "Provider should be null after being reset to null");
    }
}