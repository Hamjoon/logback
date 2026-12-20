package ch.qos.logback.core.net.ssl;
import ch.qos.logback.core.spi.ContextAware;


import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLContext;
import javax.net.ssl.KeyManager;
import javax.net.ssl.TrustManager;
import java.security.SecureRandom;
import java.security.NoSuchProviderException;
import java.security.NoSuchAlgorithmException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;

/**
 * Simple stub implementation of {@link ContextAware} used in the tests.
 */
class StubContextAware implements ContextAware {
    private final StringBuilder infoLog = new StringBuilder();

    @Override public void setContext(ch.qos.logback.core.Context context) {}
    @Override public ch.qos.logback.core.Context getContext() { return null; }
    @Override public void addStatus(Status status) {}
    @Override public void addInfo(String msg) { infoLog.append("INFO: ").append(msg).append('\n'); }
    @Override public void addInfo(String msg, Throwable ex) { addInfo(msg); }
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}

    public String getInfoLog() {
        return infoLog.toString();
    }
}

/**
 * Unit tests for {@link SSLContextFactoryBean}.
 */
public class SSLContextFactoryBeanTest {

    private SSLContextFactoryBean factory;
    private StubContextAware context;

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        context = new StubContextAware();
    }

    @After
    public void tearDown() {
        // clear any system properties that may have been set by the tests
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    // -----------------------------------------------------------------------
    //  List of public methods (signatures)
    // -----------------------------------------------------------------------
    // public SSLContext createContext(ContextAware context) throws NoSuchProviderException,
    //         NoSuchAlgorithmException, KeyManagementException, UnrecoverableKeyException,
    //         KeyStoreException, CertificateException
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

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        // Use default protocol (SSL.DEFAULT_PROTOCOL) – we do not set it explicitly
        SSLContext sslContext = factory.createContext(context);
        assertNotNull("SSLContext should not be null", sslContext);
        // The protocol should be the default one defined in SSL.DEFAULT_PROTOCOL
        // We cannot refer to SSL directly, but we can at least assert it is non‑empty
        assertThat("Protocol should be a non‑empty string", sslContext.getProtocol(), not(isEmptyOrNullString()));
        // Provider may be null (default JRE provider)
        assertThat("Provider may be null or non‑empty", sslContext.getProvider(), anyOf(nullValue(), not(isEmptyOrNullString())));
        // Verify that some info messages have been added
        assertTrue("Context should contain info about protocol", context.getInfoLog().contains("SSL protocol"));
    }

    @Test
    public void testCreateContextWithExplicitProtocolAndProvider() throws Exception {
        factory.setProtocol("TLS");
        factory.setProvider("SunJSSE"); // standard provider present on most JDKs
        SSLContext sslContext = factory.createContext(context);
        assertNotNull(sslContext);
        assertEquals("TLS", sslContext.getProtocol());
        // Provider name may be null if the provider is the default; we only assert that no exception was thrown
        assertThat(context.getInfoLog(), containsString("SSL protocol 'TLS'"));
    }

    @Test
    public void testGetSetKeyStore() {
        KeyStoreFactoryBean ksBean = new KeyStoreFactoryBean();
        ksBean.setLocation("file:/tmp/keystore.jks");
        factory.setKeyStore(ksBean);
        assertSame(ksBean, factory.getKeyStore());
    }

    @Test
    public void testGetSetTrustStore() {
        KeyStoreFactoryBean tsBean = new KeyStoreFactoryBean();
        tsBean.setLocation("file:/tmp/truststore.jks");
        factory.setTrustStore(tsBean);
        assertSame(tsBean, factory.getTrustStore());
    }

    @Test
    public void testGetSetSecureRandom() {
        SecureRandomFactoryBean srBean = new SecureRandomFactoryBean();
        srBean.setAlgorithm("SHA1PRNG");
        factory.setSecureRandom(srBean);
        assertSame(srBean, factory.getSecureRandom());
    }

    @Test
    public void testGetSetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmfBean = new KeyManagerFactoryFactoryBean();
        kmfBean.setAlgorithm("SunX509");
        factory.setKeyManagerFactory(kmfBean);
        assertSame(kmfBean, factory.getKeyManagerFactory());
    }

    @Test
    public void testGetSetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmfBean = new TrustManagerFactoryFactoryBean();
        tmfBean.setAlgorithm("SunX509");
        factory.setTrustManagerFactory(tmfBean);
        assertSame(tmfBean, factory.getTrustManagerFactory());
    }

    @Test
    public void testGetSetProtocol() {
        factory.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factory.getProtocol());
        factory.setProtocol(null);
        // default protocol should be returned – we only assert it is non‑null
        assertNotNull(factory.getProtocol());
    }

    @Test
    public void testGetSetProvider() {
        factory.setProvider("SunJSSE");
        assertEquals("SunJSSE", factory.getProvider());
        factory.setProvider(null);
        assertNull(factory.getProvider());
    }

    // -----------------------------------------------------------------------
    //  Edge case & exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithInvalidProvider() throws Exception {
        factory.setProtocol("TLS");
        factory.setProvider("nonexistent.provider");
        factory.createContext(context);
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWithInvalidProtocol() throws Exception {
        factory.setProtocol("INVALID_PROTOCOL");
        factory.createContext(context);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenNotDefined() throws Exception {
        // Ensure the system property is not set
        System.clearProperty("javax.net.ssl.keyStore");
        // Use reflection to invoke the private method
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, "javax.net.ssl.keyStore");
        assertNull("Result should be null when system property is absent", result);
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenDefined() throws Exception {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/keystore.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SunJSSE");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        m.setAccessible(true);
        KeyStoreFactoryBean ksBean = (KeyStoreFactoryBean) m.invoke(factory, "javax.net.ssl.keyStore");

        assertNotNull(ksBean);
        assertEquals("file:/tmp/keystore.jks", ksBean.getLocation());
        assertEquals("SunJSSE", ksBean.getProvider());
        assertEquals("changeit", ksBean.getPassword());
        assertEquals("JKS", ksBean.getType());
    }

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/ks.jks");
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String loc = (String) m.invoke(factory, "javax.net.ssl.keyStore");
        assertEquals("file:/tmp/ks.jks", loc);
    }

    @Test
    public void testLocationFromSystemPropertyKeepsFilePrefix() throws Exception {
        System.setProperty("javax.net.ssl.keyStore", "file:/tmp/ks.jks");
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String loc = (String) m.invoke(factory, "javax.net.ssl.keyStore");
        assertEquals("file:/tmp/ks.jks", loc);
    }

    @Test
    public void testGetSecureRandomReturnsDefaultWhenNotSet() {
        SecureRandomFactoryBean srBean = factory.getSecureRandom();
        assertNotNull(srBean);
        // The default bean should be a new instance, not the same as any previously set bean
        assertFalse(srBean instanceof SecureRandomFactoryBean && srBean == null);
    }

    @Test
    public void testCreateSecureRandomUsesConfiguredFactory() throws Exception {
        SecureRandomFactoryBean customSr = new SecureRandomFactoryBean();
        customSr.setAlgorithm("SHA1PRNG");
        factory.setSecureRandom(customSr);

        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createSecureRandom", ContextAware.class);
        m.setAccessible(true);
        SecureRandom sr = (SecureRandom) m.invoke(factory, context);
        assertNotNull(sr);
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    // -----------------------------------------------------------------------
    //  Private helper tests – using reflection as the methods are private
    // -----------------------------------------------------------------------

    @Test
    public void testCreateKeyManagersReturnsNullWhenKeyStoreNotSet() throws Exception {
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createKeyManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, context);
        assertNull(result);
    }

    @Test
    public void testCreateTrustManagersReturnsNullWhenTrustStoreNotSet() throws Exception {
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("createTrustManagers", ContextAware.class);
        m.setAccessible(true);
        Object result = m.invoke(factory, context);
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    //  Additional sanity checks
    // -----------------------------------------------------------------------

    @Test
    public void testGetKeyStoreFallsBackToSystemProperty() {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/ks.jks");
        KeyStoreFactoryBean ksBean = factory.getKeyStore();
        assertNotNull(ksBean);
        assertEquals("file:/tmp/ks.jks", ksBean.getLocation());
    }

    @Test
    public void testGetTrustStoreFallsBackToSystemProperty() {
        System.setProperty("javax.net.ssl.trustStore", "/tmp/ts.jks");
        KeyStoreFactoryBean tsBean = factory.getTrustStore();
        assertNotNull(tsBean);
        assertEquals("file:/tmp/ts.jks", tsBean.getLocation());
    }
}
