package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.UnrecoverableKeyException;
import java.security.KeyStoreException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SSLContextFactoryBean}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public getters / setters.</li>
 *   <li>Default behaviour when optional components (key store, trust store,
 *       secure‑random, factories) are not supplied.</li>
 *   <li>Successful SSLContext creation with default and explicit protocol /
 *       provider.</li>
 *   <li>Exception scenarios for unknown protocol or provider.</li>
 *   <li>System‑property based key‑store creation.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a tiny concrete implementation of
 * {@link ContextAware} records the information messages emitted by the bean.
 */
public class SSLContextFactoryBeanTest {

    private static final String KEYSTORE_PROP = "javax.net.ssl.keyStore";
    private static final String TRUSTSTORE_PROP = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factory;
    private RecordingContextAware contextAware;

    /**
     * Minimal {@link ContextAware} implementation that simply records the messages
     * passed to {@code addInfo(..)}. All other methods are no‑ops because they are
     * not required for the behaviour under test.
     */
    private static class RecordingContextAware implements ContextAware {

        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() {
            return infos;
        }
    }

    @Before
    public void setUp() {
        factory = new SSLContextFactoryBean();
        contextAware = new RecordingContextAware();
    }

    @After
    public void tearDown() {
        // Clean up any system properties that the tests may have set.
        System.clearProperty(KEYSTORE_PROP);
        System.clearProperty(KEYSTORE_PROP + "Provider");
        System.clearProperty(KEYSTORE_PROP + "Password");
        System.clearProperty(KEYSTORE_PROP + "Type");
        System.clearProperty(TRUSTSTORE_PROP);
        System.clearProperty(TRUSTSTORE_PROP + "Provider");
        System.clearProperty(TRUSTSTORE_PROP + "Password");
        System.clearProperty(TRUSTSTORE_PROP + "Type");
    }

    /* --------------------------------------------------------------
     *  Getter / Setter tests
     * -------------------------------------------------------------- */

    @Test
    public void testSetAndGetKeyStore() {
        KeyStoreFactoryBean ksBean = new KeyStoreFactoryBean();
        factory.setKeyStore(ksBean);
        assertSame("getKeyStore should return the bean set via setKeyStore", ksBean, factory.getKeyStore());
    }

    @Test
    public void testSetAndGetTrustStore() {
        KeyStoreFactoryBean tsBean = new KeyStoreFactoryBean();
        factory.setTrustStore(tsBean);
        assertSame("getTrustStore should return the bean set via setTrustStore", tsBean, factory.getTrustStore());
    }

    @Test
    public void testSetAndGetSecureRandom() {
        SecureRandomFactoryBean srBean = new SecureRandomFactoryBean();
        factory.setSecureRandom(srBean);
        assertSame("getSecureRandom should return the bean set via setSecureRandom", srBean, factory.getSecureRandom());
    }

    @Test
    public void testGetSecureRandomDefault() throws Exception {
        // When no SecureRandomFactoryBean is supplied, a default instance must be returned.
        SecureRandomFactoryBean sr = factory.getSecureRandom();
        assertNotNull("Default SecureRandomFactoryBean must not be null", sr);
        assertNotNull("createSecureRandom() must return a SecureRandom instance", sr.createSecureRandom());
    }

    @Test
    public void testSetAndGetKeyManagerFactory() {
        KeyManagerFactoryFactoryBean kmfBean = new KeyManagerFactoryFactoryBean();
        factory.setKeyManagerFactory(kmfBean);
        assertSame("getKeyManagerFactory should return the bean set via setKeyManagerFactory",
                kmfBean, factory.getKeyManagerFactory());
    }

    @Test
    public void testSetAndGetTrustManagerFactory() {
        TrustManagerFactoryFactoryBean tmfBean = new TrustManagerFactoryFactoryBean();
        factory.setTrustManagerFactory(tmfBean);
        assertSame("getTrustManagerFactory should return the bean set via setTrustManagerFactory",
                tmfBean, factory.getTrustManagerFactory());
    }

    @Test
    public void testSetAndGetProtocol() {
        String proto = "TLSv1.2";
        factory.setProtocol(proto);
        assertEquals("Protocol getter should return the value set via setter", proto, factory.getProtocol());
    }

    @Test
    public void testGetProtocolDefault() {
        // The default must be SSL.DEFAULT_PROTOCOL; we only assert that a non‑null,
        // non‑empty string is returned.
        String proto = factory.getProtocol();
        assertNotNull("Default protocol must not be null", proto);
        assertFalse("Default protocol must not be empty", proto.trim().isEmpty());
    }

    @Test
    public void testSetAndGetProvider() {
        String provider = "SunJSSE";
        factory.setProvider(provider);
        assertEquals("Provider getter should return the value set via setter", provider, factory.getProvider());
    }

