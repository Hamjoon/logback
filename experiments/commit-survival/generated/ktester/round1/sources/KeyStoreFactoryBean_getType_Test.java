package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getType_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        factoryBean = null;
    }

    /**
     * Supplies test data for {@link #getType_returnsConfiguredValue(String, String)}.
     * Includes a typical value, the empty string, and a custom value.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nonNullTypeProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("JKS", "JKS"), org.junit.jupiter.params.provider.Arguments.of("PKCS12", "PKCS12"), // empty string case
        org.junit.jupiter.params.provider.Arguments.of("", ""));
    }

    @Test
    void getType_returnsDefaultWhenNotSet() {
        // Given: a freshly created bean with no type configured
        // (setupBeforeEach already did this)
        // When
        String actual = factoryBean.getType();
        // Then
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "When type is not set, getType() should return SSL.DEFAULT_KEYSTORE_TYPE");
    }

    @Test
    void getType_returnsConfiguredValue() {
        // Given
        String expected = "PKCS12";
        factoryBean.setType(expected);
        // When
        String actual = factoryBean.getType();
        // Then
        assertEquals(expected, actual, "When a type is configured via setType(), getType() should return that value");
    }

    @Test
    void getType_returnsDefaultAfterExplicitNull() {
        // Given
        // set a value first
        factoryBean.setType("JKS");
        // explicitly reset to null
        factoryBean.setType(null);
        // When
        String actual = factoryBean.getType();
        // Then
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "If type is explicitly set to null, getType() should fall back to the default");
    }
}