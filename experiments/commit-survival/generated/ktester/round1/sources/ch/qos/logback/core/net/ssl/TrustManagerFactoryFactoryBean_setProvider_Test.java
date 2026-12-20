package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setProvider_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
        factoryBean = null;
    }

    /**
     * Supplies a range of values for {@link #testSetProviderStoresValue}.
     */
    static Stream<Arguments> providerValueProvider() {
        // 1 KB of 'a'
        String longString = "a".repeat(1024);
        return Stream.of(// typical non‑null provider
        Arguments.of("SunJSSE", "SunJSSE"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace‑only string
        Arguments.of("   ", "   "), // string containing a newline character
        Arguments.of("Provider\nName", "Provider\nName"), // string with various punctuation symbols
        Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+"), // non‑ASCII Unicode characters
        Arguments.of("提供者", "提供者"), // very long string
        Arguments.of(longString, longString));
    }

    /**
     * Verify that a valid provider name set via {@code setProvider(String)} is honoured
     * when creating the {@link TrustManagerFactory}.
     */
    @Test
    void testSetProviderWithValidName() throws NoSuchAlgorithmException, NoSuchProviderException {
        // given: a TrustManagerFactory instance to obtain a known good provider name
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        // when: the provider name is set on the factory bean
        factoryBean.setProvider(providerName);
        TrustManagerFactory createdFactory = factoryBean.createTrustManagerFactory();
        // then: a non‑null TrustManagerFactory is returned and its provider matches the set name
        assertNotNull(createdFactory, "Factory should not be null");
        assertEquals(providerName, createdFactory.getProvider().getName(), "Provider name should match the one set via setProvider");
    }

    /**
     * Verify that an unknown provider name results in a {@link NoSuchProviderException}
     * when {@code createTrustManagerFactory()} is invoked.
     */
    @Test
    void testSetProviderWithInvalidNameThrows() {
        // given: an obviously invalid provider name
        String bogusProvider = "this.provider.does.not.exist";
        // when: the bogus provider is set
        factoryBean.setProvider(bogusProvider);
        // then: creating the TrustManagerFactory should fail with NoSuchProviderException
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for an unknown provider");
    }

    /**
     * Parameterised test that verifies {@code setProvider} stores the exact value
     * supplied (including empty, whitespace, special characters, Unicode and null).
     */
    @ParameterizedTest(name = "setProvider(''{0}'') → getProvider() == ''{1}''")
    @MethodSource("providerValueProvider")
    void testSetProviderStoresValue(String input, String expected) {
        // when: the provider is set
        factoryBean.setProvider(input);
        // then: the getter returns exactly what was set
        assertEquals(expected, factoryBean.getProvider(), "getProvider() should return the value assigned via setProvider");
    }

    /**
     * Verifies that a second call to {@code setProvider} overwrites the previously
     * stored value.
     */
    @Test
    void testSetProviderOverwrite() {
        // first assignment
        factoryBean.setProvider("ProviderA");
        assertEquals("ProviderA", factoryBean.getProvider(), "Initial provider should be 'ProviderA'");
        // second assignment – should replace the first one
        factoryBean.setProvider("ProviderB");
        assertEquals("ProviderB", factoryBean.getProvider(), "After overwriting, provider should be 'ProviderB'");
    }
}
