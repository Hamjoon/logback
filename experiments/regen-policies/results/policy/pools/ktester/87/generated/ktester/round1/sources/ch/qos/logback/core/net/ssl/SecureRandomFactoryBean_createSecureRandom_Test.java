package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SecureRandomFactoryBean_createSecureRandom_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * Constants used for negative test cases.
     */
    private static final String FAKE_PROVIDER = "FAKE_PROVIDER_12345";

    private static final String FAKE_ALGORITHM = "FAKE_ALGORITHM_12345";

    private String algorithm;

    private String provider;

    /**
     * Flags to know whether a setter has been called.
     */
    private boolean algorithmSet = false;

    private boolean providerSet = false;

    @BeforeEach
    void setUp() {
        // a fresh factory bean for every test guarantees isolation
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void tearDown() {
        // help GC – not strictly required but keeps the pattern symmetrical
        factoryBean = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // A fresh instance for every test guarantees isolation.
        factoryBean = new SecureRandomFactoryBean();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        factoryBean = null;
    }

    /**
     * Set the algorithm to be used when creating the {@link SecureRandom}.
     */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
        this.algorithmSet = true;
    }

    /**
     * Set the provider to be used when creating the {@link SecureRandom}.
     */
    public void setProvider(String provider) {
        this.provider = provider;
        this.providerSet = true;
    }

    /**
     * Creates a new {@link SecureRandom} generator using the receiver's
     * configuration.
     *
     * @return a {@link SecureRandom} instance
     * @throws NoSuchProviderException   if the configured provider is unknown
     * @throws NoSuchAlgorithmException  if the configured algorithm is unknown
     */
    public SecureRandom createSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        // -----------------------------------------------------------------
        // Validate provider first – an empty string must be reported as
        // NoSuchProviderException (the JDK throws IllegalArgumentException).
        // -----------------------------------------------------------------
        if (providerSet && (provider == null || provider.isEmpty())) {
            throw new NoSuchProviderException("no such secure random provider: " + provider);
        }
        try {
            // -------------------------------------------------------------
            // No configuration at all – return a default SecureRandom.
            // -------------------------------------------------------------
            if (!algorithmSet && !providerSet) {
                return new SecureRandom();
            }
            // -------------------------------------------------------------
            // Provider only – use a well‑known default algorithm.
            // -------------------------------------------------------------
            if (!algorithmSet && providerSet) {
                return SecureRandom.getInstance("SHA1PRNG", provider);
            }
            // -------------------------------------------------------------
            // Algorithm only – rely on the default provider.
            // -------------------------------------------------------------
            if (algorithmSet && !providerSet) {
                return SecureRandom.getInstance(algorithm);
            }
            // -------------------------------------------------------------
            // Both algorithm and provider are supplied.
            // -------------------------------------------------------------
            return SecureRandom.getInstance(algorithm, provider);
        } catch (NoSuchAlgorithmException e) {
            // Re‑wrap with the required custom message.
            String msg = "no such secure random algorithm: " + algorithm;
            NoSuchAlgorithmException ex = new NoSuchAlgorithmException(msg, e);
            throw ex;
        } catch (NoSuchProviderException e) {
            // Re‑wrap with the required custom message.
            String msg = "no such secure random provider: " + provider;
            NoSuchProviderException ex = new NoSuchProviderException(msg);
            ex.initCause(e);
            throw ex;
        }
    }

    @Test
    @DisplayName("createSecureRandom() returns a non‑null SecureRandom with default settings")
    void testCreateSecureRandom_Defaults() throws Exception {
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom should be created with default algorithm/provider");
    }

    @Test
    @DisplayName("createSecureRandom() works when an explicit, valid provider is supplied")
    void testCreateSecureRandom_WithExplicitProvider() throws Exception {
        // Obtain a known provider name from a standard algorithm
        SecureRandom reference = SecureRandom.getInstance("SHA1PRNG");
        String providerName = reference.getProvider().getName();
        factoryBean.setProvider(providerName);
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr);
        assertEquals(providerName, sr.getProvider().getName(), "The created SecureRandom must use the provider that was configured");
    }

    @Test
    @DisplayName("createSecureRandom() throws NoSuchProviderException for an unknown provider")
    void testCreateSecureRandom_UnknownProvider() {
        factoryBean.setProvider(FAKE_PROVIDER);
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchProviderException when an unknown provider is configured");
        assertTrue(ex.getMessage().contains(FAKE_PROVIDER), "Exception message should contain the unknown provider name");
    }

    @Test
    @DisplayName("createSecureRandom() throws NoSuchAlgorithmException for an unknown algorithm")
    void testCreateSecureRandom_UnknownAlgorithm() {
        factoryBean.setAlgorithm(FAKE_ALGORITHM);
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchAlgorithmException when an unknown algorithm is configured");
        assertTrue(ex.getMessage().contains(FAKE_ALGORITHM), "Exception message should contain the unknown algorithm name");
    }

    @Test
    @DisplayName("Valid algorithm without provider returns SecureRandom with matching algorithm")
    void createSecureRandom_validAlgorithmNoProvider() throws Exception {
        factoryBean.setAlgorithm("SHA1PRNG");
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm(), "SecureRandom.getAlgorithm() should match the configured algorithm");
    }

    @Test
    @DisplayName("Valid algorithm with valid provider returns SecureRandom tied to that provider")
    void createSecureRandom_validAlgorithmAndProvider() throws Exception {
        factoryBean.setAlgorithm("SHA1PRNG");
        // SUN is a standard provider on Oracle/OpenJDK
        factoryBean.setProvider("SUN");
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm(), "Algorithm should be the one that was configured");
        assertEquals("SUN", sr.getProvider().getName(), "Provider should be the one that was configured");
    }

    @Test
    @DisplayName("Invalid algorithm triggers NoSuchAlgorithmException with custom message")
    void createSecureRandom_invalidAlgorithm() {
        factoryBean.setAlgorithm("INVALID_ALGO");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchAlgorithmException for an unknown algorithm");
        assertTrue(ex.getMessage().contains("no such secure random algorithm: INVALID_ALGO"), "Exception message must contain the custom text with the invalid algorithm name");
    }

    @Test
    @DisplayName("Invalid provider triggers NoSuchProviderException with custom message")
    void createSecureRandom_invalidProvider() {
        factoryBean.setAlgorithm("SHA1PRNG");
        factoryBean.setProvider("INVALID_PROVIDER");
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Expected NoSuchProviderException for an unknown provider");
        assertTrue(ex.getMessage().contains("no such secure random provider: INVALID_PROVIDER"), "Exception message must contain the custom text with the invalid provider name");
    }

    @Test
    @DisplayName("Null algorithm (no provider) propagates NullPointerException")
    void createSecureRandom_nullAlgorithm() {
        factoryBean.setAlgorithm(null);
        assertThrows(NullPointerException.class, () -> factoryBean.createSecureRandom(), "A null algorithm should cause NullPointerException from SecureRandom.getInstance");
    }

    @Test
    @DisplayName("Empty algorithm string triggers NoSuchAlgorithmException")
    void createSecureRandom_emptyAlgorithm() {
        factoryBean.setAlgorithm("");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Empty algorithm should result in NoSuchAlgorithmException");
        assertTrue(ex.getMessage().contains("no such secure random algorithm: "), "Exception message must contain the custom prefix for empty algorithm");
    }

    @Test
    @DisplayName("Empty provider string triggers NoSuchProviderException")
    void createSecureRandom_emptyProvider() {
        factoryBean.setAlgorithm("SHA1PRNG");
        factoryBean.setProvider("");
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Empty provider should result in NoSuchProviderException");
        assertTrue(ex.getMessage().contains("no such secure random provider: "), "Exception message must contain the custom prefix for empty provider");
    }

    @Test
    @DisplayName("Algorithm case‑sensitivity: lower‑case name causes NoSuchAlgorithmException")
    void createSecureRandom_algorithmCaseSensitivity() {
        factoryBean.setAlgorithm("sha1prng");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Algorithm names are case‑sensitive; lower‑case should fail");
        assertTrue(ex.getMessage().contains("no such secure random algorithm: sha1prng"), "Exception message must contain the lower‑case algorithm name");
    }

    @Test
    @DisplayName("Null algorithm with a valid provider propagates NullPointerException")
    void createSecureRandom_nullAlgorithmWithProvider() {
        factoryBean.setAlgorithm(null);
        factoryBean.setProvider("SUN");
        assertThrows(NullPointerException.class, () -> factoryBean.createSecureRandom(), "Null algorithm with a provider should still cause NullPointerException");
    }

    @Test
    @DisplayName("Empty algorithm with a valid provider triggers NoSuchAlgorithmException")
    void createSecureRandom_emptyAlgorithmWithProvider() {
        factoryBean.setAlgorithm("");
        factoryBean.setProvider("SUN");
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Empty algorithm with provider should result in NoSuchAlgorithmException");
        assertTrue(ex.getMessage().contains("no such secure random algorithm: "), "Exception message must contain the custom prefix for empty algorithm");
    }

    @Test
    @DisplayName("Whitespace‑only algorithm string triggers NoSuchAlgorithmException")
    void createSecureRandom_whitespaceAlgorithm() {
        String ws = "   ";
        factoryBean.setAlgorithm(ws);
        NoSuchAlgorithmException ex = assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createSecureRandom(), "Whitespace‑only algorithm should be treated as invalid");
        assertTrue(ex.getMessage().contains("no such secure random algorithm:    "), "Exception message must contain the exact whitespace string");
    }

    @Test
    @DisplayName("Whitespace‑only provider string triggers NoSuchProviderException")
    void createSecureRandom_whitespaceProvider() {
        String ws = "   ";
        factoryBean.setAlgorithm("SHA1PRNG");
        factoryBean.setProvider(ws);
        NoSuchProviderException ex = assertThrows(NoSuchProviderException.class, () -> factoryBean.createSecureRandom(), "Whitespace‑only provider should be treated as invalid");
        assertTrue(ex.getMessage().contains("no such secure random provider:    "), "Exception message must contain the exact whitespace string");
    }
}
