package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SSLContextFactoryBeanTest {

    private static final String KEY_STORE_PROP = "javax.net.ssl.keyStore";
    private static final String KEY_STORE_PROVIDER_PROP = "javax.net.ssl.keyStoreProvider";
    private static final String KEY_STORE_PASSWORD_PROP = "javax.net.ssl.keyStorePassword";
    private static final String KEY_STORE_TYPE_PROP = "javax.net.ssl.keyStoreType";

    private static final String TRUST_STORE_PROP = "javax.net.ssl.trustStore";
    private static final String TRUST_STORE_PROVIDER_PROP = "javax.net.ssl.trustStoreProvider";
    private static final String TRUST_STORE_PASSWORD_PROP = "javax.net.ssl.trustStorePassword";
    private static final String TRUST_STORE_TYPE_PROP = "javax.net.ssl.trustStoreType";

    private SSLContextFactoryBean factoryBean;
    private SimpleContextAware contextAware;

    @Before
    public void setUp() {
        factoryBean = new SSLContextFactoryBean();
        contextAware = new SimpleContextAware();
        clearSystemProperties();
    }

    @After
    public void tearDown() {
        clearSystemProperties();
    }

    private void clearSystemProperties() {
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(KEY_STORE_PROVIDER_PROP);
        System.clearProperty(KEY_STORE_PASSWORD_PROP);
        System.clearProperty(KEY_STORE_TYPE_PROP);
        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROVIDER_PROP);
        System.clearProperty(TRUST_STORE_PASSWORD_PROP);
        System.clearProperty(TRUST_STORE_TYPE_PROP);
    }

    /** Simple stub implementation of ContextAware used for testing. */
    private static class SimpleContextAware implements ContextAware {

        private final List<String> infoMessages = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infoMessages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infoMessages.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        public List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    /** ---------- Basic getter / setter tests ---------- */

    @Test
    public void testDefaultProtocol() {
        assertEquals(SSL.DEFAULT_PROTOCOL, factoryBean.getProtocol());
    }

    @Test
    public void testSetAndGetProtocol() {
        factoryBean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factoryBean.getProtocol());
    }

    @Test
    public void testDefaultProviderIsNull() {
        assertNull(factoryBean.getProvider());
    }

    @Test
    public void testSetAndGetProvider() {
        factoryBean.setProvider("SunJSSE");
        assertEquals("SunJSSE", factoryBean.getProvider());
    }

    @Test
    public void testGetSecureRandomReturnsDefaultInstance() {
        SecureRandomFactoryBean srfb = factoryBean.getSecureRandom();
        assertNotNull(srfb);
        // default factory bean should be of the expected type
        assertTrue(srfb instanceof SecureRandomFactoryBean);
    }

    @Test
    public void testSetSecureRandom() {
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        factoryBean.setSecureRandom(custom);
        assertSame(custom, factoryBean.getSecureRandom());
    }

    @Test
    public void testDefaultKeyManagerFactory() {
        assertNotNull(factoryBean.getKeyManagerFactory());
    }

    @Test
    public void testSetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        factoryBean.setKeyManagerFactory(custom);
        assertSame(custom, factoryBean.getKeyManagerFactory());
    }

    @Test
    public void testDefaultTrustManagerFactory() {
        assertNotNull(factoryBean.getTrustManagerFactory());
    }

    @Test
    public void testSetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean custom = new TrustManagerFactoryFactoryBean();
        factoryBean.setTrustManagerFactory(custom);
        assertSame(custom, factoryBean.getTrustManagerFactory());
    }

    /** ---------- System‑property based key‑store handling ---------- */

    @Test
    public void testGetKeyStoreWhenSystemPropertyNotSetReturnsNull() {
        assertNull(factoryBean.getKeyStore());
    }

    @Test
    public void testGetKeyStoreWhenSystemPropertySet() {
        System.setProperty(KEY_STORE_PROP, "/tmp/keystore.jks");
        System.setProperty(KEY_STORE_PROVIDER_PROP, "SUN");
        System.setProperty(KEY_STORE_PASSWORD_PROP, "changeit");
        System.setProperty(KEY_STORE_TYPE_PROP, "JKS");

        KeyStoreFactoryBean ksBean = factoryBean.getKeyStore();
        assertNotNull(ksBean);
        // location should be prefixed with "file:" because the original value does not start with it
        assertEquals("file:/tmp/keystore.jks", ksBean.getLocation());
        assertEquals("SUN", ksBean.getProvider());
        assertEquals("changeit", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    @Test
    public void testGetKeyStoreWhenLocationAlreadyFileUrl() {
        System.setProperty(KEY_STORE_PROP, "file:/already/prefixed.jks");
        KeyStoreFactoryBean ksBean = factoryBean.getKeyStore();
        assertNotNull(ksBean);
        assertEquals("file:/already/prefixed.jks", ksBean.getLocation());
    }

    @Test
    public void testGetTrustStoreWhenSystemPropertySet() {
        System.setProperty(TRUST_STORE_PROP, "/tmp/truststore.jks");
        System.setProperty(TRUST_STORE_PROVIDER_PROP, "SUN");
        System.setProperty(TRUST_STORE_PASSWORD_PROP, "trustpwd");
        System.setProperty(TRUST_STORE_TYPE_PROP, "JKS");

        KeyStoreFactoryBean tsBean = factoryBean.getTrustStore();
        assertNotNull(tsBean);
        assertEquals("file:/tmp/truststore.jks", tsBean.getLocation());
        assertEquals("SUN", tsBean.getProvider());
        assertEquals("trustpwd", tsBean.getPassword());
        assertEquals("JKS", tsBean.getType());
    }

    @Test
    public void testGetTrustStoreWhenSystemPropertyNotSetReturnsNull() {
        assertNull(factoryBean.getTrustStore());
    }

    /** ---------- createContext tests ---------- */

    @Test
    public void testCreateContextWithoutKeyOrTrustStores() throws Exception {
        factoryBean.setProtocol("TLS");
        // use the default SecureRandomFactoryBean – it will create a SecureRandom instance
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
        // provider may be null (default platform provider)
        // verify that an informational message about the protocol/provider was added
        List<String> infos = contextAware.getInfoMessages();
        assertFalse(infos.isEmpty());
        boolean found = false;
        for (String msg : infos) {
            if (msg.contains("SSL protocol 'TLS'")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected protocol info message", found);
    }

    @Test
    public void testCreateContextWithExplicitProvider() throws Exception {
        // Choose a provider that is almost always present on the JDK
        String provider = "SunJSSE";
        factoryBean.setProvider(provider);
        factoryBean.setProtocol("TLS");
        SSLContext ctx = factoryBean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
        // The provider name returned by SSLContext may be null on some JREs;
        // if it is not null, ensure it matches the requested provider.
        if (ctx.getProvider() != null) {
            assertEquals(provider, ctx.getProvider().getName());
        }
        // Verify that the info message mentions the provider (if available)
        List<String> infos = contextAware.getInfoMessages();
        boolean providerMentioned = false;
        for (String msg : infos) {
            if (msg.contains("provider '" + provider + "'")) {
                providerMentioned = true;
                break;
            }
        }
        // The message is always added; it may contain "null" when provider is null.
        assertTrue(providerMentioned);
    }

    /** ---------- Direct access to private helper via reflection (optional) ---------- */
    // The private method locationFromSystemProperty is exercised indirectly through
    // getKeyStore() / getTrustStore() tests above, so no reflective test is needed.
}
