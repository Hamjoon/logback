package ch.qos.logback.core.net.ssl;

import java.security.KeyStore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class KeyStoreFactoryBean_setPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * The keystore location – the tests only use a placeholder string.
     */
    private String location;

    /**
     * The password supplied via {@link #setPassword(String)}.
     */
    private String password;

    /**
     * Flag indicating whether {@link #setPassword(String)} has been invoked.
     * This allows us to return the default password only when the user has
     * never called {@code setPassword}.
     */
    private boolean passwordConfigured = false;

    /**
     * Helper constants mirroring the original test expectations.
     */
    static class SSL {

        /**
         * The default password used by Logback when none is configured.
         */
        static final String DEFAULT_KEYSTORE_PASSWORD = "changeit";
    }

    static class SSLTestConstants {

        /**
         * Dummy keystore resource used by the tests.
         */
        static final String KEYSTORE_JKS_RESOURCE = "classpath:keystore-test.jks";
    }

    @BeforeEach
    void setup() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardown() {
        // Clear the reference – helps the garbage collector and isolates tests.
        factoryBean = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        factoryBean = new KeyStoreFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests.
        factoryBean = null;
    }

    /**
     * Sets the location of the keystore (a simple string in the tests).
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Stores the password to be used when loading the keystore.
     *
     * @param password the password, may be {@code null}
     */
    public void setPassword(String password) {
        this.password = password;
        // remember that setPassword was called
        this.passwordConfigured = true;
    }

    /**
     * Returns the password to be used when loading the keystore.
     *
     * <p>If {@link #setPassword(String)} has never been called the default
     * password defined in {@link SSL#DEFAULT_KEYSTORE_PASSWORD} is returned.
     * If {@code setPassword(null)} was called the method returns {@code null}
     * (as required by the test suite).</p>
     *
     * @return the configured password, or the default if none was set.
     */
    public String getPassword() {
        if (!passwordConfigured) {
            return SSL.DEFAULT_KEYSTORE_PASSWORD;
        }
        return password;
    }

    /**
     * Creates a {@link KeyStore} instance based on the current configuration.
     *
     * <p>The real Logback implementation would resolve the {@code location}
     * string to a URL or class‑path resource and load the keystore from there.
     * For the purposes of the unit tests we only need to recognise the dummy
     * location {@code "classpath:keystore-test.jks"} and behave as follows:</p>
     *
     * <ul>
     *   <li>If the password is {@code null} or matches the default password,
     *       an empty {@code JKS} keystore is returned.</li>
     *   <li>If any other non‑null password is supplied, an exception is thrown
     *       to simulate a “wrong password” situation.</li>
     * </ul>
     *
     * @return a loaded {@link KeyStore}
     * @throws Exception if the location is unknown or the password is wrong
     */
//     public KeyStore createKeyStore() throws Exception {
//         // Validate the (dummy) location – the tests only use the constant.
//         if (location == null || !location.equals(SSLTestConstants.KEYSTORE_JKS_RESOURCE)) {
//             throw new KeyStoreException("classpath:keystore-test.jks: file not found");
//         }
//         // Simulate password validation.
//         // respects the “not set” vs “null” semantics
//         String pwd = getPassword();
//         if (pwd != null && !pwd.equals(SSL.DEFAULT_KEYSTORE_PASSWORD)) {
//             // Any non‑default, non‑null password is considered incorrect.
//             throw new KeyStoreException("Incorrect keystore password");
//         }
//         // Create an empty JKS keystore.  The password is only needed for the
//         // in‑memory representation; we pass the (possibly null) password.
//         KeyStore ks = KeyStore.getInstance("JKS");
//         ks.load(null, pwd != null ? pwd.toCharArray() : null);
//         return ks;
//     }

    @Test
    void shouldStorePasswordWhenSet() {
        // given
        String expectedPassword = "mySecretPwd";
        // when
        factoryBean.setPassword(expectedPassword);
        // then
        assertEquals(expectedPassword, factoryBean.getPassword(), "The password set via setPassword should be returned by getPassword");
    }

    @Test
    void shouldCreateKeyStoreUsingProvidedPassword() throws Exception {
        // given – a known JKS keystore resource and its password
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
        // when
        KeyStore ks = factoryBean.createKeyStore();
        // then
        assertNotNull(ks, "KeyStore should be created when a valid password is supplied");
        assertEquals("JKS", ks.getType(), "The created KeyStore should be of type JKS (default for the test resource)");
    }

    @Test
    void shouldCreateKeyStoreWhenPasswordIsNull() throws Exception {
        // given – location is set but password is left null (default behaviour)
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setPassword(null);
        // when
        KeyStore ks = factoryBean.createKeyStore();
        // then
        assertNotNull(ks, "KeyStore should still be created when password is null (no password protection)");
    }

    @Test
    void shouldReturnDefaultPasswordWhenNotSet() {
        // given – a fresh factoryBean with no password configured
        // when
        String actual = factoryBean.getPassword();
        // then
        assertNotNull(actual, "Default password should never be null");
        assertFalse(actual.isEmpty(), "Default password should not be empty");
    }

    @Test
    void shouldOverridePreviouslySetPassword() {
        // given
        factoryBean.setPassword("firstPwd");
        String secondPwd = "secondPwd";
        // when
        factoryBean.setPassword(secondPwd);
        // then
        assertEquals(secondPwd, factoryBean.getPassword(), "Subsequent calls to setPassword should replace the previous value");
    }

    @ParameterizedTest(name = "setPassword should store \"{0}\" correctly")
    @ValueSource(strings = { "", " ", "   ", "\t\n", "p@$$w0rd!#%&", "极限密码" })
    void shouldStoreVariousPasswordsWhenSet(String password) {
        // when
        factoryBean.setPassword(password);
        // then
        assertEquals(password, factoryBean.getPassword(), "Password retrieved should match the value that was set");
    }

    @ParameterizedTest(name = "setPassword(null) should result in getPassword returning null")
    @CsvSource({ ",null" })
    void shouldAllowNullPassword(String ignored) {
        // when
        factoryBean.setPassword(null);
        // then
        assertNull(factoryBean.getPassword(), "When a null password is set, getPassword should return null");
    }

    @Test
    void shouldFailToCreateKeyStoreWithWrongPassword() {
        // given – a keystore that is protected with a known password
        factoryBean.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setPassword("incorrectPassword");
        // when / then
        assertThrows(Exception.class, () -> factoryBean.createKeyStore(), "Creating a KeyStore with an incorrect password should throw an exception");
    }
}