    @Test
    public void testGetProviderDefault() {
        assertNull("Provider default value must be null", factory.getProvider());
    }

    /* --------------------------------------------------------------
     *  System‑property based key‑store creation
     * -------------------------------------------------------------- */

    @Test
    public void testKeyStoreFromSystemProperties() {
        // Prepare dummy system properties.
        System.setProperty(KEYSTORE_PROP, "/tmp/dummy.jks");
        System.setProperty(KEYSTORE_PROP + "Provider", "SunJSSE");
        System.setProperty(KEYSTORE_PROP + "Password", "changeit");
        System.setProperty(KEYSTORE_PROP + "Type", "JKS");

        KeyStoreFactoryBean ksBean = factory.getKeyStore(); // triggers lazy loading
        assertNotNull("KeyStoreFactoryBean should be created from system properties", ksBean);
        assertEquals("Location must be prefixed with file:", "file:/tmp/dummy.jks", ksBean.getLocation());
        assertEquals("Provider must match system property", "SunJSSE", ksBean.getProvider());
        assertEquals("Password must match system property", "changeit", ksBean.getPassword());
        assertEquals("Type must match system property", "JKS", ksBean.getType());
    }

    @Test
    public void testKeyStoreFromSystemPropertiesWhenNotSet() {
        // Ensure no system property is set.
        System.clearProperty(KEYSTORE_PROP);
        assertNull("When system property is absent, getKeyStore must return null", factory.getKeyStore());
    }

    /* --------------------------------------------------------------
     *  SSLContext creation – happy path
     * -------------------------------------------------------------- */

    @Test
    public void testCreateContextWithDefaults() throws Exception {
        // No explicit protocol or provider – defaults are used.
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull("SSLContext must be created", ctx);
        // Verify that an informational message containing protocol & provider was added.
        assertFalse("ContextAware must have received at least one info message", contextAware.getInfos().isEmpty());
        String info = contextAware.getInfos().get(0);
        assertTrue("Info message should contain the protocol name", info.contains(ctx.getProtocol()));
        assertTrue("Info message should contain the provider name", info.contains(ctx.getProvider()));
    }

    @Test
    public void testCreateContextWithExplicitProtocolAndProvider()
            throws NoSuchAlgorithmException, NoSuchProviderException, KeyManagementException,
            UnrecoverableKeyException, KeyStoreException, CertificateException {

        factory.setProtocol("TLS");
        factory.setProvider("SunJSSE"); // standard provider present on the JDK
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull("SSLContext must be created with explicit protocol/provider", ctx);
        assertEquals("Protocol must match the one we set", "TLS", ctx.getProtocol());
        assertEquals("Provider must match the one we set", "SunJSSE", ctx.getProvider());
    }

    /* --------------------------------------------------------------
     *  SSLContext creation – error handling
     * -------------------------------------------------------------- */

    @Test
    public void testCreateContextWithInvalidProtocol() {
        factory.setProtocol("THIS_PROTOCOL_DOES_NOT_EXIST");
        try {
            factory.createContext(contextAware);
            fail("Expected NoSuchAlgorithmException due to unknown protocol");
        } catch (NoSuchAlgorithmException e) {
            // expected
        } catch (Exception e) {
            fail("Expected NoSuchAlgorithmException, got: " + e);
        }
    }

    @Test
    public void testCreateContextWithInvalidProvider() {
        factory.setProvider("NON_EXISTENT_PROVIDER");
        try {
            factory.createContext(contextAware);
            fail("Expected NoSuchProviderException due to unknown provider");
        } catch (NoSuchProviderException e) {
            // expected
        } catch (Exception e) {
            fail("Expected NoSuchProviderException, got: " + e);
        }
    }

    /* --------------------------------------------------------------
     *  Additional edge cases
     * -------------------------------------------------------------- */

    @Test
    public void testCreateContextWhenKeyStoreAndTrustStoreAreNull() throws Exception {
        // Explicitly set both to null to verify that init(null,null,secureRandom) works.
        factory.setKeyStore(null);
        factory.setTrustStore(null);
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull("SSLContext must be created even when key/trust stores are null", ctx);
    }

    @Test
    public void testCreateContextWithCustomSecureRandom() throws Exception {
        SecureRandomFactoryBean customSr = new SecureRandomFactoryBean();
        customSr.setAlgorithm("SHA1PRNG");
        customSr.setProvider("SUN");
        factory.setSecureRandom(customSr);
        SSLContext ctx = factory.createContext(contextAware);
        assertNotNull("SSLContext must be created with custom SecureRandom", ctx);
        // The info message added by createSecureRandom contains the algorithm name.
        boolean found = false;
        for (String msg : contextAware.getInfos()) {
            if (msg.contains("SHA1PRNG")) {
                found = true;
                break;
            }
        }
        assertTrue("Info messages must contain our custom SecureRandom algorithm", found);
    }
}
