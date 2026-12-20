package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.KeyStore;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.io.File;
import java.io.FileOutputStream;

@ExtendWith(MockitoExtension.class)
class KeyStoreFactoryBean_setPassword_Test {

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
        // Help GC and avoid accidental reuse between tests.
        factoryBean = null;
    }

    /**
     * Supplies the different password values required by the
     * {@code setPassword_basicFunctionality} test.
     *
     * @return a stream of {@link Arguments} where the first element is the
     *         password passed to {@code setPassword} and the second element is
     *         the expected value returned by {@code getPassword}.
     */
    private static Stream<Arguments> providePasswordValues() {
        return Stream.of(// typical non‑empty password
        Arguments.of("mySecret123", "mySecret123"), // empty string
        Arguments.of("", ""), // null (clears the password) – the bean returns the default password
        Arguments.of(null, SSL.DEFAULT_KEYSTORE_PASSWORD), // Unicode characters and emoji
        Arguments.of("パスワード🔐", "パスワード🔐"), // leading and trailing spaces preserved
        Arguments.of("   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "));
    }

    /**
     * Verifies that {@code setPassword} stores the supplied value and that the
     * same value can be retrieved via {@code getPassword}.
     */
    @Test
    void setPasswordShouldStoreProvidedValue() {
        // GIVEN
        String expectedPassword = "mySecretPassword";
        // WHEN
        factoryBean.setPassword(expectedPassword);
        // THEN
        assertEquals(expectedPassword, factoryBean.getPassword(), "Password set via setPassword should be returned by getPassword");
    }

    /**
     * Ensures that a keystore can be created when a password is supplied.
     * The keystore resource used here is the standard JKS test keystore that
     * ships with Logback's test suite.
     */
    @Test
    void createKeyStoreShouldRespectPassword() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Build a minimal JKS keystore in a temporary file.
        // -----------------------------------------------------------------
        File tempFile = File.createTempFile("test-keystore", ".jks");
        tempFile.deleteOnExit();
        // The default password used by Logback's SSL utilities.
        char[] pwd = SSL.DEFAULT_KEYSTORE_PASSWORD.toCharArray();
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        // initialise an empty keystore
        ks.load(null, pwd);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            ks.store(fos, pwd);
        }
        // -----------------------------------------------------------------
        // 2️⃣  Configure the factory bean.
        // -----------------------------------------------------------------
        factoryBean.setLocation(tempFile.getAbsolutePath());
        factoryBean.setPassword(SSL.DEFAULT_KEYSTORE_PASSWORD);
        // -----------------------------------------------------------------
        // 3️⃣  Exercise the method under test.
        // -----------------------------------------------------------------
        KeyStore loaded = factoryBean.createKeyStore();
        // -----------------------------------------------------------------
        // 4️⃣  Verify the result.
        // -----------------------------------------------------------------
        assertNotNull(loaded, "createKeyStore should return a non‑null KeyStore when the correct password is provided");
    }

    /**
     * Parameterised test that covers a variety of password inputs:
     * <ul>
     *   <li>regular non‑empty string</li>
     *   <li>empty string</li>
     *   <li>{@code null}</li>
     *   <li>Unicode characters and emojis</li>
     *   <li>leading/trailing whitespace</li>
     * </ul>
     * The expectation for each case is that {@link KeyStoreFactoryBean#getPassword()}
     * returns exactly the value supplied to {@code setPassword}.
     */
    @ParameterizedTest(name = "[{index}] setPassword({0}) → getPassword() returns {1}")
    @MethodSource("providePasswordValues")
    void setPassword_basicFunctionality(String inputPassword, String expectedPassword) {
        // WHEN
        factoryBean.setPassword(inputPassword);
        // THEN
        assertEquals(expectedPassword, factoryBean.getPassword(), "Password retrieved via getPassword() must match the value passed to setPassword()");
    }
}
