package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.net.ssl.SSL;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.FileNotFoundException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setLocation_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Minimal replacement for the missing {@code SSLTestConstants}.
     */
    private static final class SSLTestConstants {

        /**
         * Location of a JKS keystore used for testing.
         */
        static final String KEYSTORE_JKS_RESOURCE = "classpath:ch/qos/logback/core/net/ssl/keystore.jks";

        /**
         * Location of a PKCS12 keystore used for testing.
         */
        static final String KEYSTORE_PKCS12_RESOURCE = "classpath:ch/qos/logback/core/net/ssl/keystore.p12";

        /**
         * The type string for PKCS12 keystores.
         */
        static final String PKCS12_TYPE = "PKCS12";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    @Test
    void setLocation_shouldStoreProvidedValue() {
        // given
        String expectedLocation = "classpath:/some/keystore.jks";
        // when
        factoryBean.setLocation(expectedLocation);
        // then
        assertEquals(expectedLocation, factoryBean.getLocation(), "The location stored by the bean must match the value passed to setLocation");
    }

    @Test
    void setLocation_withNull_shouldResultInNullLocation() {
        // when
        factoryBean.setLocation(null);
        // then
        assertNull(factoryBean.getLocation(), "When null is supplied, getLocation() should return null");
    }

    @Test
    void setLocation_thenCreateKeyStore_usingDefaultJks() throws Exception {
        // given
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // when
        var keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created successfully for a valid JKS location");
    }

    @Test
    void setLocation_thenCreateKeyStore_usingPkcs12() throws Exception {
        // given a known good PKCS12 resource
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_PKCS12_RESOURCE);
        factoryBean.setType(SSLTestConstants.PKCS12_TYPE);
        // when
        var keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created successfully for a valid PKCS12 location");
    }

    @Test
    void setLocation_thenCreateKeyStore_withExplicitPassword() throws Exception {
        // given a JKS resource and an explicit password
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
        // when
        var keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created successfully when a password is supplied");
    }

    @Test
    void setLocation_overwritesPreviousValue() {
        // first value
        factoryBean.setLocation("classpath:/first.jks");
        assertEquals("classpath:/first.jks", factoryBean.getLocation());
        // second value
        factoryBean.setLocation("classpath:/second.jks");
        assertEquals("classpath:/second.jks", factoryBean.getLocation(), "A subsequent call to setLocation must replace the previous value");
    }

    @ParameterizedTest(name = "[{index}] setLocation(''{0}'') → stored ''{1}''")
    @CsvSource({ // format: input, expectedStored (null is represented by <null>)
    // empty string should be stored as empty
    "'classpath:/my/keystore.jks', classpath:/my/keystore.jks", // empty string should be stored as empty
    "'/absolute/path/to/keystore.p12', /absolute/path/to/keystore.p12", // empty string should be stored as empty
    "'file:./relative/keystore.jks', file:./relative/keystore.jks", // empty string should be stored as empty
    "'http://example.com/keystore.jks', http://example.com/keystore.jks", // whitespace is preserved
    "'', ''", // special marker for null
    "'   ',    '   '", "<null>, <null>" })
    void setLocation_variousInputs_shouldStoreExactly(String input, String expected) {
        // Translate the special <null> marker back to a real null value.
        String locationToSet = "<null>".equals(input) ? null : input;
        String expectedLocation = "<null>".equals(expected) ? null : expected;
        // when
        factoryBean.setLocation(locationToSet);
        // then
        assertEquals(expectedLocation, factoryBean.getLocation(), "setLocation must store the exact string that was supplied (including empties/whitespace)");
    }

    @Test
    void setLocation_thenCreateKeyStore_invalidLocation_throwsException() {
        // given a location that does not exist
        factoryBean.setLocation("classpath:/nonexistent/keystore.jks");
        // when / then
        assertThrows(FileNotFoundException.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with a non‑existent location should result in FileNotFoundException");
    }

    @Test
    void setLocation_thenCreateKeyStore_withoutLocation_throwsException() {
        // given: location left as null (default)
        // when / then
        assertThrows(IllegalStateException.class, () -> factoryBean.createKeyStore(), "If location is not set, createKeyStore should fail with an IllegalStateException (or similar)");
    }
}
