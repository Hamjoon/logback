package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Unit tests for {@link KeyStoreFactoryBean#getProvider()}.
 *
 * <p>The {@code getProvider()} method simply returns the value of the
 * {@code provider} property that can be set via {@link KeyStoreFactoryBean#setProvider(String)}.
 * These tests verify the default (null) state and the behaviour after an explicit
 * provider is supplied.</p>
 */
@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getProvider_Test{

    /** Instance under test – created fresh for each test method. */
    private KeyStoreFactoryBean factoryBean;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new factory bean before each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed; simply dereference for GC.
        factoryBean = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("Default provider is null")
    void defaultProviderIsNull() {
        // given – a freshly constructed bean (setup performed in @BeforeEach)

        // when
        String provider = factoryBean.getProvider();

        // then
        assertNull(provider, "Provider should be null when not set");
    }

    @Test
    @DisplayName("Provider getter returns the value set via setter")
    void getterReturnsExplicitProvider() {
        // given
        String expectedProvider = "SunJCE";

        // when
        factoryBean.setProvider(expectedProvider);
        String actualProvider = factoryBean.getProvider();

        // then
        assertEquals(expectedProvider, actualProvider,
                "Getter should return the same value that was set");
    }

    @Test
    @DisplayName("Provider can be changed after initial set")
    void providerCanBeUpdated() {
        // given
        factoryBean.setProvider("ProviderOne");
        assertEquals("ProviderOne", factoryBean.getProvider(),
                "Initial provider value should be set correctly");

        // when
        factoryBean.setProvider("ProviderTwo");
        String updatedProvider = factoryBean.getProvider();

        // then
        assertEquals("ProviderTwo", updatedProvider,
                "Provider should reflect the most recent value set");
    }
}