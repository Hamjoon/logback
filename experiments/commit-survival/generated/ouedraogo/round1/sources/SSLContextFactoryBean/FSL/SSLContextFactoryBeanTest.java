package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SSLContextFactoryBeanTest {

    private static final String KEY_STORE_PROP = "javax.net.ssl.keyStore";
    private static final String TRUST_STORE_PROP = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factoryBean;
    private SimpleContextAware contextAware;

    @Before
    public void setUp() {
        factoryBean = new SSLContextFactoryBean();
        contextAware = new SimpleContextAware();
    }

    @After
    public void tearDown() {
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(KEY_STORE_PROP + "Provider");
        System.clearProperty(KEY_STORE_PROP + "Password");
        System.clearProperty(KEY_STORE_PROP + "Type");
        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROP + "Provider");
        System.clearProperty(TRUST_STORE_PROP + "Password");
        System.clearProperty(TRUST_STORE_PROP + "Type");
    }

    // -------------------------------------------------------------------------
    // Helper stub for ContextAware
    // -------------------------------------------------------------------------
    private static class SimpleContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();

        @Override
        public void setContext(Context context) { /* no‑op */ }

        @Override
        public Context getContext() { return null; }

        @Override
        public void addStatus(Status status) { /* no‑op */ }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " (" + ex + ")");
        }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        public List<String> getInfos() {
            return infos;
        }
    }

    // -------------------------------------------------------------------------
    // Test default getters (protocol, provider, factories)
    // -------------------------------------------------------------------------
    @Test
    public void defaultProtocolReturnsSslDefault() {
        // The default protocol is defined by SSL.DEFAULT_PROTOCOL.
        // We cannot reference it directly, but we can assert that the
        // returned value is non‑null and matches the protocol of a freshly
        // created SSLContext when no protocol is set.
        String defaultProtocol = factoryBean.getProtocol();
        assertNotNull("Default protocol should not be null", defaultProtocol);

        // Verify that creating an SSLContext with the default protocol works.
        try {
            SSLContext ctx = SSLContext.getInstance(defaultProtocol);
            assertNotNull(ctx);
        } catch (Exception e) {
            fail("Default protocol '" + defaultProtocol + "' is not supported: " + e);
        }
    }

    @Test
    public void setAndGetProtocolWorks() {
        factoryBean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factoryBean.getProtocol());
    }

    @Test
    public void providerGetterSetter() {
        assertNull("Provider should be null by default", factoryBean.getProvider());
        factoryBean.setProvider("SunJSSE");
        assertEquals("SunJSSE", factoryBean.getProvider());
    }

    @Test
    public void defaultSecureRandomFactoryBeanIsCreated() {
        SecureRandomFactoryBean srfb = factoryBean.getSecureRandom();
        assertNotNull(srfb);
        // The default bean should be a new instance each call only when not set.
        SecureRandomFactoryBean srfb2 = factoryBean.getSecureRandom();
        assertSame("When not overridden, the same instance should be returned", srfb, srfb2);
    }

    @Test
    public void setAndGetSecureRandomFactoryBean() {
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        custom.setAlgorithm("SHA1PRNG");
        factoryBean.setSecureRandom(custom);
        assertSame(custom, factoryBean.getSecureRandom());
    }

    @Test
    public void defaultKeyManagerFactoryFactoryBeanIsCreated() {
        KeyManagerFactoryFactoryBean kmffb = factoryBean.getKeyManagerFactory();
        assertNotNull(kmffb);
        // Subsequent calls return the same instance if not overridden.
        assertSame(kmffb, factoryBean.getKeyManagerFactory());
    }

    @Test
    public void setAndGetKeyManagerFactoryFactoryBean() {
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        custom.setAlgorithm("PKIX");
        factoryBean.setKeyManagerFactory(custom);
        assertSame(custom, factoryBean.getKeyManagerFactory());
    }

    @Test
    public void defaultTrustManagerFactoryFactoryBeanIsCreated() {
        TrustManagerFactoryFactoryBean tmffb = factoryBean.getTrustManagerFactory();
        assertNotNull(tmffb);
        assertSame(tmffb, factoryBean.getTrustManagerFactory());
    }

    @Test
    public void setAndGetTrustManagerFactoryFactoryBean() {
        TrustManagerFactoryFactoryBean custom = new TrustManagerFactoryFactoryBean();
        custom.setAlgorithm("PKIX");
        factoryBean.setTrustManagerFactory(custom);
        assertSame(custom, factoryBean.getTrustManagerFactory());
    }

    // -------------------------------------------------------------------------
    // Test locationFromSystemProperty (private method) via reflection
    // -------------------------------------------------------------------------
    @Test
    public void locationFromSystemPropertyAddsFilePrefix() throws Exception {
        System.setProperty(KEY_STORE_PROP, "/tmp/keystore.jks");
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        method.setAccessible(true);
        String location = (String) method.invoke(factoryBean, KEY_STORE_PROP);
        assertEquals("file:/tmp/keystore.jks", location);
    }

    @Test
    public void locationFromSystemPropertyLeavesFilePrefixIntact() throws Exception {
        System.setProperty(KEY_STORE_PROP, "file:/already/prefixed.jks");
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        method.setAccessible(true);
        String location = (String) method.invoke(factoryBean, KEY_STORE_PROP);
        assertEquals("file:/already/prefixed.jks", location);
    }

    @Test
    public void locationFromSystemPropertyReturnsNullWhenPropertyMissing() throws Exception {
        System.clearProperty(KEY_STORE_PROP);
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        method.setAccessible(true);
        String location = (String) method.invoke(factoryBean, KEY_STORE_PROP);
        assertNull(location);
    }

    // -------------------------------------------------------------------------
    // Test getKeyStore and getTrustStore when system properties are defined
    // -------------------------------------------------------------------------
    @Test
    public void getKeyStoreFromSystemPropertiesPopulatesBean() {
        System.setProperty(KEY_STORE_PROP, "/tmp/keystore.jks");
        System.setProperty(KEY_STORE_PROP + "Provider", "SUN");
        System.setProperty(KEY_STORE_PROP + "Password", "secret");
        System.setProperty(KEY_STORE_PROP + "Type", "JKS");

        KeyStoreFactoryBean ksfb = factoryBean.getKeyStore();
        assertNotNull(ksfb);
        assertEquals("file:/tmp/keystore.jks", ksfb.getLocation());
        assertEquals("SUN", ksfb.getProvider());
        assertEquals("secret", ksfb.getPassword());
        assertEquals("JKS", ksfb.getType());
    }

    @Test
    public void getTrustStoreFromSystemPropertiesPopulatesBean() {
        System.setProperty(TRUST_STORE_PROP, "/tmp/truststore.jks");
        System.setProperty(TRUST_STORE_PROP + "Provider", "SUN");
        System.setProperty(TRUST_STORE_PROP + "Password", "trustpw");
        System.setProperty(TRUST_STORE_PROP + "Type", "JKS");

        KeyStoreFactoryBean tsfb = factoryBean.getTrustStore();
        assertNotNull(tsfb);
        assertEquals("file:/tmp/truststore.jks", tsfb.getLocation());
        assertEquals("SUN", tsfb.getProvider());
        assertEquals("trustpw", tsfb.getPassword());
        assertEquals("JKS", tsfb.getType());
    }

    @Test
    public void getKeyStoreReturnsNullWhenNoSystemProperty() {
        System.clearProperty(KEY_STORE_PROP);
        assertNull(factoryBean.getKeyStore());
    }

    @Test
    public void getTrustStoreReturnsNullWhenNoSystemProperty() {
        System.clearProperty(TRUST_STORE_PROP);
        assertNull(factoryBean.getTrustStore());
    }

    // -------------------------------------------------------------------------
    // Test createContext with minimal configuration (no keystore/truststore)
    // -------------------------------------------------------------------------
    @Test
    public void createContextWithDefaultsCreatesSslContext() throws Exception {
        // Use a known protocol that is guaranteed to be available on all JDKs
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider(null); // ensure default provider is used

        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull("SSLContext should be created", ctx);
        assertEquals("TLS", ctx.getProtocol());

        // Verify that a provider name was logged (may be null for default provider)
        List<String> infos = contextAware.getInfos();
        assertFalse("At least one info message should be added", infos.isEmpty());
        String firstInfo = infos.get(0);
        assertTrue("Info should contain protocol name", firstInfo.contains("TLS"));
    }

    @Test
    public void createContextLogsSecureRandomInfo() throws Exception {
        factoryBean.setProtocol("TLS");
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);

        // The third info message (index 2) should correspond to the SecureRandom info
        // (first info = protocol/provider, second = key store (null), third = trust store (null), fourth = secure random)
        List<String> infos = contextAware.getInfos();
        // Since keyStore and trustStore are null, only protocol and secure random messages are logged.
        // Find the message that mentions "secure random"
        boolean found = false;
        for (String msg : infos) {
            if (msg.toLowerCase().contains("secure random")) {
                found = true;
                break;
            }
        }
        assertTrue("SecureRandom info should be logged", found);
    }

    // -------------------------------------------------------------------------
    // Test that createKeyManagers returns null when keyStore is not set
    // -------------------------------------------------------------------------
    @Test
    public void createKeyManagersReturnsNullWhenNoKeyStore() throws Exception {
        // Use reflection to invoke the private method
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        method.setAccessible(true);
        Object result = method.invoke(factoryBean, contextAware);
        assertNull("Key managers should be null when no key store is configured", result);
    }

    // -------------------------------------------------------------------------
    // Test that createTrustManagers returns null when trustStore is not set
    // -------------------------------------------------------------------------
    @Test
    public void createTrustManagersReturnsNullWhenNoTrustStore() throws Exception {
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        method.setAccessible(true);
        Object result = method.invoke(factoryBean, contextAware);
        assertNull("Trust managers should be null when no trust store is configured", result);
    }

    // -------------------------------------------------------------------------
    // Test that createSecureRandom returns a non‑null SecureRandom
    // -------------------------------------------------------------------------
    @Test
    public void createSecureRandomReturnsSecureRandom() throws Exception {
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        method.setAccessible(true);
        SecureRandom sr = (SecureRandom) method.invoke(factoryBean, contextAware);
        assertNotNull("SecureRandom should be created", sr);
        assertNotNull("SecureRandom algorithm should be defined", sr.getAlgorithm());

        // Verify that the info message about SecureRandom was recorded
        boolean found = false;
        for (String msg : contextAware.getInfos()) {
            if (msg.contains(sr.getAlgorithm())) {
                found = true;
                break;
            }
        }
        assertTrue("SecureRandom info should be logged", found);
    }
}
