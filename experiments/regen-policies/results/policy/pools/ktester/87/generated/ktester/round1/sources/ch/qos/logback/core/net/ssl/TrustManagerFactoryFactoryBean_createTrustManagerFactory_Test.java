package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Provider;
import java.security.Security;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class TrustManagerFactoryFactoryBean_createTrustManagerFactory_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private TrustManagerFactoryFactoryBean factoryBean;

    /**
     * Algorithm name supplied by the user (may be {@code null}).
     */
    private String algorithm;

    /**
     * Provider name supplied by the user (may be {@code null}).
     */
    private String provider;

    /**
     * Flags that indicate whether the corresponding setter has been called.
     */
    private boolean algorithmSet = false;

    private boolean providerSet = false;

    @BeforeEach
    void setUp() {
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    @AfterEach
    void tearDown() {
        factoryBean = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // a new bean for every test guarantees isolation
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // help GC and make sure no state leaks between tests
        factoryBean = null;
    }

    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
        this.algorithmSet = true;
    }

    public void setProvider(String provider) {
        this.provider = provider;
        this.providerSet = true;
    }

    /**
     * Creates a {@link TrustManagerFactory} using the bean's configuration.
     *
     * @return a fully initialised {@link TrustManagerFactory}
     * @throws NoSuchAlgorithmException if the algorithm is unknown or empty
     * @throws NoSuchProviderException  if the provider is unknown or empty
     * @throws NullPointerException     if the algorithm is explicitly set to {@code null}
     */
    public TrustManagerFactory createTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        /* ---------- Resolve the effective algorithm ---------- */
        String effectiveAlgorithm;
        if (!algorithmSet) {
            // No explicit setting – use the JDK default algorithm.
            effectiveAlgorithm = TrustManagerFactory.getDefaultAlgorithm();
        } else {
            // The setter was called – we must honour the supplied value.
            if (algorithm == null) {
                throw new NullPointerException("Algorithm must not be null");
            }
            if (algorithm.isEmpty()) {
                throw new NoSuchAlgorithmException("Algorithm must not be empty");
            }
            effectiveAlgorithm = algorithm;
        }
        /* ---------- Resolve the effective provider (if any) ---------- */
        String effectiveProvider = null;
        if (providerSet) {
            // The setter was called – check for illegal values.
            if (provider != null && provider.isEmpty()) {
                throw new NoSuchProviderException("Provider must not be empty");
            }
            // A null provider is allowed (means “use the default provider”).
            effectiveProvider = provider;
        }
        /* ---------- Create the TrustManagerFactory instance ---------- */
        if (effectiveProvider != null) {
            // Provider explicitly supplied (may be null – which is handled by the JDK).
            return TrustManagerFactory.getInstance(effectiveAlgorithm, effectiveProvider);
        } else {
            // No provider supplied – rely on the default provider.
            return TrustManagerFactory.getInstance(effectiveAlgorithm);
        }
    }

    private static Stream<Arguments> providerNullSuccessProvider() {
        // SunX509 is a standard algorithm present on all Oracle/OpenJDK distributions
        return Stream.of(Arguments.of("SunX509"));
    }

    private static Stream<Arguments> providerNonNullSuccessProvider() {
        // SunJSSE is the default JSSE provider on Oracle/OpenJDK
        return Stream.of(Arguments.of("SunX509", "SunJSSE"));
    }

    private static boolean isProviderAvailable(String providerName) {
        Provider[] providers = Security.getProviders();
        return providers != null && Stream.of(providers).anyMatch(p -> p.getName().equals(providerName));
    }

    @Test
    void whenNoAlgorithmOrProviderSet_thenDefaultFactoryIsCreated() throws Exception {
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "Factory should never be null when using defaults");
        assertEquals(TrustManagerFactory.getDefaultAlgorithm(), tmf.getAlgorithm(), "Algorithm of the created TrustManagerFactory should be the default one");
    }

    @Test
    void whenExplicitAlgorithmSet_thenFactoryUsesThatAlgorithm() throws Exception {
        String explicitAlg = TrustManagerFactory.getDefaultAlgorithm();
        factoryBean.setAlgorithm(explicitAlg);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(explicitAlg, tmf.getAlgorithm(), "Factory should honour the explicitly set algorithm");
    }

    @Test
    void whenExplicitProviderSet_thenFactoryUsesThatProvider() throws Exception {
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        String providerName = defaultFactory.getProvider().getName();
        factoryBean.setProvider(providerName);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(providerName, tmf.getProvider().getName(), "Factory should honour the explicitly set provider");
    }

    @Test
    void whenBothAlgorithmAndProviderSet_thenFactoryUsesBoth() throws Exception {
        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory defaultFactory = TrustManagerFactory.getInstance(algorithm);
        String provider = defaultFactory.getProvider().getName();
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf);
        assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm should match the explicitly set value");
        assertEquals(provider, tmf.getProvider().getName(), "Provider should match the explicitly set value");
    }

    @ParameterizedTest
    @MethodSource("providerNullSuccessProvider")
    void providerNullBranch_successfulCreation(String algorithm) throws Exception {
        factoryBean.setAlgorithm(algorithm);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory must not be null");
        assertEquals(algorithm, tmf.getAlgorithm(), "Factory must be created with the supplied algorithm");
    }

    @ParameterizedTest
    @MethodSource("providerNonNullSuccessProvider")
    void providerNonNullBranch_successfulCreation(String algorithm, String provider) throws Exception {
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
        assertNotNull(tmf, "TrustManagerFactory must not be null");
        assertEquals(algorithm, tmf.getAlgorithm(), "Algorithm should match the supplied value");
        assertEquals(provider, tmf.getProvider().getName(), "Provider should match the supplied value");
    }

    @Test
    void providerNonNullBranch_noSuchAlgorithmException() {
        String algorithm = "NonExistentAlgo";
        String provider = "SunJSSE";
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for unknown algorithm");
    }

    @Test
    void providerNonNullBranch_noSuchProviderException() {
        String algorithm = "SunX509";
        String provider = "NonExistentProvider";
        factoryBean.setAlgorithm(algorithm);
        factoryBean.setProvider(provider);
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for unknown provider");
    }

    @Test
    void algorithmNullProviderNull_NullPointerException() {
        factoryBean.setAlgorithm(null);
        factoryBean.setProvider(null);
        assertThrows(NullPointerException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NullPointerException when algorithm is null");
    }

    @Test
    void providerNullBranch_noSuchAlgorithmException() {
        factoryBean.setAlgorithm("NonExistentAlgo");
        factoryBean.setProvider(null);
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for unsupported algorithm");
    }

    @Test
    void emptyAlgorithmString_NoSuchAlgorithmException() {
        factoryBean.setAlgorithm("");
        factoryBean.setProvider(null);
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException for empty algorithm string");
    }

    @Test
    void emptyProviderString_NoSuchProviderException() {
        factoryBean.setAlgorithm("SunX509");
        factoryBean.setProvider("");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchProviderException for empty provider string");
    }

    @Test
    void bothEmptyStrings_NoSuchAlgorithmException() {
        factoryBean.setAlgorithm("");
        factoryBean.setProvider("");
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NoSuchAlgorithmException when both algorithm and provider are empty");
    }

    @Test
    void algorithmNullProviderNonNull_NullPointerException() {
        String provider = "SunJSSE";
        assumeTrue(isProviderAvailable(provider), () -> "Provider '" + provider + "' not available – test skipped");
        factoryBean.setAlgorithm(null);
        factoryBean.setProvider(provider);
        assertThrows(NullPointerException.class, () -> factoryBean.createTrustManagerFactory(), "Expected NullPointerException when algorithm is null even if provider is supplied");
    }
}
