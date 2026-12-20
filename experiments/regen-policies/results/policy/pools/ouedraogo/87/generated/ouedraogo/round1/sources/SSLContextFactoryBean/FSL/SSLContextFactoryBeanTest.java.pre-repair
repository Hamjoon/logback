package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private static final String ORIGINAL_KEYSTORE_PROP = System.getProperty("javax.net.ssl.keyStore");
    private static final String ORIGINAL_TRUSTSTORE_PROP = System.getProperty("javax.net.ssl.trustStore");

    private TestContextAware contextAware;

    @Before
    public void setUp() {
        contextAware = new TestContextAware();
    }

    @After
    public void tearDown() {
        // restore any system properties that the tests may have changed
        setOrClearSystemProperty("javax.net.ssl.keyStore", ORIGINAL_KEYSTORE_PROP);
        setOrClearSystemProperty("javax.net.ssl.trustStore", ORIGINAL_TRUSTSTORE_PROP);
        setOrClearSystemProperty("javax.net.ssl.keyStoreProvider", null);
        setOrClearSystemProperty("javax.net.ssl.keyStorePassword", null);
        setOrClearSystemProperty("javax.net.ssl.keyStoreType", null);
        setOrClearSystemProperty("javax.net.ssl.trustStoreProvider", null);
        setOrClearSystemProperty("javax.net.ssl.trustStorePassword", null);
        setOrClearSystemProperty("javax.net.ssl.trustStoreType", null);
    }

    private void setOrClearSystemProperty(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    /*** Helper implementation of ContextAware that records informational messages ***/
    private static class TestContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " - " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() {
            return infos;
        }
    }

    /*** 1. Test default getters (no system properties set) ***/
    @Test
    public void testDefaultGettersWhenNoSystemProperties() {
        // Ensure the relevant system properties are cleared
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.trustStore");

        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // keyStore and trustStore should be null because no system property is defined
        assertNull(bean.getKeyStore());
        assertNull(bean.getTrustStore());

        // SecureRandom should be a fresh default factory bean
        SecureRandomFactoryBean srFactory = bean.getSecureRandom();
        assertNotNull(srFactory);
        // The factory's algorithm/provider are optional – just ensure we get a bean instance
        assertNotNull(srFactory.createSecureRandom());

        // Default factories for key / trust manager
        assertNotNull(bean.getKeyManagerFactory());
        assertNotNull(bean.getTrustManagerFactory());

        // Default protocol should be SSL.DEFAULT_PROTOCOL
        assertEquals(SSL.DEFAULT_PROTOCOL, bean.getProtocol());

        // Provider is null by default
        assertNull(bean.getProvider());
    }

    /*** 2. Test setters and getters for key store and trust store ***/
    @Test
    public void testSetAndGetKeyStoreAndTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        KeyStoreFactoryBean ksBean = new KeyStoreFactoryBean();
        ksBean.setLocation("file:/tmp/keystore.jks");
        ksBean.setPassword("changeit");
        ksBean.setType("JKS");
        ksBean.setProvider("SUN");

        KeyStoreFactoryBean tsBean = new KeyStoreFactoryBean();
        tsBean.setLocation("file:/tmp/truststore.jks");
        tsBean.setPassword("changeit");
        tsBean.setType("JKS");
        tsBean.setProvider("SUN");

        bean.setKeyStore(ksBean);
        bean.setTrustStore(tsBean);

        assertSame(ksBean, bean.getKeyStore());
        assertSame(tsBean, bean.getTrustStore());
    }

    /*** 3. Test protocol and provider setters ***/
    @Test
    public void testProtocolAndProviderConfiguration() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        bean.setProtocol("TLSv1.2");
        bean.setProvider("SunJSSE");

        assertEquals("TLSv1.2", bean.getProtocol());
        assertEquals("SunJSSE", bean.getProvider());
    }

    /*** 4. Test locationFromSystemProperty logic ***/
    @Test
    public void testLocationFromSystemProperty() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Use reflection to access the private method
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);

        // Case 1: property not defined → null
        System.clearProperty("javax.net.ssl.keyStore");
        assertNull(m.invoke(bean, "javax.net.ssl.keyStore"));

        // Case 2: defined without file: prefix → file: added
        System.setProperty("javax.net.ssl.keyStore", "/tmp/keystore.jks");
        String result = (String) m.invoke(bean, "javax.net.ssl.keyStore");
        assertEquals("file:/tmp/keystore.jks", result);

        // Case 3: defined with file: prefix → unchanged
        System.setProperty("javax.net.ssl.keyStore", "file:/already/prefixed.jks");
        result = (String) m.invoke(bean, "javax.net.ssl.keyStore");
        assertEquals("file:/already/prefixed.jks", result);
    }

    /*** 5. Test keyStoreFromSystemProperties builds a bean with expected values ***/
    @Test
    public void testKeyStoreFromSystemProperties() throws Exception {
        // Set a bunch of system properties for a key store
        System.setProperty("javax.net.ssl.keyStore", "/tmp/ks.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SUN");
        System.setProperty("javax.net.ssl.keyStorePassword", "secret");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Use reflection to invoke the private method
        java.lang.reflect.Method m = SSLContextFactoryBean.class
                .getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        m.setAccessible(true);

        KeyStoreFactoryBean ksBean = (KeyStoreFactoryBean) m.invoke(bean, "javax.net.ssl.keyStore");
        assertNotNull(ksBean);
        assertEquals("file:/tmp/ks.jks", ksBean.getLocation());
        assertEquals("SUN", ksBean.getProvider());
        assertEquals("secret", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    /*** 6. Test createContext with default configuration (no key/trust store) ***/
    @Test
    public void testCreateContextWithDefaults() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // Use the default protocol and no provider
        SSLContext ctx = bean.createContext(contextAware);

        assertNotNull(ctx);
        // The protocol should be the default one
        assertEquals(SSL.DEFAULT_PROTOCOL, ctx.getProtocol());

        // Provider may be null (meaning default provider) – we only assert that a provider string is present in the log
        List<String> infos = contextAware.getInfos();
        assertThat(infos, hasSize(greaterThanOrEqualTo(2)));

        // First info line contains protocol and provider
        String firstInfo = infos.get(0);
        assertThat(firstInfo, containsString("SSL protocol '" + ctx.getProtocol() + "'"));
        // Second info line contains secure random algorithm information
        String secondInfo = infos.get(1);
        assertThat(secondInfo, containsString("secure random algorithm"));
    }

    /*** 7. Test createContext with explicit protocol and provider ***/
    @Test
    public void testCreateContextWithCustomProtocolAndProvider() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLS");
        bean.setProvider("SunJSSE"); // Most JVMs ship with SunJSSE

        SSLContext ctx = bean.createContext(contextAware);
        assertNotNull(ctx);
        assertEquals("TLS", ctx.getProtocol());
        assertEquals("SunJSSE", ctx.getProvider());

        List<String> infos = contextAware.getInfos();
        assertThat(infos.get(0), containsString("SSL protocol 'TLS' provider 'SunJSSE'"));
    }

    /*** 8. Test that getSecureRandom returns a new default bean each time when not set ***/
    @Test
    public void testGetSecureRandomDefaultBean() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        SecureRandomFactoryBean first = bean.getSecureRandom();
        SecureRandomFactoryBean second = bean.getSecureRandom();

        // The default implementation creates a new instance each call (no caching)
        assertNotSame(first, second);
        assertNotNull(first.createSecureRandom());
        assertNotNull(second.createSecureRandom());
    }

    /*** 9. Test that getKeyManagerFactory and getTrustManagerFactory return defaults when not set ***/
    @Test
    public void testDefaultKeyAndTrustManagerFactoryBeans() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        assertNotNull(bean.getKeyManagerFactory());
        assertNotNull(bean.getTrustManagerFactory());

        // Ensure they are distinct instances
        assertNotSame(bean.getKeyManagerFactory(), bean.getTrustManagerFactory());
    }

    /*** 10. Test that setting and then getting secureRandom works ***/
    @Test
    public void testSetAndGetSecureRandom() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        custom.setAlgorithm("SHA1PRNG");
        custom.setProvider("SUN");

        bean.setSecureRandom(custom);
        assertSame(custom, bean.getSecureRandom());
    }
}
