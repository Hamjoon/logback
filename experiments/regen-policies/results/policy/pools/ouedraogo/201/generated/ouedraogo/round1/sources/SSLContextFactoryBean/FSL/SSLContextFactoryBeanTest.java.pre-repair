package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SSLContextFactoryBeanTest {

    private static final String KEY_STORE_PROP = "javax.net.ssl.keyStore";
    private static final String TRUST_STORE_PROP = "javax.net.ssl.trustStore";

    private TestContextAware contextAware;

    @Before
    public void setUp() {
        contextAware = new TestContextAware();
    }

    @After
    public void tearDown() {
        // clean up system properties that may have been set by the tests
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(KEY_STORE_PROP + "Provider");
        System.clearProperty(KEY_STORE_PROP + "Password");
        System.clearProperty(KEY_STORE_PROP + "Type");

        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROP + "Provider");
        System.clearProperty(TRUST_STORE_PROP + "Password");
        System.clearProperty(TRUST_STORE_PROP + "Type");
    }

    /**
     * Simple {@link ContextAware} implementation that records all info messages.
     */
    private static class TestContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        public void addStatus(Status status) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " EX:" + ex);
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        List<String> getInfos() {
            return infos;
        }
    }

    /**
     * Helper to invoke private methods via reflection.
     */
    private static Object invokePrivate(Object target, String methodName, Class<?>[] paramTypes, Object... args)
            throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    // -------------------------------------------------------------------------
    // Tests for the public getters / setters and default handling
    // -------------------------------------------------------------------------

    @Test
    public void testDefaultProtocol() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // The default protocol in Logback's SSL class is "TLS"
        assertEquals("TLS", bean.getProtocol());
    }

    @Test
    public void testSetAndGetProtocol() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("SSL");
        assertEquals("SSL", bean.getProtocol());
    }

    @Test
    public void testProviderGetterSetter() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        assertNull(bean.getProvider());
        bean.setProvider("MyProvider");
        assertEquals("MyProvider", bean.getProvider());
    }

    @Test
    public void testDefaultSecureRandomFactoryBean() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        SecureRandomFactoryBean srfb = bean.getSecureRandom();
        assertNotNull(srfb);
        // The default bean should create a SecureRandom when asked
        try {
            SecureRandom sr = srfb.createSecureRandom();
            assertNotNull(sr);
        } catch (Exception e) {
            fail("Unexpected exception while creating default SecureRandom: " + e);
        }
    }

    @Test
    public void testDefaultKeyManagerFactoryBean() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyManagerFactoryFactoryBean kmffb = bean.getKeyManagerFactory();
        assertNotNull(kmffb);
        try {
            assertNotNull(kmffb.createKeyManagerFactory());
        } catch (Exception e) {
            fail("Unexpected exception while creating default KeyManagerFactory: " + e);
        }
    }

    @Test
    public void testDefaultTrustManagerFactoryBean() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        TrustManagerFactoryFactoryBean tmffb = bean.getTrustManagerFactory();
        assertNotNull(tmffb);
        try {
            assertNotNull(tmffb.createTrustManagerFactory());
        } catch (Exception e) {
            fail("Unexpected exception while creating default TrustManagerFactory: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // Tests for locationFromSystemProperty
    // -------------------------------------------------------------------------

    @Test
    public void testLocationFromSystemPropertyWhenPropertyIsNull() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        Object result = invokePrivate(bean, "locationFromSystemProperty",
                new Class[]{String.class}, "non.existent.property");
        assertNull(result);
    }

    @Test
    public void testLocationFromSystemPropertyPrependsFileScheme() throws Exception {
        System.setProperty("my.prop", "/tmp/keystore.jks");
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        Object result = invokePrivate(bean, "locationFromSystemProperty",
                new Class[]{String.class}, "my.prop");
        assertEquals("file:/tmp/keystore.jks", result);
    }

    @Test
    public void testLocationFromSystemPropertyLeavesFileSchemeIntact() throws Exception {
        System.setProperty("my.prop", "file:/already/prefixed");
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        Object result = invokePrivate(bean, "locationFromSystemProperty",
                new Class[]{String.class}, "my.prop");
        assertEquals("file:/already/prefixed", result);
    }

    // -------------------------------------------------------------------------
    // Tests for keyStoreFromSystemProperties and lazy getters
    // -------------------------------------------------------------------------

    @Test
    public void testKeyStoreFromSystemPropertiesCreatesBeanWhenPropertySet() throws Exception {
        System.setProperty(KEY_STORE_PROP, "/tmp/ks.jks");
        System.setProperty(KEY_STORE_PROP + "Provider", "MyProvider");
        System.setProperty(KEY_STORE_PROP + "Password", "secret");
        System.setProperty(KEY_STORE_PROP + "Type", "JKS");

        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // first call triggers lazy creation
        KeyStoreFactoryBean ksfb = bean.getKeyStore();

        assertNotNull(ksfb);
        assertEquals("file:/tmp/ks.jks", ksfb.getLocation());
        assertEquals("MyProvider", ksfb.getProvider());
        assertEquals("secret", ksfb.getPassword());
        assertEquals("JKS", ksfb.getType());

        // second call must return the same instance (cached)
        assertSame(ksfb, bean.getKeyStore());
    }

    @Test
    public void testTrustStoreFromSystemPropertiesCreatesBeanWhenPropertySet() throws Exception {
        System.setProperty(TRUST_STORE_PROP, "/tmp/ts.jks");
        System.setProperty(TRUST_STORE_PROP + "Provider", "TrustProv");
        System.setProperty(TRUST_STORE_PROP + "Password", "trustpw");
        System.setProperty(TRUST_STORE_PROP + "Type", "PKCS12");

        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        KeyStoreFactoryBean tsfb = bean.getTrustStore();

        assertNotNull(tsfb);
        assertEquals("file:/tmp/ts.jks", tsfb.getLocation());
        assertEquals("TrustProv", tsfb.getProvider());
        assertEquals("trustpw", tsfb.getPassword());
        assertEquals("PKCS12", tsfb.getType());

        // cached instance
        assertSame(tsfb, bean.getTrustStore());
    }

    @Test
    public void testKeyStoreFromSystemPropertiesReturnsNullWhenNoProperty() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        assertNull(bean.getKeyStore());
    }

    @Test
    public void testTrustStoreFromSystemPropertiesReturnsNullWhenNoProperty() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        assertNull(bean.getTrustStore());
    }

    // -------------------------------------------------------------------------
    // Tests for createSecureRandom (private) – exercised via createContext
    // -------------------------------------------------------------------------

    @Test
    public void testCreateContextUsesProvidedSecureRandomFactoryBean() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // configure a SecureRandomFactoryBean that uses a deterministic algorithm
        SecureRandomFactoryBean srfb = new SecureRandomFactoryBean();
        srfb.setAlgorithm("SHA1PRNG"); // algorithm guaranteed to exist on most JDKs
        bean.setSecureRandom(srfb);

        // Use default protocol (TLS) – no provider
        SSLContext ctx = bean.createContext(contextAware);

        assertNotNull(ctx);
        // Verify that the ContextAware received a message containing the algorithm name
        boolean found = contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("SHA1PRNG"));
        assertTrue("Info message should contain the SecureRandom algorithm", found);
    }

    // -------------------------------------------------------------------------
    // Tests for createContext with and without key/trust stores
    // -------------------------------------------------------------------------

    @Test
    public void testCreateContextWithoutKeyOrTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // No keyStore or trustStore set -> both managers should be null
        SSLContext ctx = bean.createContext(contextAware);

        assertNotNull(ctx);
        // The info message added by createContext should contain the protocol name
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains(ctx.getProtocol())));
    }

    @Test
    public void testCreateContextWithKeyAndTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Prepare a simple in‑memory KeyStore
        KeyStoreFactoryBean ksfb = new KeyStoreFactoryBean();
        ksfb.setLocation(null); // location not needed for this test
        ksfb.setType("JKS");
        ksfb.setPassword(""); // empty password

        // The KeyStoreFactoryBean implementation creates an empty KeyStore when
        // location is null – this is sufficient for exercising the code path.
        bean.setKeyStore(ksfb);
        bean.setTrustStore(ksfb); // reuse the same bean for trust store

        // Use default factories (they will create default managers based on the empty store)
        SSLContext ctx = bean.createContext(contextAware);

        assertNotNull(ctx);
        // Verify that info messages about key store and trust store were recorded
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("key store of type")));
        assertTrue(contextAware.getInfos().stream()
                .anyMatch(msg -> msg.contains("trust store of type")));
    }

    // -------------------------------------------------------------------------
    // Tests for private createKeyManagers and createTrustManagers via reflection
    // -------------------------------------------------------------------------

    @Test
    public void testCreateKeyManagersReturnsNullWhenNoKeyStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // Ensure keyStore is null
        bean.setKeyStore(null);
        Object result = invokePrivate(bean, "createKeyManagers",
                new Class[]{ContextAware.class}, contextAware);
        assertNull(result);
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenNoTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setTrustStore(null);
        Object result = invokePrivate(bean, "createTrustManagers",
                new Class[]{ContextAware.class}, contextAware);
        assertNull(result);
    }

    @Test
    public void testCreateKeyManagersWithValidKeyStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        KeyStoreFactoryBean ksfb = new KeyStoreFactoryBean();
        ksfb.setLocation(null);
        ksfb.setType("JKS");
        ksfb.setPassword("");
        bean.setKeyStore(ksfb);

        // default KeyManagerFactoryFactoryBean will use the default algorithm
        Object kmArray = invokePrivate(bean, "createKeyManagers",
                new Class[]{ContextAware.class}, contextAware);
        assertNotNull(kmArray);
        assertTrue(kmArray.getClass().isArray());
        // The array may be empty (empty keystore) – we just verify the type
        assertEquals(javax.net.ssl.KeyManager[].class, kmArray.getClass());
    }

    @Test
    public void testCreateTrustManagersWithValidTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        KeyStoreFactoryBean tsfb = new KeyStoreFactoryBean();
        tsfb.setLocation(null);
        tsfb.setType("JKS");
        tsfb.setPassword("");
        bean.setTrustStore(tsfb);

        Object tmArray = invokePrivate(bean, "createTrustManagers",
                new Class[]{ContextAware.class}, contextAware);
        assertNotNull(tmArray);
        assertTrue(tmArray.getClass().isArray());
        assertEquals(javax.net.ssl.TrustManager[].class, tmArray.getClass());
    }

    // -------------------------------------------------------------------------
    // Tests for provider handling in createContext
    // -------------------------------------------------------------------------

    @Test
    public void testCreateContextWithExplicitProvider() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // Most JVMs have the SunJSSE provider; use its name if available
        String providerName = "SunJSSE";
        bean.setProvider(providerName);
        // Use a protocol that is known to exist
        bean.setProtocol("TLS");

        SSLContext ctx = bean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
        assertEquals(providerName, ctx.getProvider().getName());
    }
}
