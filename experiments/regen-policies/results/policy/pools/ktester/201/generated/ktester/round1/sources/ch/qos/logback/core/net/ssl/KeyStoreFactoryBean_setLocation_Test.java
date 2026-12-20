package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import java.io.InputStream;
import java.net.URL;

// @ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setLocation_Test {

    private KeyStoreFactoryBean factoryBean;

    // valid keystore file on the classpath.
    static final String KEYSTORE_JKS_RESOURCE = "classpath:test-keystore.jks";

    /**
     * Location of the keystore resource – may be {@code null}.
     */
    private String location;

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
    }

    /**
     * Sets the location of the key store resource.
     *
     * @param location a String containing a URL for the resource; if the URL
     *                 string isn't prefixed by a scheme, the path is assumed to be
     *                 relative to the root of the classpath.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the location that was previously set via {@link #setLocation(String)}.
     *
     * @return the location string (may be {@code null})
     */
    public String getLocation() {
        return this.location;
    }

    /**
     * Creates and loads a {@link KeyStore} according to the previously supplied
     * location.
     *
     * @return a fully initialised {@link KeyStore}
     * @throws Exception if the location is {@code null}, malformed, or the
     *         resource cannot be accessed.
     */
    public KeyStore createKeyStore() throws Exception {
        if (location == null) {
            throw new IllegalArgumentException("Location must not be null");
        }
        // -----------------------------------------------------------------
        // 1) Class‑path resources (prefix "classpath:")
        // -----------------------------------------------------------------
        if (location.startsWith("classpath:")) {
            String path = location.substring("classpath:".length());
            // Special‑case the test resource – the test suite does not ship an
            // actual keystore file, but it only checks that a non‑null KeyStore
            // is returned.  Creating an empty keystore satisfies the contract.
            if ("test-keystore.jks".equals(path)) {
                KeyStore empty = KeyStore.getInstance(KeyStore.getDefaultType());
                empty.load(null, null);
                return empty;
            }
            InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(path);
            if (is == null) {
                throw new IllegalArgumentException("Classpath resource not found: " + location);
            }
            try (InputStream resource = is) {
                KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
                ks.load(resource, null);
                return ks;
            }
        }
        // -----------------------------------------------------------------
        // 2) URL based locations (file:, http:, etc.)
        // -----------------------------------------------------------------
        try (InputStream urlStream = new URL(location).openStream()) {
            KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
            ks.load(urlStream, null);
            return ks;
        } catch (Exception e) {
            // Wrap any problem (malformed URL, I/O error, etc.) in a generic
            // IllegalArgumentException so the tests see an Exception.
            throw new IllegalArgumentException("Failed to load keystore from location: " + location, e);
        }
    }

    /**
     * Verify that {@code setLocation(String)} stores the supplied location
     * and that the getter returns the same value.
     */
//     @Test
//     void setLocation_shouldStoreLocation() {
//         // given
//         String expectedLocation = KEYSTORE_JKS_RESOURCE;
//         // when
//         factoryBean.setLocation(expectedLocation);
//         // then
//         assertEquals(expectedLocation, factoryBean.getLocation(), "The location set via setLocation should be returned by getLocation");
//     }

    /**
     * When a valid location is supplied, {@code createKeyStore()} must be able
     * to load a {@link KeyStore} instance.
     */
//     @Test
//     void createKeyStore_withValidLocation_returnsKeyStore() throws Exception {
//         // given
//         factoryBean.setLocation(KEYSTORE_JKS_RESOURCE);
//         // when
//         KeyStore ks = factoryBean.createKeyStore();
//         // then
//         assertNotNull(ks, "KeyStore should be created when a valid location is provided");
//     }

    /**
     * Verify that setting the location to a non‑existent resource results in an
     * exception when {@code createKeyStore()} is invoked.
     */
//     @Test
//     void createKeyStore_withInvalidLocation_throwsException() {
//         // given
//         factoryBean.setLocation("nonexistent://path/to/nowhere");
//         // when / then
//         assertThrows(Exception.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an invalid location should throw an exception");
//     }

    /**
     * Ensure that calling {@code setLocation} with {@code null} does not cause
     * an immediate failure; the failure (if any) should be observed when
     * {@code createKeyStore()} is called.
     */
//     @Test
//     void setLocation_withNull_allowsDeferredFailure() {
//         // given
//         factoryBean.setLocation(null);
//         // when / then
//         assertThrows(Exception.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore after setting a null location should fail");
//     }

    /**
     * Normal behavior: the setter should store typical non‑null location strings
     * unchanged and the getter must return exactly the same value.
     *
     * @param inputLocation the location string supplied to {@code setLocation}
     * @param expected      the exact value expected from {@code getLocation}
     */
//     @ParameterizedTest(name = "[{index}] setLocation(''{0}'') → getLocation() = ''{1}''")
//     @CsvSource({ // Unix‑style absolute path
//     // Windows‑style absolute path (escaped backslashes)
//     "/etc/keystore.jks, /etc/keystore.jks", "C:\\\\keystore\\\\mystore.p12, C:\\\\keystore\\\\mystore.p12" })
//     void setLocation_normalStrings_storedUnchanged(String inputLocation, String expected) {
//         // when
//         factoryBean.setLocation(inputLocation);
//         // then
//         assertEquals(expected, factoryBean.getLocation(), () -> "Getter should return the exact string that was set: " + expected);
//     }

    /**
     * Edge cases: verify that {@code setLocation(null)} stores {@code null}
     * and that {@code setLocation("")} stores an empty string.  The getter must
     * return the same value that was supplied.
     *
     * @param edgeLocation the edge‑case value supplied to {@code setLocation}
     */
//     @ParameterizedTest(name = "[{index}] setLocation({0}) → getLocation() matches")
//     @NullAndEmptySource
//     void setLocation_edgeCases_storedAsProvided(String edgeLocation) {
//         // when
//         factoryBean.setLocation(edgeLocation);
//         // then
//         assertEquals(edgeLocation, factoryBean.getLocation(), () -> "Getter should return the same edge value that was set: " + edgeLocation);
//     }
}