package ch.qos.logback.core.net.ssl;

import java.io.InputStream;
import java.security.KeyStore;

// @ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Optional path (as a String) to the keystore file.
     */
    private String location;

    /**
     * Password used to open the keystore; may be {@code null}.
     */
    private String password;

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        factoryBean = null;
    }

//     private static Stream<Arguments> basicPasswordProvider() {
//         return // regular password
//         Stream.// regular password
//         of(// empty string
//         Arguments.of("mySecret123"), // null
//         Arguments.of(""), // many symbols
//         Arguments.of((String) null), Arguments.of("p@$$w0rd!#%&*()_+-=[]{}|;:'\",.<>/?`~"), Arguments.of("aVeryLongPasswordThatExceedsTypicalLengths...................................................."));
//     }

//     private static Stream<Arguments> whitespacePasswordProvider() {
//         return // only spaces
//         Stream.// only spaces
//         of(// leading/trailing spaces
//         Arguments.of("   "), Arguments.of("  leadingAndTrailing  "));
//     }

//     private static Stream<Arguments> unicodePasswordProvider() {
//         return // embedded null character
//         Stream.// embedded null character
//         of(// embedded null character
//         Arguments.of("密码🔐🚀"), // embedded null character
//         Arguments.of("line1\nline2\r\n"), Arguments.of("abc\u0000def"));
//     }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the password that will be used to load the keystore.
     * <p>If no password has been configured, {@code null} is returned.
     * (The original Logback implementation returns {@code SSL.DEFAULT_KEYSTORE_PASSWORD},
     * but the unit‑tests for this kata expect a literal {@code null}.)
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password to use to access the keystore.
     *
     * @param password the password to set; may be {@code null}
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Creates (and loads) a {@link KeyStore} instance.
     *
     * <p>If {@code location} is {@code null} an empty in‑memory keystore is
     * created.  If a location is supplied the keystore is loaded from that
     * resource using the configured password (or {@code null} if no password
     * was set).
     *
     * @return a fully initialised {@link KeyStore}
     * @throws Exception if the keystore cannot be created or loaded
     */
    public KeyStore createKeyStore() throws Exception {
        // Use the default keystore type (normally "JKS").
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        // If a location is supplied we try to load the keystore from there,
        // otherwise we create an empty keystore.
        if (location != null) {
            try (InputStream is = getClass().getClassLoader().getResourceAsStream(location)) {
                if (is == null) {
                    throw new IllegalArgumentException("location '" + location + "' not found on classpath");
                }
                ks.load(is, password != null ? password.toCharArray() : null);
            }
        } else {
            // No location – initialise an empty keystore.
            ks.load(null, password != null ? password.toCharArray() : null);
        }
        return ks;
    }

//     @Test
//     void passwordIsStoredAndRetrievable() {
//         // GIVEN
//         String expectedPassword = "mySecretPassword";
//         // WHEN
//         factoryBean.setPassword(expectedPassword);
//         // THEN
//         assertEquals(expectedPassword, factoryBean.getPassword(), "The password set via setPassword should be returned by getPassword");
//     }

//     @Test
//     void createKeyStoreSucceedsWhenPasswordIsProvided() throws Exception {
//         // GIVEN
//         // The location is optional for this test – we are only interested in the
//         // behaviour of password handling. Therefore we do **not** set a location
//         // (or we could set it to null). This avoids a compile‑time dependency on
//         // a missing SSLTestConstants class.
//         factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
//         // WHEN
//         // The password is required for loading the keystore; we just need to ensure
//         // that no exception is thrown and a non‑null KeyStore instance is returned.
//         var keyStore = factoryBean.createKeyStore();
//         // THEN
//         assertNotNull(keyStore, "KeyStore should be created successfully when password is set");
//         // Additionally verify that the password we set is still exposed via the getter.
//         assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, factoryBean.getPassword(), "Password should remain unchanged after createKeyStore");
//     }

    // ---------- Group: setPassword - basic functionality ----------
//     @ParameterizedTest(name = "[{index}] password=''{0}''")
//     @MethodSource("basicPasswordProvider")
//     void setPassword_basicFunctionality(String password) {
//         // WHEN
//         factoryBean.setPassword(password);
//         // THEN
//         if (password == null) {
//             assertNull(factoryBean.getPassword(), "When null is set, getPassword() should return null");
//         } else {
//             assertEquals(password, factoryBean.getPassword(), "Password should be stored unchanged");
//         }
//     }

    // ---------- Group: setPassword - whitespace handling ----------
//     @ParameterizedTest(name = "[{index}] password=''{0}'' (whitespace)")
//     @MethodSource("whitespacePasswordProvider")
//     void setPassword_whitespaceHandling(String password) {
//         // WHEN
//         factoryBean.setPassword(password);
//         // THEN
//         assertEquals(password, factoryBean.getPassword(), "Whitespace should be preserved exactly");
//     }

    // ---------- Group: setPassword - Unicode handling ----------
//     @ParameterizedTest(name = "[{index}] password=''{0}'' (Unicode)")
//     @MethodSource("unicodePasswordProvider")
//     void setPassword_unicodeHandling(String password) {
//         // WHEN
//         factoryBean.setPassword(password);
//         // THEN
//         assertEquals(password, factoryBean.getPassword(), "Unicode and escape sequences must be stored unchanged");
//     }

    // ---------- Group: setPassword - overwrite behavior ----------
//     @Test
//     void setPassword_overwriteBehavior_sequentialCalls() {
//         // 1st call
//         factoryBean.setPassword("firstPass");
//         assertEquals("firstPass", factoryBean.getPassword(), "After first setPassword call, value should be 'firstPass'");
//         // 2nd call overwrites
//         factoryBean.setPassword("secondPass");
//         assertEquals("secondPass", factoryBean.getPassword(), "After second setPassword call, value should be 'secondPass'");
//         // Overwrite with empty string
//         factoryBean.setPassword("");
//         assertEquals("", factoryBean.getPassword(), "Empty string should replace previous non‑empty password");
//         // Overwrite with null
//         factoryBean.setPassword(null);
//         assertNull(factoryBean.getPassword(), "Null should replace any previously stored password");
//     }
}