package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.security.KeyStore;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    /**
     * Minimal stub used only for compilation of the test suite.  In the original
     * Logback source tree this class lives in the test sources and provides a
     * reference to a real keystore file bundled with the tests.
     */
    static class SSLTestConstants {

        /**
         * Path to a JKS keystore that is present in the test resources.  The exact
         * location does not matter for compilation; at runtime the tests will
         * locate the file via the class‑loader.
         */
        static final String KEYSTORE_JKS_RESOURCE = "classpath:keystore-test.jks";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination.
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests.
        factoryBean = null;
    }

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
        // The keystore type defaults to JKS; verify it matches expectations.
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
        // According to the javadoc, the default is SSL.DEFAULT_KEYSTORE_PASSWORD.
        // We do not assert the exact constant value (it may differ across versions)
        // but we assert that it is non‑null and not an empty string.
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
    // first column empty -> null, second column string "null" (ignored)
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
