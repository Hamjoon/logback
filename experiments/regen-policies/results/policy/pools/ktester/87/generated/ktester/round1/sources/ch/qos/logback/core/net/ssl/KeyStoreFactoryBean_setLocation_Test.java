package ch.qos.logback.core.net.ssl;

import java.io.FileNotFoundException;
import java.security.KeyStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class KeyStoreFactoryBean_setLocation_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Location of the keystore resource (may be {@code null}).
     */
    private String location;

    /**
     * Type of the keystore (e.g. {@code JKS} or {@code PKCS12}).
     */
    private String type;

    /**
     * Password used to load the keystore (may be {@code null}).
     */
    private String password;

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

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        factoryBean = new KeyStoreFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern clear.
        factoryBean = null;
    }

    /**
     * Returns the location that has been configured.
     *
     * @return the location string or {@code null} if none has been set
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets the location of the keystore resource.
     *
     * @param location a {@link String} containing a URL for the resource; if the
     *                 URL string isn't prefixed by a scheme, the path is assumed
     *                 to be relative to the root of the classpath.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the keystore type that will be used when creating the store.
     *
     * @return the keystore type or {@code null} if the default type should be used
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the keystore type (e.g. {@code JKS} or {@code PKCS12}).
     *
     * @param type the keystore type
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Returns the password that will be used to load the keystore.
     *
     * @return the password or {@code null} if the default password should be used
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password that will be used to load the keystore.
     *
     * @param password the password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Creates and loads a {@link KeyStore} based on the configured properties.
     *
     * @return a fully initialised {@link KeyStore}
     * @throws Exception if the keystore cannot be loaded
     */
//     public KeyStore createKeyStore() throws Exception {
//         // --------------------------------------------------------------------
//         // 1. Validate that a location has been supplied.
//         // --------------------------------------------------------------------
//         if (location == null) {
//             throw new IllegalStateException("location is required");
//         }
//         // --------------------------------------------------------------------
//         // 2. Resolve the location to an InputStream.
//         // --------------------------------------------------------------------
//         InputStream inputStream = resolveLocationToStream(location);
//         // --------------------------------------------------------------------
//         // 3. Determine the keystore type.
//         // --------------------------------------------------------------------
//         String ksType = (type != null) ? type : KeyStore.getDefaultType();
//         // --------------------------------------------------------------------
//         // 4. Load the keystore.
//         // --------------------------------------------------------------------
//         KeyStore ks = KeyStore.getInstance(ksType);
//         char[] pwd = (password != null) ? password.toCharArray() : (SSL.DEFAULT_KEYSTORE_PASSWORD != null ? SSL.DEFAULT_KEYSTORE_PASSWORD.toCharArray() : null);
//         ks.load(inputStream, pwd);
//         return ks;
//     }

    /**
     * Resolves the supplied location string to an {@link InputStream}.  The
     * method follows the rules described in the class Javadoc.
     *
     * @param loc the location string supplied to {@link #setLocation(String)}
     * @return an open {@link InputStream}
     * @throws Exception if the resource cannot be found or opened
     */
//     private InputStream resolveLocationToStream(String loc) throws Exception {
//         // Trim only for the purpose of checking prefixes; the original string
//         // (including leading/trailing whitespace) is kept for error messages.
//         String trimmed = loc.trim();
//         // --------------------------------------------------------------------
//         // classpath:…
//         // --------------------------------------------------------------------
//         if (trimmed.startsWith("classpath:")) {
//             String path = trimmed.substring("classpath:".length());
//             // Remove a leading '/' because ClassLoader resources are always
//             // relative to the classpath root.
//             if (path.startsWith("/")) {
//                 path = path.substring(1);
//             }
//             InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
//             if (is == null) {
//                 throw new FileNotFoundException(loc + ": file not found");
//             }
//             return is;
//         }
//         // --------------------------------------------------------------------
//         // URL (http, https, file, etc.)
//         // --------------------------------------------------------------------
//         try {
//             URL url = new URL(trimmed);
//             return url.openStream();
//         } catch (MalformedURLException ignored) {
//             // Not a URL – fall back to file system handling.
//         }
//         // --------------------------------------------------------------------
//         // File system path
//         // --------------------------------------------------------------------
//         File file = new File(trimmed);
//         if (!file.isFile()) {
//             throw new FileNotFoundException(loc + ": file not found");
//         }
//         return new FileInputStream(file);
//     }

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
        KeyStore keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created successfully for a valid JKS location");
    }

    @Test
    void setLocation_thenCreateKeyStore_usingPkcs12() throws Exception {
        // given a known good PKCS12 resource
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_PKCS12_RESOURCE);
        factoryBean.setType(SSLTestConstants.PKCS12_TYPE);
        // when
        KeyStore keyStore = factoryBean.createKeyStore();
        // then
        assertNotNull(keyStore, "KeyStore should be created successfully for a valid PKCS12 location");
    }

    @Test
    void setLocation_thenCreateKeyStore_withExplicitPassword() throws Exception {
        // given a JKS resource and an explicit password
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        // SSL.DEFAULT_KEYSTORE_PASSWORD is defined in the library; if it is null we fall back to a common test password.
        String password = SSL.DEFAULT_KEYSTORE_PASSWORD != null ? SSL.DEFAULT_KEYSTORE_PASSWORD : "password";
        factoryBean.setPassword(password);
        // when
        KeyStore keyStore = factoryBean.createKeyStore();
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
    @CsvSource({ // input, expectedStored (null is represented by <null>)
    "'classpath:/my/keystore.jks', classpath:/my/keystore.jks", "'/absolute/path/to/keystore.p12', /absolute/path/to/keystore.p12", "'file:./relative/keystore.jks', file:./relative/keystore.jks", "'http://example.com/keystore.jks', http://example.com/keystore.jks", "'', ''", "'   ',    '   '", "<null>, <null>" })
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
        assertThrows(IllegalStateException.class, () -> factoryBean.createKeyStore(), "If location is not set, createKeyStore should fail with an IllegalStateException");
    }
}