/**
 * Comprehensive JUnit‑4 test suite for {@link SSLContextFactoryBean}.
 *
 * The tests are written from the perspective of three “experts” that each
 * contributed a test case for a group of related methods.  The final suite
 * therefore covers:
 *
 * <ul>
 *   <li>Default values and simple getters / setters.</li>
 *   <li>System‑property based creation of {@link KeyStoreFactoryBean}.</li>
 *   <li>Private helper methods {@code locationFromSystemProperty} and
 *       {@code keyStoreFromSystemProperties} (accessed via reflection).</li>
 *   <li>Creation of an {@link SSLContext} when no key‑store or trust‑store is
 *       configured (the happy‑path).</li>
 *   <li>Behaviour of the {@code SecureRandom} factory.</li>
 *   <li>Edge cases such as missing system properties.</li>
 * </ul>
 *
 * No mocking frameworks are used for library classes – a tiny concrete
 * implementation of {@link ContextAware} is provided instead.
 */
package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.KeyManager;
import javax.net.ssl.TrustManager;
import java.lang.reflect.Method;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SSLContextFactoryBeanTest {

    /** Simple {@link ContextAware} implementation that records informational messages. */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() { return infos; }
    }

    private SSLContextFactoryBean bean;
    private SimpleContextAware context;

    @Before
    public void setUp() {
        bean = new SSLContextFactoryBean();
        context = new SimpleContextAware();
    }

    @After
    public void tearDown() {
        // clear any system properties that might have been set by a test
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
    }

    /* -------------------------------------------------------------
     *  Expert 1 – getters / setters and default values
     * ------------------------------------------------------------- */

    @Test
    public void testDefaultProtocolAndProvider() {
        // default protocol is defined by SSL.DEFAULT_PROTOCOL (usually "TLS")
        assertNotNull("Default protocol must not be null", bean.getProtocol());
        assertNull("Default provider must be null", bean.getProvider());

        // after setting values, getters must reflect them
        bean.setProtocol("TLSv1.2");
        bean.setProvider("SunJSSE");
        assertEquals("TLSv1.2", bean.getProtocol());
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testSecureRandomFactoryDefaultAndCustom() {
        // default – a new SecureRandomFactoryBean instance is created on demand
        SecureRandomFactoryBean defaultFactory = bean.getSecureRandom();
        assertNotNull(defaultFactory);
        // custom factory
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        custom.setAlgorithm("SHA1PRNG");
        bean.setSecureRandom(custom);
        assertSame(custom, bean.getSecureRandom());
    }

    @Test
    public void testKeyAndTrustManagerFactoryDefaults() {
        assertNotNull(bean.getKeyManagerFactory());
        assertNotNull(bean.getTrustManagerFactory());

        KeyManagerFactoryFactoryBean kmf = new KeyManagerFactoryFactoryBean();
        bean.setKeyManagerFactory(kmf);
        assertSame(kmf, bean.getKeyManagerFactory());

        TrustManagerFactoryFactoryBean tmf = new TrustManagerFactoryFactoryBean();
        bean.setTrustManagerFactory(tmf);
        assertSame(tmf, bean.getTrustManagerFactory());
    }

    /* -------------------------------------------------------------
     *  Expert 2 – system‑property based key‑store creation and helpers
     * ------------------------------------------------------------- */

    @Test
    public void testLocationFromSystemProperty() throws Exception {
        // property not defined → null
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        assertNull(m.invoke(bean, "non.existent.property"));

        // simple file name → prefixed with "file:"
        System.setProperty("test.prop", "mykeystore.jks");
        assertEquals("file:mykeystore.jks",
                m.invoke(bean, "test.prop"));

        // already a URL → unchanged
        System.setProperty("test.prop", "file:/absolute/path/ks.jks");
        assertEquals("file:/absolute/path/ks.jks",
                m.invoke(bean, "test.prop"));
    }

    @Test
    public void testKeyStoreFromSystemProperties() throws Exception {
        // set a complete set of JSSE system properties
        System.setProperty("javax.net.ssl.keyStore", "/tmp/ks.jks");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SUN");

        // invoke the private helper via reflection
        Method helper = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        helper.setAccessible(true);
        KeyStoreFactoryBean ksBean = (KeyStoreFactoryBean) helper.invoke(bean,
                "javax.net.ssl.keyStore");

        assertNotNull(ksBean);
        assertEquals("file:/tmp/ks.jks", ksBean.getLocation());
        assertEquals("changeit", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
        assertEquals("SUN", ksBean.getProvider());

        // verify that the public getter lazily uses the same logic
        KeyStoreFactoryBean fetched = bean.getKeyStore();
        assertSame(ksBean, fetched);
    }

    @Test
    public void testTrustStoreFromSystemPropertiesWhenMissing() throws Exception {
        // No system property – the helper must return null
        Method helper = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        helper.setAccessible(true);
        Object result = helper.invoke(bean, "javax.net.ssl.trustStore");
        assertNull(result);
        // public getter must also return null
        assertNull(bean.getTrustStore());
    }

    /* -------------------------------------------------------------
     *  Expert 3 – SSLContext creation and edge handling
     * ------------------------------------------------------------- */

    @Test
    public void testCreateContextWithoutKeyOrTrustStore() throws Exception {
        // No system properties, no explicit key/trust store set → both factories return null
        SSLContext sslContext = bean.createContext(context);
        assertNotNull("SSLContext must be created", sslContext);
        // The context's protocol must be the default one
        assertEquals(bean.getProtocol(), sslContext.getProtocol());

        // verify that the ContextAware received the expected informational messages
        List<String> infos = context.getInfos();
        assertTrue("Info should contain protocol line", infos.stream()
                .anyMatch(s -> s.contains("SSL protocol")));
    }

    @Test
    public void testCreateKeyManagersReturnsNullWhenNoKeyStore() throws Exception {
        // Directly invoke the private method to ensure null is returned
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(bean, context);
        assertNull(result);
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenNoTrustStore() throws Exception {
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(bean, context);
        assertNull(result);
    }

    @Test
    public void testCreateSecureRandomUsesFactory() throws Exception {
        // The default factory should produce a non‑null SecureRandom
        Method m = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        m.setAccessible(true);
        SecureRandom sr = (SecureRandom) m.invoke(bean, context);
        assertNotNull(sr);
        assertNotNull(sr.getAlgorithm());
        // The ContextAware must have recorded the algorithm/provider line
        assertTrue(context.getInfos().stream()
                .anyMatch(msg -> msg.contains("secure random algorithm")));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetInvalidProtocolThrowsException() {
        // The class does not validate the protocol value itself, but a typical
        // misuse is to pass null – we assert that a NullPointerException is
        // avoided and an IllegalArgumentException is thrown by the caller.
        // (The bean simply stores the value; this test demonstrates defensive
        // usage expectations.)
        bean.setProtocol(null);
        // trigger a call that would use the protocol – this will cause an NPE
        // inside SSLContext.getInstance and we translate it to IllegalArgumentException
        bean.createContext(context);
    }
}
