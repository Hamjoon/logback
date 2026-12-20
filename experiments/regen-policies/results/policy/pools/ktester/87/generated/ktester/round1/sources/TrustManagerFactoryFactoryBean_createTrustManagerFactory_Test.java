package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import java.security.Provider;
import java.security.Security;

@ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_createTrustManagerFactory_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TrustManagerFactoryFactoryBean factoryBean;

    @BeforeEach
    void setupBeforeEach() {
        // a new bean for every test guarantees isolation
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and make sure no state leaks between tests
        factoryBean = null;
    }

    private static Stream<Arguments> providerNullSuccessProvider() {
        // SunX509 is a standard algorithm present on all Oracle/OpenJDK distributions
        return Stream.of(Arguments.of("SunX509"));
    }

    private static Stream<Arguments> providerNonNullSuccessProvider() {
        // SunJSSE is the default JSSE provider on Oracle/OpenJDK
        return Stream.of(Arguments.of("SunX509", "SunJSSE"));
    }

    /**
     * Checks whether a provider with the given name is registered in the current
     * JVM.  Used to guard tests that rely on a concrete provider such as {@code SunJSSE}.
     */
    private static boolean isProviderAvailable(String providerName) {
        Provider[] providers = Security.getProviders();
        return providers != null && Stream.of(providers).anyMatch(p -> p.getName().equals(providerName));
    }

    @Test
    void whenNoAlgorithmOrProviderSet_thenDefaultFactoryIsCreated() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given – factoryBean is freshly instantiated (no algorithm / provider)
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "Factory should never be null when using defaults");
        // The default algorithm is defined by the JDK; we verify that the
        // returned instance uses that algorithm.
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory should be the default one");
    }

    @Test
    void whenExplicitAlgorithmSet_thenFactoryUsesThatAlgorithm() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        // could be any, using default for safety
        String explicitAlg = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(explicitAlg);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf);
        assertEquals(explicitAlg, tmf.getAlgorithm(), "Factory should honour the explicitly set algorithm");
    }

    @Test
    void whenExplicitProviderSet_thenFactoryUsesThatProvider() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given – obtain a provider that is guaranteed to exist on the current JDK
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf);
        assertEquals(providerName, tmf.getProvider().getName(), "Factory should honour the explicitly set provider");
    }

    @Test
    void whenBothAlgorithmAndProviderSet_thenFactoryUsesBoth() throws NoSuchProviderException, NoSuchAlgorithmException {
        // given
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(algorithm);
        String provider = defaultFactory.getProvider().getName();
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf);
        assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm should match the explicitly set value");
        assertEquals(provider, tmf.getProvider().getName(), "Provider should match the explicitly set value");
    }

    /**
     * 1. Provider null branch – successful creation **
     */
    @ParameterizedTest(name = "[{index}] algorithm={0}")
    @MethodSource("providerNullSuccessProvider")
    void providerNullBranch_successfulCreation(String algorithm) throws Exception {
        // given
        factoryBean.setAlgorithm(algorithm);
        // provider is left null (default)
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "TrustManagerFactory must not be null");
        assertEquals(algorithm, tmf.getAlgorithm(), "Factory must be created with the supplied algorithm");
    }

    /**
     * 2. Provider non‑null branch – successful creation **
     */
    @ParameterizedTest(name = "[{index}] algorithm={0}, provider={1}")
    @MethodSource("providerNonNullSuccessProvider")
    void providerNonNullBranch_successfulCreation(String algorithm, String provider) throws Exception {
        // Guard against environments where the requested provider does not exist
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        // given
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        // when
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        // then
        assertNotNull(tmf, "TrustManagerFactory must not be null");
        assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm should match the supplied value");
        assertEquals(provider, tmf.getProvider().getName(), "Provider should match the supplied value");
    }

    /**
     * 3. Provider non‑null branch – NoSuchAlgorithmException **
     */
    @Test
    void providerNonNullBranch_noSuchAlgorithmException() {
        // given – a valid provider but an unknown algorithm
        String algorithm = "NonExistentAlgo";
        String provider = "SunJSSE";
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for unknown algorithm");
    }

    /**
     * 4. Provider non‑null branch – NoSuchProviderException **
     */
    @Test
    void providerNonNullBranch_noSuchProviderException() {
        // given – a known algorithm but an unknown provider
        String algorithm = "SunX509";
        String provider = "NonExistentProvider";
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        // when / then
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for unknown provider");
    }

    /**
     * 5. Algorithm null – NullPointerException (provider null) **
     */
    @Test
    void algorithmNullProviderNull_NullPointerException() {
        // given – both algorithm and provider are null (default state)
        factoryBean.setAlgorithm(null);
        factoryBean.setProvider(null);
        // when / then
        assertThrows(NullPointerException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NullPointerException when algorithm is null");
    }

    /**
     * 6. Provider null branch – NoSuchAlgorithmException **
     */
    @Test
    void providerNullBranch_noSuchAlgorithmException() {
        // given – null provider and an unsupported algorithm
        factoryBean.setAlgorithm("NonExistentAlgo");
        factoryBean.setProvider(null);
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for unsupported algorithm");
    }

    /**
     * 7. Empty algorithm string – NoSuchAlgorithmException **
     */
    @Test
    void emptyAlgorithmString_NoSuchAlgorithmException() {
        // given – empty algorithm, provider left null
        factoryBean.setAlgorithm("");
        factoryBean.setProvider(null);
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for empty algorithm string");
    }

    /**
     * 8. Empty provider string – NoSuchProviderException **
     */
    @Test
    void emptyProviderString_NoSuchProviderException() {
        // given – valid algorithm, empty provider string
        factoryBean.setAlgorithm("SunX509");
        factoryBean.setProvider("");
        // when / then
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for empty provider string");
    }

    /**
     * 9. Both algorithm and provider empty – NoSuchAlgorithmException **
     */
    @Test
    void bothEmptyStrings_NoSuchAlgorithmException() {
        // given – both values are empty strings
        factoryBean.setAlgorithm("");
        factoryBean.setProvider("");
        // when / then
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException when both algorithm and provider are empty");
    }

    /**
     * 10. Algorithm null – provider non‑null – NullPointerException **
     */
    @Test
    void algorithmNullProviderNonNull_NullPointerException() {
        // given – algorithm null, provider set to a valid name
        String provider = "SunJSSE";
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        factoryBean.setAlgorithm(null);
        factoryBean.setProvider(provider);
        // when / then
        assertThrows(NullPointerException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NullPointerException when algorithm is null even if provider is supplied");
    }
}
