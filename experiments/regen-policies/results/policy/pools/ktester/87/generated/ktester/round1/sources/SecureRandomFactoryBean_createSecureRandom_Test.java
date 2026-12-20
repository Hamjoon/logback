package ch.qos.logback.core.net.ssl;

import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class SecureRandomFactoryBean_createSecureRandom_Test {

    private SecureRandomFactoryBean factoryBean;

    /**
     * Constants used for negative test cases.
     */
    private static final String FAKE_PROVIDER = "FAKE_PROVIDER_12345";

    private static final String FAKE_ALGORITHM = "FAKE_ALGORITHM_12345";

    @BeforeEach
    void setupBeforeEach() {
        // A fresh instance for every test guarantees isolation.
        factoryBean = new SecureRandomFactoryBean();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        factoryBean = null;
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
        // Obtain a SecureRandom instance using a known algorithm to fetch a known provider name.
        // "SHA1PRNG" is a standard algorithm present on most JVMs.
        SecureRandom reference = SecureRandom.getInstance("SHA1PRNG");
        String providerName = reference.getProvider().getName();
        factoryBean.setProvider(providerName);
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom should be created when a valid provider is set");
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
        // known algorithm
        factoryBean.setAlgorithm("SHA1PRNG");
        // provider left as null (default)
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom must not be null");
        assertEquals("SHA1PRNG", sr.getAlgorithm(), "SecureRandom.getAlgorithm() should match the configured algorithm");
    }

    @Test
    @DisplayName("Valid algorithm with valid provider returns SecureRandom tied to that provider")
    void createSecureRandom_validAlgorithmAndProvider() throws Exception {
        factoryBean.setAlgorithm("SHA1PRNG");
        // SUN is a standard provider on Oracle/OpenJDK
        factoryBean.setProvider("SUN");
        SecureRandom sr = factoryBean.createSecureRandom();
        assertNotNull(sr, "SecureRandom must not be null");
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
