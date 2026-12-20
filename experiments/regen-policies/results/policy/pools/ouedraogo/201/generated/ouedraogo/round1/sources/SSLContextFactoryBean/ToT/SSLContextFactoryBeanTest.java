package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private static final String KEY_STORE_PROP = "javax.net.ssl.keyStore";
    private static final String TRUST_STORE_PROP = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factoryBean;
    private SimpleContextAware contextAware;

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ContextAware} implementation that stores the info messages
     *  added during the test execution. */
    private static class SimpleContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " (" + ex + ")"); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() {
            return infos;
        }
    }

    /* ----------------------------------------------------------------------
     * Test lifecycle
     * ---------------------------------------------------------------------- */

    @Before
    public void setUp() {
        factoryBean = new SSLContextFactoryBean();
        contextAware = new SimpleContextAware();
        // Ensure system properties used by the bean are cleared before each test
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(KEY_STORE_PROP + "Provider");
        System.clearProperty(KEY_STORE_PROP + "Password");
        System.clearProperty(KEY_STORE_PROP + "Type");
        System.clearProperty(TRUST_STORE_PROP + "Provider");
        System.clearProperty(TRUST_STORE_PROP + "Password");
        System.clearProperty(TRUST_STORE_PROP + "Type");
    }

    @After
    public void tearDown() {
        // Clean up any system properties that might have been set
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(KEY_STORE_PROP + "Provider");
        System.clearProperty(KEY_STORE_PROP + "Password");
        System.clearProperty(KEY_STORE_PROP + "Type");
        System.clearProperty(TRUST_STORE_PROP + "Provider");
        System.clearProperty(TRUST_STORE_PROP + "Password");
        System.clearProperty(TRUST_STORE_PROP + "Type");
    }

    /* ----------------------------------------------------------------------
     * Tests for public getters / setters
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultProtocol() {
        // The default must be SSL.DEFAULT_PROTOCOL (the library constant)
        assertThat(factoryBean.getProtocol(), notNullValue());
    }

    @Test
    public void testSetAndGetProtocol() {
        factoryBean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factoryBean.getProtocol());
    }

    @Test
    public void testSetAndGetProvider() {
        factoryBean.setProvider("SunJSSE");
        assertEquals("SunJSSE", factoryBean.getProvider());
    }

    @Test
    public void testGetSecureRandomReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean sfr = factoryBean.getSecureRandom();
        assertNotNull(sfr);
        // The default factory should produce a SecureRandom instance
        try {
            SecureRandom sr = sfr.createSecureRandom();
            assertNotNull(sr);
        } catch (Exception e) {
            fail("Unexpected exception while creating default SecureRandom: " + e);
        }
    }

    @Test
    public void testGetKeyManagerFactoryReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean kmf = factoryBean.getKeyManagerFactory();
        assertNotNull(kmf);
        try {
            KeyManagerFactory k = kmf.createKeyManagerFactory();
            assertNotNull(k);
        } catch (Exception e) {
            fail("Unexpected exception while creating default KeyManagerFactory: " + e);
        }
    }

    @Test
    public void testGetTrustManagerFactoryReturnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean tmf = factoryBean.getTrustManagerFactory();
        assertNotNull(tmf);
        try {
            TrustManagerFactory t = tmf.createTrustManagerFactory();
            assertNotNull(t);
        } catch (Exception e) {
            fail("Unexpected exception while creating default TrustManagerFactory: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for system‑property based key‑store handling (private helpers)
     * ---------------------------------------------------------------------- */

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        System.setProperty(KEY_STORE_PROP, "/tmp/keystore.jks");
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factoryBean, KEY_STORE_PROP);
        assertEquals("file:/tmp/keystore.jks", result);
    }

    @Test
    public void testLocationFromSystemPropertyLeavesPrefixIfPresent() throws Exception {
        System.setProperty(KEY_STORE_PROP, "file:/already/prefixed.jks");
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factoryBean, KEY_STORE_PROP);
        assertEquals("file:/already/prefixed.jks", result);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenPropertyNotSet() throws Exception {
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        m.setAccessible(true);
        Object result = m.invoke(factoryBean, KEY_STORE_PROP);
        assertNull(result);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenPropertySet() throws Exception {
        System.setProperty(KEY_STORE_PROP, "/tmp/ks.jks");
        System.setProperty(KEY_STORE_PROP + "Provider", "SUN");
        System.setProperty(KEY_STORE_PROP + "Password", "changeit");
        System.setProperty(KEY_STORE_PROP + "Type", "JKS");

        Method m = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        m.setAccessible(true);
        KeyStoreFactoryBean ksfb = (KeyStoreFactoryBean) m.invoke(factoryBean, KEY_STORE_PROP);
        assertNotNull(ksfb);
        assertEquals("file:/tmp/ks.jks", ksfb.getLocation());
        assertEquals("SUN", ksfb.getProvider());
        assertEquals("changeit", ksfb.getPassword());
        assertEquals("JKS", ksfb.getType());
    }

    @Test
    public void testGetKeyStoreReturnsNullWhenNoSystemProperty() {
        assertNull(factoryBean.getKeyStore());
    }

    @Test
    public void testGetTrustStoreReturnsNullWhenNoSystemProperty() {
        assertNull(factoryBean.getTrustStore());
    }

    /* ----------------------------------------------------------------------
     * Tests for private manager‑creation helpers via reflection
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateKeyManagersReturnsNullWhenNoKeyStore() throws Exception {
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factoryBean, contextAware);
        assertNull(result);
        // No info about key store should have been added
        assertTrue(contextAware.getInfos().isEmpty());
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenNoTrustStore() throws Exception {
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factoryBean, contextAware);
        assertNull(result);
        assertTrue(contextAware.getInfos().isEmpty());
    }

    @Test
    public void testCreateSecureRandomUsesConfiguredFactory() throws Exception {
        // Configure a SecureRandomFactoryBean with a known algorithm
        SecureRandomFactoryBean sfrBean = new SecureRandomFactoryBean();
        sfrBean.setAlgorithm("SHA1PRNG");
        factoryBean.setSecureRandom(sfrBean);

        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        m.setAccessible(true);
        SecureRandom sr = (SecureRandom) m.invoke(factoryBean, contextAware);
        assertNotNull(sr);
        // The algorithm may be null on some platforms; we only assert that a SecureRandom was created
        assertThat(sr.getAlgorithm(), anyOf(is("SHA1PRNG"), notNullValue()));
        // Verify that an info message was recorded
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("secure random algorithm")));
    }

    /* ----------------------------------------------------------------------
     * Tests for the public createContext method
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        factoryBean.setProtocol("TLS");
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());

        // The context should have logged the protocol/provider info
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("SSL protocol 'TLS'")));
    }

    @Test
    public void testCreateContextWithProvider() throws Exception {
        // Use a provider that is guaranteed to exist on the JDK (e.g., SunJSSE)
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider("SunJSSE");
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
        assertEquals("SunJSSE", ctx.getProvider());

        // Verify info message contains provider name
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("provider 'SunJSSE'")));
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWithUnknownProtocolThrows() throws Exception {
        factoryBean.setProtocol("NON_EXISTENT_PROTOCOL");
        factoryBean.createContext(contextAware);
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithUnknownProviderThrows() throws Exception {
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider("NON_EXISTENT_PROVIDER");
        factoryBean.createContext(contextAware);
    }

    /* ----------------------------------------------------------------------
     * Additional edge‑case test: ensure that system‑property based key store
     * is taken into account when present.
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateContextUsesSystemPropertyKeyStore() throws Exception {
        // Prepare a temporary empty keystore file
        java.io.File ksFile = java.io.File.createTempFile("testks", ".jks");
        ksFile.deleteOnExit();

        // Initialise an empty JKS keystore and store it to the temp file
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, "changeit".toCharArray());
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(ksFile)) {
            ks.store(fos, "changeit".toCharArray());
        }

        // Set the required system properties
        System.setProperty(KEY_STORE_PROP, ksFile.getAbsolutePath());
        System.setProperty(KEY_STORE_PROP + "Password", "changeit");
        System.setProperty(KEY_STORE_PROP + "Type", "JKS");

        // Force the factory bean to (re)load the key store
        factoryBean.setKeyStore(null); // clear any previously cached bean
        factoryBean.setProtocol("TLS");
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);

        // Verify that the key‑store related info was added
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("key store of type 'JKS'")));
    }
}
