package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLContextFactoryBean}.
 *
 * <p>All public API methods are exercised, including typical usage,
 * edge‑cases and expected exception scenarios.  A tiny concrete implementation
 * of {@link ContextAware} is used instead of a mock to satisfy the requirement
 * of not mocking library interfaces.</p>
 */
public class SSLContextFactoryBeanTest {

    private static final String KS_PROP = "javax.net.ssl.keyStore";
    private static final String KS_PROP_PROVIDER = KS_PROP + "Provider";
    private static final String KS_PROP_PASSWORD = KS_PROP + "Password";
    private static final String KS_PROP_TYPE = KS_PROP + "Type";

    private static final String TS_PROP = "javax.net.ssl.trustStore";
    private static final String TS_PROP_PROVIDER = TS_PROP + "Provider";
    private static final String TS_PROP_PASSWORD = TS_PROP + "Password";
    private static final String TS_PROP_TYPE = TS_PROP + "Type";

    private SSLContextFactoryBean factory;
    private TestContextAware contextAware;

    /** Simple {@link ContextAware} implementation that stores messages for verification. */
    private static class TestContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() { return infos; }
    }

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        contextAware = new TestContextAware();
    }

    @After
    public void tearDown() {
        // clear any system properties that might have been set during a test
        System.clearProperty(KS_PROP);
        System.clearProperty(KS_PROP_PROVIDER);
        System.clearProperty(KS_PROP_PASSWORD);
        System.clearProperty(KS_PROP_TYPE);
        System.clearProperty(TS_PROP);
        System.clearProperty(TS_PROP_PROVIDER);
        System.clearProperty(TS_PROP_PASSWORD);
        System.clearProperty(TS_PROP_TYPE);
    }

    /* --------------------------------------------------------------
     *  Tests for simple getters / setters
     * ------------------------------------------------------------*/

    @Test
    public void testSetAndGetKeyStore() {
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        factory.setKeyStore(ks);
        assertSame(ks, factory.getKeyStore());
    }

    @Test
    public void testSetAndGetTrustStore() {
        KeyStoreFactoryBean ts = new KeyStoreFactoryBean();
        factory.setTrustStore(ts);
        assertSame(ts, factory.getTrustStore());
    }

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean sr = new SecureRandomFactoryBean();
        factory.setSecureRandom(sr);
        assertSame(sr, factory.getSecureRandom());
    }

    @Test
    public void testSetAndGetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmf = new KeyManagerFactoryFactoryBean();
        factory.setKeyManagerFactory(kmf);
        assertSame(kmf, factory.getKeyManagerFactory());
    }

    @Test
    public void testSetAndGetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();
        factory.setTrustManagerFactory(tmf);
        assertSame(tmf, factory.getTrustManagerFactory());
    }

    @Test
    public void testProtocolDefaultAndSet() {
        // default protocol should be SSL.DEFAULT_PROTOCOL (non‑null)
        assertNotNull(factory.getProtocol());
        String custom = "TLSv1.2";
        factory.setProtocol(custom);
        assertEquals(custom, factory.getProtocol());
    }

    @Test
    public void testProviderDefaultAndSet() {
        assertNull(factory.getProvider()); // default is null
        String prov = "SunJSSE";
        factory.setProvider(prov);
        assertEquals(prov, factory.getProvider());
    }

    /* --------------------------------------------------------------
     *  Tests that involve system properties (keyStoreFromSystemProperties)
     * ------------------------------------------------------------*/

    @Test
    public void testGetKeyStoreFromSystemPropertiesWhenDefined() {
        System.setProperty(KS_PROP, "/tmp/keystore.jks");
        System.setProperty(KS_PROP_PROVIDER, "FakeProvider");
        System.setProperty(KS_PROP_PASSWORD, "secret");
        System.setProperty(KS_PROP_TYPE, "JKS");

        KeyStoreFactoryBean ksBean = factory.getKeyStore();
        assertNotNull(ksBean);
        assertEquals("file:/tmp/keystore.jks", ksBean.getLocation()); // prefixed with file:
        assertEquals("FakeProvider", ksBean.getProvider());
        assertEquals("secret", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    @Test
    public void testGetKeyStoreFromSystemPropertiesWhenNotDefined() {
        // Ensure no property is set
        System.clearProperty(KS_PROP);
        KeyStoreFactoryBean ksBean = factory.getKeyStore();
        assertNull(ksBean);
    }

    @Test
    public void testGetTrustStoreFromSystemPropertiesWhenDefined() {
        System.setProperty(TS_PROP, "file:/tmp/truststore.jks"); // already prefixed
        System.setProperty(TS_PROP_PROVIDER, "TrustProv");
        System.setProperty(TS_PROP_PASSWORD, "trustpw");
        System.setProperty(TS_PROP_TYPE, "PKCS12");

        KeyStoreFactoryBean tsBean = factory.getTrustStore();
        assertNotNull(tsBean);
        assertEquals("file:/tmp/truststore.jks", tsBean.getLocation()); // unchanged
        assertEquals("TrustProv", tsBean.getProvider());
        assertEquals("trustpw", tsBean.getPassword());
        assertEquals("PKCS12", tsBean.getType());
    }

    @Test
    public void testGetTrustStoreFromSystemPropertiesWhenNotDefined() {
        System.clearProperty(TS_PROP);
        KeyStoreFactoryBean tsBean = factory.getTrustStore();
        assertNull(tsBean);
    }

    /* --------------------------------------------------------------
     *  Tests for createContext (happy path)
     * ------------------------------------------------------------*/

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        // Use default protocol (SSL.DEFAULT_PROTOCOL) and no provider.
        // No keyStore / trustStore configured → key managers & trust managers are null.
        // SecureRandomFactoryBean will create a default SecureRandom.
        factory.setProtocol("TLS"); // explicit to avoid platform differences
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull(ctx);
        // Verify that the context's protocol matches the one we set
        assertEquals("TLS", ctx.getProtocol());
        // Verify that some informational messages have been recorded
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("SSL protocol 'TLS'")));
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithUnknownProviderThrows() throws Exception {
        factory.setProvider("non.existent.provider");
        // protocol can be any valid value; we use default
        factory.createContext(contextAware);
    }

    /* --------------------------------------------------------------
     *  Tests for edge‑cases around key / trust manager creation
     * ------------------------------------------------------------*/

    @Test
    public void testCreateContextWhenKeyStoreIsNullReturnsNullKeyManagers() throws Exception {
        // Ensure keyStore is null (default)
        factory.setProtocol("TLS");
        SSLContext ctx = factory.createContext(contextAware);
        // The SSLContext init method was called with null key managers – we cannot
        // directly inspect that, but we can be confident that no exception was thrown.
        assertNotNull(ctx);
    }

    @Test
    public void testCreateContextWhenTrustStoreIsNullReturnsNullTrustManagers() throws Exception {
        // Same as previous test – the absence of a trust store must not cause failure.
        factory.setProtocol("TLS");
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull(ctx);
    }

    /* --------------------------------------------------------------
     *  Tests for locationFromSystemProperty behaviour (indirectly)
     * ------------------------------------------------------------*/

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefixWhenMissing() {
        System.setProperty(KS_PROP, "/tmp/ks.jks");
        // call getKeyStore which internally uses locationFromSystemProperty
        KeyStoreFactoryBean ks = factory.getKeyStore();
        assertEquals("file:/tmp/ks.jks", ks.getLocation());
    }

    @Test
    public void testLocationFromSystemPropertyLeavesExistingFilePrefix() {
        System.setProperty(KS_PROP, "file:/already/prefixed.jks");
        KeyStoreFactoryBean ks = factory.getKeyStore();
        assertEquals("file:/already/prefixed.jks", ks.getLocation());
    }

    /* --------------------------------------------------------------
     *  Tests for default factory bean creation (non‑null defaults)
     * ------------------------------------------------------------*/

    @Test
    public void testGetSecureRandomReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean sr = factory.getSecureRandom();
        assertNotNull(sr);
    }

    @Test
    public void testGetKeyManagerFactoryReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean kmf = factory.getKeyManagerFactory();
        assertNotNull(kmf);
    }

    @Test
    public void testGetTrustManagerFactoryReturnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean tmf = factory.getTrustManagerFactory();
        assertNotNull(tmf);
    }

    /* --------------------------------------------------------------
     *  Tests for exceptional paths in key manager creation (simulated)
     * ------------------------------------------------------------*/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateKeyManagersPropagatesNoSuchAlgorithmException() throws Exception {
        // Force a bad algorithm via the KeyManagerFactoryFactoryBean
        KeyManagerFactoryFactoryBean badKmf = new KeyManagerFactoryFactoryBean();
        badKmf.setAlgorithm("non.existent.algorithm");
        factory.setKeyManagerFactory(badKmf);

        // Provide a minimal key store bean so that the method reaches kmf.createKeyManagerFactory()
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        ks.setLocation("file:/tmp/keystore.jks"); // location is irrelevant for this test
        ks.setPassword("pwd");
        ks.setType("JKS");
        factory.setKeyStore(ks);

        // The private method is invoked via createContext; we expect the exception to bubble up.
        factory.createContext(contextAware);
    }

    @Test(expected = KeyStoreException.class)
    public void testCreateTrustManagersPropagatesKeyStoreException() throws Exception {
        // Supply a trust store bean that points to a non‑existent file.
        // The factory will attempt to load it and should throw KeyStoreException.
        KeyStoreFactoryBean badTs = new KeyStoreFactoryBean();
        badTs.setLocation("file:/nonexistent/truststore.jks");
        badTs.setPassword("pwd");
        badTs.setType("JKS");
        factory.setTrustStore(badTs);

        // The rest of the configuration is left default.
        factory.createContext(contextAware);
    }

    /* --------------------------------------------------------------
     *  Tests for SecureRandom creation edge cases
     * ------------------------------------------------------------*/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateSecureRandomPropagatesNoSuchAlgorithmException() throws Exception {
        SecureRandomFactoryBean badSr = new SecureRandomFactoryBean();
        badSr.setAlgorithm("non.existent.algorithm");
        factory.setSecureRandom(badSr);
        factory.createContext(contextAware);
    }
}
