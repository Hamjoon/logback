package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getType_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        factoryBean = null;
    }

    /**
     * Provides a stream of arguments: each entry contains the value to set via
     * {@code setType(String)} and the expected result from {@code getType()}.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> singleValueProvider() {
        return Stream.of(// regular non‑null value
        org.junit.jupiter.params.provider.Arguments.of("JKS", "JKS"), // custom non‑standard value
        org.junit.jupiter.params.provider.Arguments.of("PKCS12", "PKCS12"), // empty string – should be returned unchanged
        org.junit.jupiter.params.provider.Arguments.of("", ""), // whitespace‑only string – should be returned unchanged
        org.junit.jupiter.params.provider.Arguments.of("   ", "   "));
    }

    @Test
    void getType_returnsDefaultWhenNotSet() {
        // Given: a newly created factory bean (type == null)
        // When:
        String actual = factoryBean.getType();
        // Then: the default keystore type defined in SSL is returned.
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "Expected default keystore type when type is not set");
    }

    @Test
    void getType_returnsExplicitlySetValue() {
        // Given:
        String explicitType = "PKCS12";
        factoryBean.setType(explicitType);
        // When:
        String actual = factoryBean.getType();
        // Then:
        assertEquals(explicitType, actual, "Expected the explicitly set keystore type to be returned");
    }

    @Test
    void getType_returnsDefaultAfterExplicitNull() {
        // Given: set an explicit type and then reset it to null
        factoryBean.setType("JKS");
        factoryBean.setType(null);
        // When:
        String actual = factoryBean.getType();
        // Then: should fall back to the default
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "Expected default keystore type after resetting type to null");
    }

    @ParameterizedTest(name = "setType(\"{0}\") → getType() returns \"{1}\"")
    @MethodSource("singleValueProvider")
    void getType_returnsValueSetViaSetType(String setValue, String expected) {
        // Given:
        factoryBean.setType(setValue);
        // When:
        String actual = factoryBean.getType();
        // Then:
        assertEquals(expected, actual, () -> "Expected getType() to return the value set via setType(): " + setValue);
    }

    @Test
    void getType_returnsLastSetValueWhenOverridden() {
        // Given: set an initial value then override it
        factoryBean.setType("JKS");
        factoryBean.setType("PKCS12");
        // When:
        String actual = factoryBean.getType();
        // Then: the last call determines the result
        assertEquals("PKCS12", actual, "Expected the last setType() value to be returned");
    }

    @Test
    void getType_returnsDefaultWhenOverriddenThenResetToNull() {
        // Given: set a value, override with another, then reset to null
        factoryBean.setType("JKS");
        factoryBean.setType("PKCS12");
        factoryBean.setType(null);
        // When:
        String actual = factoryBean.getType();
        // Then: after resetting to null we fall back to the default
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "Expected default keystore type after resetting type to null");
    }
}