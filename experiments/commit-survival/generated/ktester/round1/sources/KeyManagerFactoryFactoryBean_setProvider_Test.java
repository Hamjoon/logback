package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_setProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    /**
     * Supplies the arguments for {@link #setProviderBasicFunctionality(String, String)}.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// typical provider name
        Arguments.of("SunJSSE", "SunJSSE"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // special characters
        Arguments.of("My-Prov!@#", "My-Prov!@#"));
    }

    /**
     * Supplies the arguments for {@link #setProviderWhitespaceHandling(String, String)}.
     */
    private static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(// three spaces
        Arguments.of("   ", "   "), // leading and trailing spaces preserved
        Arguments.of("  Provider  ", "  Provider  "), // tab character at the beginning
        Arguments.of("\tProvider", "\tProvider"), // newline character at the beginning
        Arguments.of("\nProvider", "\nProvider"));
    }

    /**
     * Helper that makes invisible characters (tab, newline) visible in assertion
     * messages, aiding debugging.
     */
    private static String escapeVisible(String s) {
        if (s == null) {
            return "null";
        }
        return s.replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    @Test
    void setProviderShouldStoreValue() {
        // given
        String expectedProvider = "SunJSSE";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
    }

    @Test
    void createKeyManagerFactoryShouldRespectExplicitProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        // given
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        KeyManagerFactory defaultFactory = KeyManagerFactory.getInstance(algorithm);
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(providerName);
        // when
        KeyManagerFactory createdFactory = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(createdFactory, "Factory should not be null");
        assertEquals(providerName, createdFactory.getProvider().getName(), "Factory provider should match the provider set via setProvider");
    }

    @Test
    void createKeyManagerFactoryShouldWorkWithNullProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        // given
        // Explicitly set provider to null to exercise the default‑provider path.
        factoryBean.setProvider(null);
        factoryBean.setAlgorithm(KeyManagerFactory.getDefaultAlgorithm());
        // when
        KeyManagerFactory createdFactory = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(createdFactory, "Factory should be created even when provider is null");
        // Provider may be the default one; we only assert that no exception was thrown.
    }

    /**
     * Parameterised test covering the *basic functionality* group.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the value passed to {@code setProvider}</li>
     *   <li>the expected result of {@code getProvider}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] setProvider({0}) → getProvider() == {1}")
    @MethodSource("basicFunctionalityProvider")
    void setProviderBasicFunctionality(String inputProvider, String expectedProvider) {
        // when
        factoryBean.setProvider(inputProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), () -> "After setProvider(\"" + inputProvider + "\") the stored provider should be " + (expectedProvider == null ? "null" : ("\"" + expectedProvider + "\"")));
    }

    /**
     * Verifies that a second invocation overwrites the value set by the first
     * call. This scenario cannot be expressed with a simple {@code @ParameterizedTest}
     * because it requires two sequential calls.
     */
    @Test
    void setProviderSecondCallOverridesFirst() {
        // first call
        factoryBean.setProvider("First");
        assertEquals("First", factoryBean.getProvider(), "First call should store \"First\"");
        // second call – should replace the previous value
        factoryBean.setProvider("Second");
        assertEquals("Second", factoryBean.getProvider(), "Second call should overwrite the previous provider value");
    }

    /**
     * Parameterised test covering the *whitespace handling* group.
     *
     * The method is expected to store whitespace and control characters unchanged.
     */
    @ParameterizedTest(name = "[{index}] setProvider({0}) → getProvider() == {1}")
    @MethodSource("whitespaceHandlingProvider")
    void setProviderWhitespaceHandling(String inputProvider, String expectedProvider) {
        // when
        factoryBean.setProvider(inputProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), () -> "Whitespace handling failed for input: \"" + escapeVisible(inputProvider) + "\"");
    }
}