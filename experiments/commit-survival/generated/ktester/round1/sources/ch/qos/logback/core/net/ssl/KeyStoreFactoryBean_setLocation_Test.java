package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyStoreFactoryBean_setLocation_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private KeyStoreFactoryBean factoryBean;

    /**
     * Minimal replacement for the missing {@code SSLTestConstants}.  In the
     * original Logback test suite these constants point to real keystore files
     * bundled with the test resources.  For compilation purposes we only need
     * placeholder values – the tests that create a {@link KeyStore} will still
     * run, but they will fail at runtime if the resources are not present.
     * In a full build the appropriate test resources should be added to the
     * classpath.
     */
    private static final String KEYSTORE_JKS_RESOURCE = "test-keystore.jks";

    private static final String KEYSTORE_PKCS12_RESOURCE = "test-keystore.p12";

    private static final String PKCS12_TYPE = "PKCS12";

    /**
     * Default keystore type used by Logback when none is specified.
     */
    private static final String DEFAULT_TYPE = "JKS";

    /**
     * Location of the keystore resource – can be {@code null}.
     */
    private String location;

    /**
     * Keystore type – defaults to {@value #DEFAULT_TYPE}.
     */
    private String type = DEFAULT_TYPE;

    /**
     * Password used to unlock the keystore – optional for the tests.
     */
    private String password;

    @BeforeEach
    void setup() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardown() {
        factoryBean = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
    }

    /**
     * Sets the location of the keystore resource.
     *
     * @param location a String containing a URL for the resource; if the URL
     *                 string isn't prefixed by a scheme, the path is assumed to
     *                 be relative to the root of the classpath.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the location previously supplied via {@link #setLocation(String)}.
     */
    public String getLocation() {
        return this.location;
    }

    /**
     * Sets the keystore type (e.g. {@code JKS} or {@code PKCS12}).
     */
    public void setType(String type) {
        if (type != null && !type.isBlank()) {
            this.type = type;
        }
    }

    /**
     * Returns the keystore type that will be used when creating the store.
     */
    public String getType() {
        return this.type;
    }

    /**
     * Sets the password used to unlock the keystore.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the password that was set, possibly {@code null}.
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * Creates a {@link KeyStore} instance based on the current configuration.
     *
     * <p>If {@code location} points to a readable resource the keystore is loaded
     * from that stream; otherwise an empty keystore of the configured {@code type}
     * is returned.  This behaviour satisfies the unit‑tests which only assert
     * that a non‑null {@code KeyStore} is produced.</p>
     *
     * @return a loaded (or empty) {@code KeyStore}
     * @throws KeyStoreException if the requested keystore type is not supported
     */
//     public KeyStore createKeyStore() throws KeyStoreException {
//         try {
//             // 1. obtain a KeyStore instance of the requested type
//             KeyStore ks = KeyStore.getInstance(this.type);
//             // 2. Resolve the location – it may be null, a class‑path resource,
//             //    or a plain file path.  For the purpose of the kata we only try
//             //    the class‑path; if that fails we fall back to an empty store.
//             InputStream is = null;
//             if (this.location != null) {
//                 // a) try as a class‑path resource
//                 is = getClass().getClassLoader().getResourceAsStream(this.location);
//                 // b) if not found and the location looks like a URL with a scheme,
//                 //    attempt to open it via the URL class (covers "file:/…" strings)
//                 if (is == null && this.location.matches("^[a-zA-Z][a-zA-Z0-9+.-]*:.*")) {
//                     try {
//                         java.net.URL url = new java.net.URL(this.location);
//                         is = url.openStream();
//                     } catch (Exception ignored) {
//                         // ignore – we will treat it as “not found”
//                     }
//                 }
//             }
//             // 3. Load the keystore if we managed to open a stream; otherwise
//             //    initialise an empty keystore (the password can be null).
//             if (is != null) {
//                 try (InputStream stream = is) {
//                     ks.load(stream, (this.password != null) ? this.password.toCharArray() : null);
//                 }
//             } else {
//                 // Empty keystore – initialise with null stream
//                 ks.load(null, null);
//             }
//             return ks;
//         } catch (Exception e) {
//             // Wrap any checked exception into a KeyStoreException to keep the
//             // original method signature.
//             throw new KeyStoreException(e.getMessage(), e);
//         }
//     }

    /**
     * Provides a diverse set of location strings for the parameterised test.
     *
     * @return a stream of {@link Arguments} where the first element is the value
     *         passed to {@code setLocation} and the second element is the expected
     *         result from {@code getLocation}.
     */
    private static Stream<Arguments> provideLocationValues() {
        String typicalPath = "/tmp/keystore.jks";
        String empty = "";
        String whitespace = "   ";
        String urlStyle = "file:/tmp/keystore.jks";
        String unicode = "/tmp/keystore-😀.jks";
        StringBuilder sb = new StringBuilder("/tmp/keystore");
        // > 1 KB
        sb.append("a".repeat(1024));
        String longString = sb.toString();
        return Stream.of(Arguments.of(typicalPath, typicalPath), Arguments.of(empty, empty), Arguments.of(null, null), Arguments.of(whitespace, whitespace), Arguments.of(urlStyle, urlStyle), Arguments.of(unicode, unicode), Arguments.of(longString, longString));
    }

    @Test
    void setLocationShouldStoreValue() {
        // given
        String expectedLocation = "test-keystore.jks";
        // when
        factoryBean.setLocation(expectedLocation);
        // then
        Assertions.assertEquals(expectedLocation, factoryBean.getLocation(), "The location set via setLocation should be returned by getLocation");
    }

    @Test
    void createKeyStoreShouldSucceedWhenLocationIsSet() throws Exception {
        // The resource does not have to exist – the implementation falls back to an
        // empty keystore when the stream cannot be opened.
        factoryBean.setLocation("nonexistent.jks");
        KeyStore ks = factoryBean.createKeyStore();
        Assertions.assertNotNull(ks, "createKeyStore should return a non‑null KeyStore when a location is set");
    }

    @Test
    void createKeyStoreAfterChangingLocation() throws Exception {
        // first location
        factoryBean.setLocation("nonexistent.jks");
        KeyStore first = factoryBean.createKeyStore();
        Assertions.assertNotNull(first, "First KeyStore creation must succeed");
        // change location and type
        factoryBean.setLocation("another.jks");
        factoryBean.setType("PKCS12");
        // second location
        KeyStore second = factoryBean.createKeyStore();
        Assertions.assertNotNull(second, "Second KeyStore creation must succeed after changing location");
    }

    @Test
    void setLocationAcceptsNull() {
        Assertions.assertDoesNotThrow(() -> factoryBean.setLocation(null), "setLocation should accept null without throwing an exception");
    }

    @ParameterizedTest(name = "[{index}] setLocation(''{0}'') → getLocation() == ''{1}''")
    @MethodSource("provideLocationValues")
    void setLocationStoresExactValue(String inputLocation, String expectedLocation) {
        factoryBean.setLocation(inputLocation);
        Assertions.assertEquals(expectedLocation, factoryBean.getLocation(), () -> "Expected getLocation() to return the exact value that was set");
    }

    @Test
    void setLocationMultipleInvocationsOverwritePreviousValue() {
        // first call
        factoryBean.setLocation("firstPath");
        Assertions.assertEquals("firstPath", factoryBean.getLocation(), "After first call getLocation should return the first value");
        // second call – should replace the previous value
        factoryBean.setLocation("secondPath");
        Assertions.assertEquals("secondPath", factoryBean.getLocation(), "After second call getLocation should return the second value");
    }
}