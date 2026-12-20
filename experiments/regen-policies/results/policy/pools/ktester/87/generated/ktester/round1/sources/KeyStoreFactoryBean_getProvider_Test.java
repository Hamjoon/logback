package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getProvider_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear
        factoryBean = null;
    }

    /**
     * Verify that a newly‑constructed {@link KeyStoreFactoryBean} returns {@code null}
     * for its provider, because the field is not initialised by default.
     */
    @Test
    void getProvider_returnsNullByDefault() {
        assertNull(factoryBean.getProvider(), "Provider should be null when the bean has not been configured");
    }

    /**
     * Verify that after invoking {@link KeyStoreFactoryBean#setProvider(String)},
     * the same value is returned by {@link KeyStoreFactoryBean#getProvider()}.
     */
    @Test
    void getProvider_returnsValueAfterSet() {
        String expectedProvider = "SUN";
        factoryBean.setProvider(expectedProvider);
        assertEquals(expectedProvider, factoryBean.getProvider(), "Provider getter should return the value supplied via the setter");
    }

    /**
     * Verify that setting an empty string as the provider is reflected by the getter.
     * This guards against accidental trimming or null‑conversion logic inside the bean.
     */
    @Test
    void getProvider_returnsEmptyStringWhenSet() {
        String expectedProvider = "";
        factoryBean.setProvider(expectedProvider);
        assertEquals(expectedProvider, factoryBean.getProvider(), "Provider getter should return the empty string that was set");
    }

    /**
     * Verify that the provider value survives a round‑trip through the bean
     * when other properties are also configured.
     */
    @Test
    void getProvider_isUnaffectedByOtherSetters() {
        // configure unrelated properties
        factoryBean.setLocation("classpath:test-keystore.jks");
        factoryBean.setPassword("changeit");
        factoryBean.setType("JKS");
        // now set the provider and verify
        String provider = "SUN";
        factoryBean.setProvider(provider);
        assertEquals(provider, factoryBean.getProvider(), "Provider getter should return the correct value regardless of other property settings");
    }

    /**
     * Verify that {@link KeyStoreFactoryBean#setProvider(String)} stores the value
     * unchanged and {@link KeyStoreFactoryBean#getProvider()} returns exactly the
     * same value. The test is parameterised to cover typical, empty and {@code null}
     * inputs.
     */
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "SUN", "", "CustomProvider" })
    void getProvider_reflectsValueSetViaSetter(String providerToSet) {
        factoryBean.setProvider(providerToSet);
        assertEquals(providerToSet, factoryBean.getProvider(), "Getter should return the exact value supplied to the setter");
    }
}
