package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_getType_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference (not strictly necessary but keeps the pattern)
        factoryBean = null;
    }

    @Test
    void getType_returnsDefaultWhenNotSet() {
        // Given: a newly created factory bean with no type configured
        // When: getType() is invoked
        String actual = factoryBean.getType();
        // Then: it should return the default keystore type defined in SSL
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "When type is not set, getType() should return SSL.DEFAULT_KEYSTORE_TYPE");
    }

    @Test
    void getType_returnsExplicitlySetValue() {
        // Given: a factory bean with an explicit type
        String expected = "PKCS12";
        factoryBean.setType(expected);
        // When: getType() is invoked
        String actual = factoryBean.getType();
        // Then: it should return the value that was set
        assertEquals(expected, actual, "When type is set explicitly, getType() should return that value");
    }

    /**
     * Case 2 – the {@code type} property is explicitly set to {@code null}
     * via {@code setType(null)}.
     * Expected: still fall back to the default keystore type.
     */
    @Test
    void getType_returnsDefaultWhenSetToNull() {
        // Given: an explicit null assignment
        factoryBean.setType(null);
        // When: getType() is invoked
        String actual = factoryBean.getType();
        // Then: the default type must be returned
        assertEquals(SSL.DEFAULT_KEYSTORE_TYPE, actual, "When type is set to null, getType() should return SSL.DEFAULT_KEYSTORE_TYPE");
    }
}
