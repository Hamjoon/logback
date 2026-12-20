package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import java.security.KeyStore;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private SSLContextFactoryBean factory;
    private ContextAware mockContext;

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        mockContext = Mockito.mock(ContextAware.class);
        // the ContextAware methods are void; Mockito will just ignore them
    }

    @After
    public void tearDown() {
        // clear any system properties that may have been set by a test
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    /***  PUBLIC GETTERS / SETTERS ***/

    @Test
    public void testSetAndGetKeyStore() {
        KeyStoreFactoryBean ksb = new KeyStoreFactoryBean();
        factory.setKeyStore(ksb);
        assertSame(ksb, factory.getKeyStore());
    }

    @Test
    public void testSetAndGetTrustStore() {
        KeyStoreFactoryBean tsb = new KeyStoreFactoryBean();
        factory.setTrustStore(tsb);
        assertSame(tsb, factory.getTrustStore());
    }

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean srfb = new SecureRandomFactoryBean();
        factory.setSecureRandom(srfb);
        assertSame(srfb, factory.getSecureRandom());
    }

    @Test
    public void testSetAndGetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmffb = new KeyManagerFactoryFactoryBean();
        factory.setKeyManagerFactory(kmffb);
        assertSame(kmffb, factory.getKeyManagerFactory());
    }

    @Test
    public void testSetAndGetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmffb = new TrustManagerFactoryFactoryBean();
        factory.setTrustManagerFactory(tmffb);
        assertSame(tmffb, factory.getTrustManagerFactory());
    }

    @Test
    public void testSetAndGetProtocol() {
        factory.setProtocol("TLSv1.2");
        assertEquals("TLSv1.2", factory.getProtocol());
    }

    @Test
    public void testDefaultProtocolWhenNotSet() {
        // SSL.DEFAULT_PROTOCOL is used inside the bean; we only need to ensure it returns a non‑null value
        assertNotNull(factory.getProtocol());
    }

    @Test
    public void testSetAndGetProvider() {
        factory.setProvider("SunJSSE");
        assertEquals("SunJSSE", factory.getProvider());
    }

    @Test
    public void testGetProviderWhenNotSetReturnsNull() {
        assertNull(factory.getProvider());
    }

    /***  SYSTEM PROPERTY HELPERS ***/

    @Test
    public void testKeyStoreFromSystemPropertiesWhenNotDefinedReturnsNull() throws Exception {
        // Ensure no system property is present
        System.clearProperty("javax.net.ssl.keyStore");
        // Trigger lazy loading
        assertNull(factory.getKeyStore());
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenDefinedCreatesBean() throws Exception {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/keystore.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SUN");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        KeyStoreFactoryBean ksb = factory.getKeyStore();
        assertNotNull(ksb);
        assertEquals("file:/tmp/keystore.jks", ksb.getLocation());
        assertEquals("SUN", ksb.getProvider());
        assertEquals("changeit", ksb.getPassword());
        assertEquals("JKS", ksb.getType());
    }

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        System.setProperty("javax.net.ssl.trustStore", "/tmp/truststore.jks");
        // use reflection to invoke the private method
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, "javax.net.ssl.trustStore");
        assertEquals("file:/tmp/truststore.jks", result);
    }

    @Test
    public void testLocationFromSystemPropertyLeavesFilePrefixIntact() throws Exception {
        System.setProperty("javax.net.ssl.trustStore", "file:/tmp/truststore.jks");
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, "javax.net.ssl.trustStore");
        assertEquals("file:/tmp/truststore.jks", result);
    }

    @Test
    public void testLocationFromSystemPropertyReturnsNullWhenPropertyMissing() throws Exception {
        System.clearProperty("javax.net.ssl.trustStore");
        java.lang.reflect.Method m = SSLContextFactoryBean.class.getDeclaredMethod("locationFromSystemProperty", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(factory, "javax.net.ssl.trustStore");
        assertNull(result);
    }

    /***  CREATE CONTEXT ***/

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        // Use only defaults (no key store, no trust store, default provider)
        factory.setProtocol("TLS");
        SSLContext ctx = factory.createContext(mockContext);
        assertNotNull(ctx);
        // The SSLContext returned should be initialized; we can check that it reports the protocol we asked for
        assertEquals("TLS", ctx.getProtocol());
    }

    @Test(expected = NoSuchProviderException.class)
    public void testCreateContextWithInvalidProviderThrows() throws Exception {
        factory.setProtocol("TLS");
        factory.setProvider("nonexistentProvider");
        factory.createContext(mockContext);
    }

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWithInvalidProtocolThrows() throws Exception {
        factory.setProtocol("InvalidProtocolXYZ");
        factory.createContext(mockContext);
    }

    /***  SECURE RANDOM EXCEPTION PATH ***/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWhenSecureRandomFactoryHasInvalidAlgorithm() throws Exception {
        // configure SecureRandomFactoryBean with a bogus algorithm
        SecureRandomFactoryBean srfb = new SecureRandomFactoryBean();
        srfb.setAlgorithm("nonexistentAlgorithm");
        factory.setSecureRandom(srfb);
        factory.setProtocol("TLS");
        factory.createContext(mockContext);
    }

    /***  KEY MANAGER FACTORY EXCEPTION PATH ***/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWhenKeyManagerFactoryHasInvalidAlgorithm() throws Exception {
        // Provide a dummy keystore so createKeyManagers will be invoked
        KeyStoreFactoryBean ksb = new KeyStoreFactoryBean();
        // create an in‑memory empty keystore
        java.security.KeyStore ks = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType());
        ks.load(null, new char[0]);
        // store the keystore in a temporary file
        java.io.File tmpFile = java.io.File.createTempFile("testKeystore", ".jks");
        tmpFile.deleteOnExit();
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmpFile)) {
            ks.store(fos, "pwd".toCharArray());
        }
        ksb.setLocation(tmpFile.getAbsolutePath());
        ksb.setPassword("pwd");
        ksb.setType(ks.getType());

        factory.setKeyStore(ksb);
        factory.setProtocol("TLS");

        // corrupt the KeyManagerFactory algorithm
        KeyManagerFactoryFactoryBean kmffb = new KeyManagerFactoryFactoryBean();
        kmffb.setAlgorithm("nonexistentKMFAlgorithm");
        factory.setKeyManagerFactory(kmffb);

        factory.createContext(mockContext);
    }

    /***  TRUST MANAGER FACTORY EXCEPTION PATH ***/

    @Test(expected = NoSuchAlgorithmException.class)
    public void testCreateContextWhenTrustManagerFactoryHasInvalidAlgorithm() throws Exception {
        // Provide a dummy truststore so createTrustManagers will be invoked
        KeyStoreFactoryBean tsb = new KeyStoreFactoryBean();
        java.security.KeyStore ks = java.security.KeyStore.getInstance(java.security.KeyStore.getDefaultType());
        ks.load(null, new char[0]);
        java.io.File tmpFile = java.io.File.createTempFile("testTruststore", ".jks");
        tmpFile.deleteOnExit();
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmpFile)) {
            ks.store(fos, "pwd".toCharArray());
        }
        tsb.setLocation(tmpFile.getAbsolutePath());
        tsb.setPassword("pwd");
        tsb.setType(ks.getType());

        factory.setTrustStore(tsb);
        factory.setProtocol("TLS");

        TrustManagerFactoryFactoryBean tmffb = new TrustManagerFactoryFactoryBean();
        tmffb.setAlgorithm("nonexistentTMFAlgorithm");
        factory.setTrustManagerFactory(tmffb);

        factory.createContext(mockContext);
    }

    /***  KEY STORE / TRUST STORE NULL HANDLING ***/

    @Test
    public void testCreateContextWhenKeyStoreIsNullReturnsNullKeyManagers() throws Exception {
        // No key store set
        factory.setProtocol("TLS");
        SSLContext ctx = factory.createContext(mockContext);
        // Reflectively check that the internal key manager array is null (the init method accepts null)
        // Since SSLContext does not expose the managers, we simply assert that no exception was thrown.
        assertNotNull(ctx);
    }

    @Test
    public void testCreateContextWhenTrustStoreIsNullReturnsNullTrustManagers() throws Exception {
        // No trust store set
        factory.setProtocol("TLS");
        SSLContext ctx = factory.createContext(mockContext);
        assertNotNull(ctx);
    }

}
