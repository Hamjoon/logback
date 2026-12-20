package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private SSLContextFactoryBean factory;

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        // clear any system properties that could interfere with the tests
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    @After
    public void tearDown() {
        // restore the environment
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    /**
     * Simple implementation of ContextAware used only for testing.
     */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        public List<String> getInfos() {
            return infos;
        }
    }

    /* --------------------------------------------------------------------- */
    /* List of public methods (extracted from SSLContextFactoryBean)        */
    /* --------------------------------------------------------------------- */
    // public SSLContext createContext(ContextAware) throws ...
    // public KeyStoreFactoryBean getKeyStore()
    // public void setKeyStore(KeyStoreFactoryBean)
    // public KeyStoreFactoryBean getTrustStore()
    // public void setTrustStore(KeyStoreFactoryBean)
    // public SecureRandomFactoryBean getSecureRandom()
    // public void setSecureRandom(SecureRandomFactoryBean)
    // public KeyManagerFactoryFactoryBean getKeyManagerFactory()
    // public void setKeyManagerFactory(KeyManagerFactoryFactoryBean)
    // public TrustManagerFactoryFactoryBean getTrustManagerFactory()
    // public void setTrustManagerFactory(TrustManagerFactoryFactoryBean)
    // public String getProtocol()
    // public void setProtocol(String)
    // public String getProvider()
    // public void setProvider(String)

    /* --------------------------------------------------------------------- */
    /* Basic getter / setter tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetAndGetKeyStore() {
        KeyStoreFactoryBean ksBean = new KeyStoreFactoryBean();
        factory.setKeyStore(ksBean);
        assertSame(ksBean, factory.getKeyStore());
    }

    @Test
    public void testSetAndGetTrustStore() {
        KeyStoreFactoryBean tsBean = new KeyStoreFactoryBean();
        factory.setTrustStore(tsBean);
        assertSame(tsBean, factory.getTrustStore());
    }

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean srBean = new SecureRandomFactoryBean();
        factory.setSecureRandom(srBean);
        assertSame(srBean, factory.getSecureRandom());
    }

    @Test
    public void testGetSecureRandomReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean defaultBean = factory.getSecureRandom();
        assertNotNull(defaultBean);
        // The default bean should create a non‑null SecureRandom instance
        try {
            SecureRandom sr = defaultBean.createSecureRandom();
            assertNotNull(sr);
        } catch (Exception e) {
            fail("Default SecureRandomFactoryBean threw an exception: " + e);
        }
    }

    @Test
    public void testSetAndGetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmfBean = new KeyManagerFactoryFactoryBean();
        factory.setKeyManagerFactory(kmfBean);
        assertSame(kmfBean, factory.getKeyManagerFactory());
    }

    @Test
    public void testGetKeyManagerFactoryReturnsDefaultWhenNotSet() {
        assertNotNull(factory.getKeyManagerFactory());
    }

    @Test
    public void testSetAndGetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmfBean = new TrustManagerFactoryFactoryBean();
        factory.setTrustManagerFactory(tmfBean);
        assertSame(tmfBean, factory.getTrustManagerFactory());
    }

    @Test
    public void testGetTrustManagerFactoryReturnsDefaultWhenNotSet() {
        assertNotNull(factory.getTrustManagerFactory());
    }

    @Test
    public void testSetAndGetProtocol() {
        String protocol = "TLSv1.2";
        factory.setProtocol(protocol);
        assertEquals(protocol, factory.getProtocol());
    }

    @Test
    public void testGetProtocolReturnsDefaultWhenNotSet() {
        // The default is SSL.DEFAULT_PROTOCOL – we only assert that a non‑null value is returned
        assertNotNull(factory.getProtocol());
    }

    @Test
    public void testSetAndGetProvider() {
        String provider = "SunJSSE";
        factory.setProvider(provider);
        assertEquals(provider, factory.getProvider());
    }

    @Test
    public void testGetProviderReturnsNullWhenNotSet() {
        assertNull(factory.getProvider());
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case tests for private helper methods (via reflection)          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        method.setAccessible(true);

        // property not defined → null
        System.clearProperty("my.prop");
        assertNull(method.invoke(factory, "my.prop"));

        // property defined without file: prefix
        System.setProperty("my.prop", "/tmp/keystore.jks");
        String result = (String) method.invoke(factory, "my.prop");
        assertEquals("file:/tmp/keystore.jks", result);

        // property defined with file: prefix – should stay unchanged
        System.setProperty("my.prop", "file:/already/prefixed");
        result = (String) method.invoke(factory, "my.prop");
        assertEquals("file:/already/prefixed", result);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenPropertyAbsent() throws Exception {
        // Ensure the system property is not set
        System.clearProperty("javax.net.ssl.keyStore");
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        method.setAccessible(true);
        Object result = method.invoke(factory, "javax.net.ssl.keyStore");
        assertNull(result);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenPropertyPresent() throws Exception {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/ks.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SunJSSE");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        Method method = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        method.setAccessible(true);
        Object result = method.invoke(factory, "javax.net.ssl.keyStore");
        assertNotNull(result);
        assertTrue(result instanceof KeyStoreFactoryBean);
        KeyStoreFactoryBean ksBean = (KeyStoreFactoryBean) result;
        assertEquals("file:/tmp/ks.jks", ksBean.getLocation());
        assertEquals("SunJSSE", ksBean.getProvider());
        assertEquals("changeit", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    /* --------------------------------------------------------------------- */
    /* Tests for createContext – basic successful path                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        SimpleContextAware ctx = new SimpleContextAware();
        // No keyStore / trustStore configured – factory should use defaults and succeed
        SSLContext sslContext = factory.createContext(ctx);
        assertNotNull("SSLContext should not be null", sslContext);
        assertEquals(factory.getProtocol(), sslContext.getProtocol());

        // Verify that some informational messages were added
        List<String> infos = ctx.getInfos();
        assertThat(infos, hasItem(containsString("SSL protocol")));
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWithInvalidProtocolThrowsException() throws Exception {
        factory.setProtocol("NON_EXISTENT_PROTOCOL");
        SimpleContextAware ctx = new SimpleContextAware();
        factory.createContext(ctx);
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithInvalidProviderThrowsException() throws Exception {
        factory.setProvider("NON_EXISTENT_PROVIDER");
        SimpleContextAware ctx = new SimpleContextAware();
        factory.createContext(ctx);
    }

    /* --------------------------------------------------------------------- */
    /* Additional edge case: creating a key manager when keyStore is set   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateKeyManagersReturnsNullWhenKeyStoreNotSet() throws Exception {
        // Use reflection to invoke the private method
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        method.setAccessible(true);
        Object result = method.invoke(factory, new SimpleContextAware());
        assertNull(result);
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenTrustStoreNotSet() throws Exception {
        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        method.setAccessible(true);
        Object result = method.invoke(factory, new SimpleContextAware());
        assertNull(result);
    }

    @Test
    public void testCreateSecureRandomUsesConfiguredFactory() throws Exception {
        // Prepare a custom SecureRandomFactoryBean that returns a deterministic SecureRandom
        SecureRandomFactoryBean customFactory = new SecureRandomFactoryBean() {
            @Override
            public SecureRandom createSecureRandom() {
                // deterministic SecureRandom seeded with a known value
                SecureRandom sr = new SecureRandom();
                sr.setSeed(new byte[]{1,2,3,4});
                return sr;
            }
        };
        factory.setSecureRandom(customFactory);

        Method method = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        method.setAccessible(true);
        SecureRandom sr = (SecureRandom) method.invoke(factory, new SimpleContextAware());
        assertNotNull(sr);
        // The algorithm name should be the default algorithm of SecureRandom
        assertNotNull(sr.getAlgorithm());
    }

}
