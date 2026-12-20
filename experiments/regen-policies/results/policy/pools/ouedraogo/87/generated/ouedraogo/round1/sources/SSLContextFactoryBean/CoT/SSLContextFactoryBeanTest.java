package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.*;
import java.security.*;
import java.security.cert.CertificateException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    /** Simple implementation of ContextAware used in the tests. */
    private static class SimpleContextAware implements ContextAware {
        private final StringBuilder info = new StringBuilder();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { info.append(msg); }
        @Override public void addInfo(String msg, Throwable ex) { info.append(msg).append(ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        public String getInfo() { return info.toString(); }
    }

    private SSLContextFactoryBean bean;
    private SimpleContextAware contextAware;

    @Before
    public void setUp() {
        bean = new SSLContextFactoryBean();
        contextAware = new SimpleContextAware();
    }

    @After
    public void tearDown() {
        // clean up any system properties we may have set
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    /* ----------------------------------------------------------------------
     *  Public method signatures (extracted from SSLContextFactoryBean)
     * ---------------------------------------------------------------------- */
    // public SSLContext createContext(ContextAware context) throws NoSuchProviderException,
    //        NoSuchAlgorithmException, KeyManagementException, UnrecoverableKeyException,
    //        KeyStoreException, CertificateException
    // public KeyStoreFactoryBean getKeyStore()
    // public void setKeyStore(KeyStoreFactoryBean keyStore)
    // public KeyStoreFactoryBean getTrustStore()
    // public void setTrustStore(KeyStoreFactoryBean trustStore)
    // public SecureRandomFactoryBean getSecureRandom()
    // public void setSecureRandom(SecureRandomFactoryBean secureRandom)
    // public KeyManagerFactoryFactoryBean getKeyManagerFactory()
    // public void setKeyManagerFactory(KeyManagerFactoryFactoryBean keyManagerFactory)
    // public TrustManagerFactoryFactoryBean getTrustManagerFactory()
    // public void setTrustManagerFactory(TrustManagerFactoryFactoryBean trustManagerFactory)
    // public String getProtocol()
    // public void setProtocol(String protocol)
    // public String getProvider()
    // public void setProvider(String provider)

    /* ----------------------------------------------------------------------
     *  Basic getter / setter tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetKeyStore() {
        KeyStoreFactoryBean ks = new KeyStoreFactoryBean();
        bean.setKeyStore(ks);
        assertSame(ks, bean.getKeyStore());
    }

    @Test
    public void testSetAndGetTrustStore() {
        KeyStoreFactoryBean ts = new KeyStoreFactoryBean();
        bean.setTrustStore(ts);
        assertSame(ts, bean.getTrustStore());
    }

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean sr = new SecureRandomFactoryBean();
        bean.setSecureRandom(sr);
        assertSame(sr, bean.getSecureRandom());
    }

    @Test
    public void testSetAndGetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmf = new KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(kmf);
        assertSame(kmf, bean.getKeyManagerFactory());
    }

    @Test
    public void testSetAndGetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();
        bean.setTrustManagerFactory(tmf);
        assertSame(tmf, bean.getTrustManagerFactory());
    }

    @Test
    public void testSetAndGetProtocol() {
        bean.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", bean.getProtocol());
    }

    @Test
    public void testDefaultProtocol() {
        // When no protocol is set, the default defined in SSL.DEFAULT_PROTOCOL is returned.
        assertNotNull(bean.getProtocol());
        // The constant value is typically "TLS". We only assert that it is non‑empty.
        assertFalse(bean.getProtocol().isEmpty());
    }

    @Test
    public void testSetAndGetProvider() {
        bean.setProvider("SunJSSE");
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testGetSecureRandomDefaultWhenNotSet() {
        SecureRandomFactoryBean defaultFactory = bean.getSecureRandom();
        assertNotNull(defaultFactory);
        // The default factory should be able to create a SecureRandom instance.
        try {
            SecureRandom sr = defaultFactory.createSecureRandom();
            assertNotNull(sr);
        } catch (Exception e) {
            fail("Default SecureRandomFactoryBean should not throw: " + e);
        }
    }

    /* ----------------------------------------------------------------------
     *  Edge case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateContextWithDefaultSettings() throws Exception {
        // No key store, no trust store, no provider – all defaults.
        SSLContext ctx = bean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals(bean.getProtocol(), ctx.getProtocol());
        // The info message added by createContext should contain protocol and provider info.
        assertThat(contextAware.getInfo(), containsString("SSL protocol"));
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithInvalidProviderThrows() throws Exception {
        bean.setProvider("NON_EXISTENT_PROVIDER");
        bean.createContext(contextAware);
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWithInvalidProtocolThrows() throws Exception {
        bean.setProtocol("THIS_PROTOCOL_DOES_NOT_EXIST");
        bean.createContext(contextAware);
    }

    @Test
    public void testGetKeyStoreWhenSystemPropertyNotSetReturnsNull() {
        System.clearProperty("javax.net.ssl.keyStore");
        assertNull(bean.getKeyStore());
    }

    @Test
    public void testGetKeyStoreWhenSystemPropertySetReturnsBeanWithLocationPrefixed() {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/keystore.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SUN");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        KeyStoreFactoryBean ksBean = bean.getKeyStore();
        assertNotNull(ksBean);
        // location should be prefixed with "file:"
        assertThat(ksBean.getLocation(), startsWith("file:"));
        assertEquals("SUN", ksBean.getProvider());
        assertEquals("changeit", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefixOnlyWhenMissing() {
        // property without file: prefix
        System.setProperty("javax.net.ssl.trustStore", "/tmp/truststore.jks");
        KeyStoreFactoryBean tsBean = bean.getTrustStore();
        assertNotNull(tsBean);
        assertThat(tsBean.getLocation(), startsWith("file:/tmp/truststore.jks"));

        // property already with file: prefix
        System.setProperty("javax.net.ssl.trustStore", "file:/already/prefixed.jks");
        KeyStoreFactoryBean tsBean2 = bean.getTrustStore();
        assertNotNull(tsBean2);
        assertEquals("file:/already/prefixed.jks", tsBean2.getLocation());
    }

    @Test
    public void testCreateKeyManagersReturnsNullWhenNoKeyStoreConfigured() throws Exception {
        // Directly invoke the private method via reflection to verify behaviour.
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(bean, contextAware);
        assertNull(result);
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenNoTrustStoreConfigured() throws Exception {
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(bean, contextAware);
        assertNull(result);
    }

    @Test
    public void testCreateSecureRandomUsesConfiguredFactory() throws Exception {
        SecureRandomFactoryBean customFactory = new SecureRandomFactoryBean();
        customFactory.setAlgorithm("SHA1PRNG");
        bean.setSecureRandom(customFactory);

        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        m.setAccessible(true);
        SecureRandom sr = (SecureRandom) m.invoke(bean, contextAware);
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    /* ----------------------------------------------------------------------
     *  Additional sanity checks for getters that lazy‑initialize defaults
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetKeyManagerFactoryReturnsDefaultWhenNotSet() {
        KeyManagerFactoryFactoryBean kmf = bean.getKeyManagerFactory();
        assertNotNull(kmf);
    }

    @Test
    public void testGetTrustManagerFactoryReturnsDefaultWhenNotSet() {
        TrustManagerFactoryFactoryBean tmf = bean.getTrustManagerFactory();
        assertNotNull(tmf);
    }
}
