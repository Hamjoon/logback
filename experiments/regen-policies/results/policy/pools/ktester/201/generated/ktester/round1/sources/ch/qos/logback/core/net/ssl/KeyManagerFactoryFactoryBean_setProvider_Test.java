package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_setProvider_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid state leakage.
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    private static Stream<Arguments> provideTypicalProviderValues() {
        return Stream.of(arguments("SunJSSE", "SunJSSE"), arguments("", ""), arguments(null, null), arguments("   ", "   "), arguments("ProviderWithSpecialChars!@#", "ProviderWithSpecialChars!@#"));
    }

    @Test
    @DisplayName("setProvider should store the supplied provider name")
    void testSetProviderStoresValue() {
        // given
        String expectedProvider = "TestProvider";
        // when
        factoryBean.setProvider(expectedProvider);
        // then
        assertEquals(expectedProvider, factoryBean.getProvider(), "The provider set via setProvider should be returned by getProvider");
    }

    @Test
    @DisplayName("createKeyManagerFactory should honour the provider set via setProvider")
    void testCreateKeyManagerFactoryWithProvider() throws NoSuchAlgorithmException, NoSuchProviderException {
        // given
        // Use the default algorithm and obtain a real provider name from the JDK
        String algorithm = KeyManagerFactory.getDefaultAlgorithm();
        KeyManagerFactory referenceFactory = KeyManagerFactory.getInstance(algorithm);
        String providerName = referenceFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        // ensure algorithm matches the provider
        factoryBean.setAlgorithm(algorithm);
        // when
        KeyManagerFactory createdFactory = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(createdFactory, "Factory should not be null");
        assertEquals(providerName, createdFactory.getProvider().getName(), "Factory's provider should match the one set via setProvider");
    }

    @ParameterizedTest(name = "[{index}] provider=''{0}'' → expected=''{1}''")
    @MethodSource("provideTypicalProviderValues")
    @DisplayName("setProvider stores typical values (including null, empty, whitespace, special chars)")
    void testSetProviderTypicalValues(String inputProvider, String expectedProvider) {
        factoryBean.setProvider(inputProvider);
        assertEquals(expectedProvider, factoryBean.getProvider(), () -> "Expected getProvider() to return " + String.valueOf(expectedProvider));
    }

    @Test
    @DisplayName("Multiple calls to setProvider – later call overwrites earlier value")
    void testSetProviderMultipleCalls() {
        factoryBean.setProvider("FirstProvider");
        assertEquals("FirstProvider", factoryBean.getProvider(), "First call should store 'FirstProvider'");
        factoryBean.setProvider("SecondProvider");
        assertEquals("SecondProvider", factoryBean.getProvider(), "Second call should overwrite with 'SecondProvider'");
    }

    @Test
    @DisplayName("setProvider stores a very long string without truncation")
    void testSetProviderLongString() {
        // Build a string of several thousand characters (e.g., 5000 'a's)
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longProvider = sb.toString();
        factoryBean.setProvider(longProvider);
        assertEquals(longProvider, factoryBean.getProvider(), "The long provider string should be stored unchanged");
    }

    @Test
    @DisplayName("setProvider correctly stores Unicode characters, emojis and CJK ideograms")
    void testSetProviderUnicode() {
        String unicodeProvider = "提供者🚀🌟漢字";
        factoryBean.setProvider(unicodeProvider);
        assertEquals(unicodeProvider, factoryBean.getProvider(), "Unicode provider string should be stored unchanged");
    }

    @Test
    @DisplayName("setProvider preserves control characters (newline, carriage return, tab)")
    void testSetProviderControlCharacters() {
        String controlProvider = "Line1\nLine2\rTab\tEnd";
        factoryBean.setProvider(controlProvider);
        assertEquals(controlProvider, factoryBean.getProvider(), "Control characters should be preserved exactly");
    }

    @Test
    @DisplayName("setProvider stores alphanumeric mixed‑case strings unchanged")
    void testSetProviderNumericAndMixedCase() {
        String mixedProvider = "Provider123ABCdef";
        factoryBean.setProvider(mixedProvider);
        assertEquals(mixedProvider, factoryBean.getProvider(), "Mixed‑case alphanumeric provider should be stored unchanged");
    }

    @Test
    @DisplayName("setProvider preserves leading and trailing spaces")
    void testSetProviderPreserveLeadingTrailingSpaces() {
        String spacedProvider = "  leadingAndTrailing  ";
        factoryBean.setProvider(spacedProvider);
        assertEquals(spacedProvider, factoryBean.getProvider(), "Leading and trailing spaces must not be trimmed");
    }

    @Test
    @DisplayName("setProvider does not affect the algorithm property")
    void testSetProviderNoSideEffectOnAlgorithm() {
        // Capture the algorithm before calling setProvider (default is null)
        String algorithmBefore = factoryBean.getAlgorithm();
        factoryBean.setProvider("SomeProvider");
        // The algorithm should remain exactly as it was before
        assertEquals(algorithmBefore, factoryBean.getAlgorithm(), "Calling setProvider must not modify the algorithm field");
    }
}
