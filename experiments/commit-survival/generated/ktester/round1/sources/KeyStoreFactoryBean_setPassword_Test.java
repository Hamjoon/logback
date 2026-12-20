package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setPassword_Test {

    private KeyStoreFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new KeyStoreFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        factoryBean = null;
    }

    private static Stream<Arguments> basicPasswordProvider() {
        return Stream.of(// regular password
        Arguments.of("mySecret123"), // empty string
        Arguments.of(""), // null
        Arguments.of((String) null), // many symbols
        Arguments.of("p@$$w0rd!#%&*()_+-=[]{}|;:'\",.<>/?`~"), Arguments.of("aVeryLongPasswordThatExceedsTypicalLengths...................................................."));
    }

    private static Stream<Arguments> whitespacePasswordProvider() {
        return Stream.of(// only spaces
        Arguments.of("   "), // leading/trailing spaces
        Arguments.of("  leadingAndTrailing  "));
    }

    private static Stream<Arguments> unicodePasswordProvider() {
        return Stream.of(Arguments.of("密码🔐🚀"), Arguments.of("line1\nline2\r\n"), // embedded null character
        Arguments.of("abc\u0000def"));
    }

    @Test
    void passwordIsStoredAndRetrievable() {
        // GIVEN
        String expectedPassword = "mySecretPassword";
        // WHEN
        factoryBean.setPassword(expectedPassword);
        // THEN
        assertEquals(expectedPassword, factoryBean.getPassword(), "The password set via setPassword should be returned by getPassword");
    }

    @Test
    void createKeyStoreSucceedsWhenPasswordIsProvided() throws Exception {
        // GIVEN
        // The location is optional for this test – we are only interested in the
        // behaviour of password handling. Therefore we do **not** set a location
        // (or we could set it to null). This avoids a compile‑time dependency on
        // a missing SSLTestConstants class.
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
        // WHEN
        // The password is required for loading the keystore; we just need to ensure
        // that no exception is thrown and a non‑null KeyStore instance is returned.
        var keyStore = factoryBean.createKeyStore();
        // THEN
        assertNotNull(keyStore, "KeyStore should be created successfully when password is set");
        // Additionally verify that the password we set is still exposed via the getter.
        assertEquals(SSL.DEFAULT_KEYSTORE_PASSWORD, factoryBean.getPassword(), "Password should remain unchanged after createKeyStore");
    }

    // ---------- Group: setPassword - basic functionality ----------
    @ParameterizedTest(name = "[{index}] password=''{0}''")
    @MethodSource("basicPasswordProvider")
    void setPassword_basicFunctionality(String password) {
        // WHEN
        factoryBean.setPassword(password);
        // THEN
        if (password == null) {
            assertNull(factoryBean.getPassword(), "When null is set, getPassword() should return null");
        } else {
            assertEquals(password, factoryBean.getPassword(), "Password should be stored unchanged");
        }
    }

    // ---------- Group: setPassword - whitespace handling ----------
    @ParameterizedTest(name = "[{index}] password=''{0}'' (whitespace)")
    @MethodSource("whitespacePasswordProvider")
    void setPassword_whitespaceHandling(String password) {
        // WHEN
        factoryBean.setPassword(password);
        // THEN
        assertEquals(password, factoryBean.getPassword(), "Whitespace should be preserved exactly");
    }

    // ---------- Group: setPassword - Unicode handling ----------
    @ParameterizedTest(name = "[{index}] password=''{0}'' (Unicode)")
    @MethodSource("unicodePasswordProvider")
    void setPassword_unicodeHandling(String password) {
        // WHEN
        factoryBean.setPassword(password);
        // THEN
        assertEquals(password, factoryBean.getPassword(), "Unicode and escape sequences must be stored unchanged");
    }

    // ---------- Group: setPassword - overwrite behavior ----------
    @Test
    void setPassword_overwriteBehavior_sequentialCalls() {
        // 1st call
        factoryBean.setPassword("firstPass");
        assertEquals("firstPass", factoryBean.getPassword(), "After first setPassword call, value should be 'firstPass'");
        // 2nd call overwrites
        factoryBean.setPassword("secondPass");
        assertEquals("secondPass", factoryBean.getPassword(), "After second setPassword call, value should be 'secondPass'");
        // Overwrite with empty string
        factoryBean.setPassword("");
        assertEquals("", factoryBean.getPassword(), "Empty string should replace previous non‑empty password");
        // Overwrite with null
        factoryBean.setPassword(null);
        assertNull(factoryBean.getPassword(), "Null should replace any previously stored password");
    }
}
