package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import javax.net.ssl.KeyManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyManagerFactoryFactoryBean_createKeyManagerFactory_Test {

    private KeyManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test contamination
        factoryBean = new KeyManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – helps the GC in long test suites
        factoryBean = null;
    }

    private static Stream<Arguments> providerNullBranchProvider() {
        // Using SunX509 which is guaranteed to exist on standard JDKs
        return Stream.of(arguments("SunX509"));
    }

    private static Stream<Arguments> nullAlgorithmProvider() {
        // First case: provider null, second case: provider non‑null (use a known provider)
        String providerName;
        try {
            // Retrieve a real provider name to avoid false failures
            providerName = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).getProvider().getName();
        } catch (Exception e) {
            // Fallback – the test will still be valid because the provider is irrelevant when algorithm is null
            providerName = null;
        }
        return Stream.of(arguments((String) null), arguments(providerName));
    }

    /**
     * Verify that the factory creates a non‑null {@link KeyManagerFactory}
     * when no algorithm or provider is supplied (defaults are used).
     */
    @Test
    void testDefaults() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given – factoryBean is freshly instantiated (default state)
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created with defaults");
    }

    /**
     * Verify that an explicit algorithm (the default algorithm) works.
     */
    @Test
    void testExplicitAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(defaultAlg);
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created with explicit algorithm");
        assertEquals(defaultAlg, kmf.getAlgorithm(), "The algorithm of the created factory should match the one set");
    }

    /**
     * Verify that an explicit provider works when the provider name is valid.
     */
    @Test
    void testExplicitProvider() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String defaultAlg = KeyManagerFactory.getDefaultAlgorithm();
        KeyManagerFactory reference = KeyManagerFactory.getInstance(defaultAlg);
        String providerName = reference.getProvider().getName();
        factoryBean.setProvider(providerName);
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created with explicit provider");
        assertEquals(providerName, kmf.getProvider().getName(), "The provider of the created factory should match the one set");
    }

    /**
     * Verify that an unknown algorithm results in {@link NoSuchAlgorithmException}.
     */
    @Test
    void testInvalidAlgorithmThrows() {
        // given
        factoryBean.setAlgorithm("non.existent.Algorithm");
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createKeyManagerFactory(), "Creating with an unknown algorithm should throw NoSuchAlgorithmException");
    }

    /**
     * Verify that an unknown provider results in {@link NoSuchProviderException}.
     */
    @Test
    void testInvalidProviderThrows() {
        // given
        factoryBean.setProvider("non.existent.Provider");
        // when / then
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createKeyManagerFactory(), "Creating with an unknown provider should throw NoSuchProviderException");
    }

    /**
     * Parameterized test for the *Provider null branch*.
     *
     * <p>When the provider is {@code null} but a valid algorithm is supplied,
     * the method must call {@code KeyManagerFactory.getInstance(String)} and
     * return a non‑null instance.
     */
    @ParameterizedTest(name = "[{index}] algorithm={0}")
    @MethodSource("providerNullBranchProvider")
    void testProviderNullBranch(String algorithm) throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        factoryBean.setAlgorithm(algorithm);
        // provider is left as null (default)
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created when provider is null");
        assertEquals(algorithm, kmf.getAlgorithm(), "Algorithm of the created factory should match the supplied value");
    }

    /**
     * Parameterized test for the *Null algorithm* group.
     *
     * <p>Both cases (provider null and provider non‑null) are expected to throw
     * {@link NullPointerException} because {@code KeyManagerFactory.getInstance(null, …)}
     * validates its first argument.
     */
    @ParameterizedTest(name = "[{index}] provider={0}")
    @MethodSource("nullAlgorithmProvider")
    void testNullAlgorithmThrows(String provider) {
        // given
        // algorithm remains null (default)
        if (provider != null) {
            factoryBean.setProvider(provider);
        }
        // when / then
        assertThrows(NullPointerException.class, () -> factoryBean.createKeyManagerFactory(), "Calling with a null algorithm should throw NullPointerException");
    }

    /**
     * Parameterized test for the *Null algorithm* group.
     *
     * <p>When the algorithm is {@code null}, the factory should fall back to the
     * default algorithm defined by {@link KeyManagerFactory#getDefaultAlgorithm()}.
     * This behaviour is verified for both a {@code null} provider and a
     * concrete provider.
     */
    @ParameterizedTest(name = "[{index}] provider={0}")
    @MethodSource("nullAlgorithmProvider")
    void testNullAlgorithmUsesDefault(String provider) throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        // algorithm remains null (default)
        if (provider != null) {
            factoryBean.setProvider(provider);
        }
        // when
        KeyManagerFactory kmf = factoryBean.createKeyManagerFactory();
        // then
        assertNotNull(kmf, "KeyManagerFactory should be created when algorithm is null");
        String expectedAlg = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals(expectedAlg, kmf.getAlgorithm(), "When algorithm is null the factory should use the default algorithm");
        if (provider != null) {
            assertEquals(provider, kmf.getProvider().getName(), "When a provider is set it should be used for the created factory");
        }
    }

    /**
     * Parameterized test for the *Null algorithm* group.
     *
     * <p>Both cases (provider null and provider non‑null) are expected to **not**
     * throw an exception because the factory falls back to the default algorithm.
     */
    @ParameterizedTest(name = "[{index}] provider={0}")
    @MethodSource("nullAlgorithmProvider")
    void testNullAlgorithmDoesNotThrow(String provider) {
        // given
        // algorithm remains null (default)
        if (provider != null) {
            factoryBean.setProvider(provider);
        }
        // when / then
        assertDoesNotThrow(() -> factoryBean.createKeyManagerFactory(), "Calling with a null algorithm should not throw an exception");
    }
}
