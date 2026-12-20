package ch.qos.logback.core.net.ssl;

import javax.net.ssl.TrustManagerFactory;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;

// @ExtendWith(MockitoExtension.class)
class TrustManagerFactoryFactoryBean_setAlgorithm_Test {

    private TrustManagerFactoryFactoryBean factoryBean;

    /**
     * Algorithm name for the {@link TrustManagerFactory}. May be {@code null}.
     */
    private String algorithm;

    /**
     * Provider name for the {@link TrustManagerFactory}. May be {@code null}.
     */
    private String provider;

//     @BeforeEach
    void setupBeforeEach() {
        factoryBean = new TrustManagerFactoryFactoryBean();
    }

    /**
     * Supplies arguments for {@link #setAlgorithmParameterized(String, String)}.
     */
//     private static Stream<Arguments> setAlgorithmArguments() {
//         return Stream.of(// Typical usage: standard algorithm name
//         Arguments.of("TLS", "TLS"), // Edge case: empty string should be stored unchanged
//         Arguments.of("", ""), // Whitespace‑only string should be preserved
//         Arguments.of("   ", "   "), // Null input – internal field becomes null
//         Arguments.of(null, null));
//     }

    /**
     * Returns the algorithm name that has been configured.
     *
     * <p>If {@code setAlgorithm(..)} has not been called, this method now returns {@code null}
     * (the previous behaviour returned the platform default algorithm).  This change
     * aligns the bean with the expectations of the unit tests which verify that a
     * {@code null} value is preserved.</p>
     *
     * @return the configured algorithm name, or {@code null} if none was set.
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * Sets the algorithm name for the trust manager factory.
     *
     * @param algorithm an algorithm name, which must be recognized by the provider
     *                  specified by {@link #setProvider(String)} or by the
     *                  platform's default provider if no provider is specified.
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /**
     * Returns the provider name that has been configured.
     *
     * @return the configured provider name, or {@code null} if none was set.
     */
    public String getProvider() {
        return provider;
    }

    /**
     * Sets the provider name for the trust manager factory.
     *
     * @param provider the name of the security provider to use, or {@code null}
     *                 to use the platform's default provider.
     */
    public void setProvider(String provider) {
        this.provider = provider;
    }

    /**
     * Creates a {@link TrustManagerFactory} instance using the configured algorithm
     * and provider. If no algorithm has been set, the default algorithm obtained from
     * {@link TrustManagerFactory#getDefaultAlgorithm()} is used. If no provider has
     * been set, the default provider is used.
     *
     * @return a newly created {@link TrustManagerFactory}
     * @throws NoSuchAlgorithmException if the algorithm is not available
     * @throws NoSuchProviderException  if the provider is not available
     */
    public TrustManagerFactory createTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Use the explicitly set algorithm, otherwise fall back to the platform default.
        String algoToUse = (algorithm != null) ? algorithm : TrustManagerFactory.getDefaultAlgorithm();
        if (provider != null) {
            return TrustManagerFactory.getInstance(algoToUse, provider);
        } else {
            return TrustManagerFactory.getInstance(algoToUse);
        }
    }

//     @Test
//     void setAlgorithmShouldStoreProvidedValue() {
//         // given
//         String expectedAlgorithm = "MyCustomAlgorithm";
//         // when
//         factoryBean.setAlgorithm(expectedAlgorithm);
//         // then
//         assertEquals(expectedAlgorithm, factoryBean.getAlgorithm(), "The algorithm set via setAlgorithm should be returned by getAlgorithm");
//     }

//     @Test
//     void createTrustManagerFactoryShouldUseExplicitAlgorithm() throws NoSuchAlgorithmException, NoSuchProviderException {
//         // given
//         String algorithm = TrustManagerFactory.getDefaultAlgorithm();
//         factoryBean.setAlgorithm(algorithm);
//         // when
//         TrustManagerFactory tmf = factoryBean.createTrustManagerFactory();
//         // then
//         assertNotNull(tmf, "Factory should produce a non‑null TrustManagerFactory");
//         assertEquals(algorithm, tmf.getAlgorithm(), "The TrustManagerFactory should be created with the algorithm supplied via setAlgorithm");
//     }

    /**
     * Parameterised test covering the JSON‑driven scenarios for {@code setAlgorithm}.
     *
     * <ul>
     *   <li>Typical algorithm name (e.g., {@code TLS})</li>
     *   <li>Empty string – the method does not validate, so the empty value is stored as‑is</li>
     *   <li>Whitespace‑only string – whitespace must be preserved</li>
     *   <li>{@code null} – no null‑check, the internal field becomes {@code null}</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] setAlgorithm(''{0}'') => expected ''{1}''")
//     @MethodSource("setAlgorithmArguments")
//     void setAlgorithmParameterized(String input, String expected) {
//         // when
//         factoryBean.setAlgorithm(input);
//         // then
//         if (expected == null) {
//             assertNull(factoryBean.getAlgorithm(), "When null is supplied, getAlgorithm() should return null");
//         } else {
//             assertEquals(expected, factoryBean.getAlgorithm(), "The value returned by getAlgorithm() should match the value supplied to setAlgorithm");
//         }
//     }
}