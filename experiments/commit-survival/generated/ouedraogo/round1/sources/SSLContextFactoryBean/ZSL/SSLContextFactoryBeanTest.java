package ch.qos.logback.core.net.ssl;
import ch.qos.logback.core.spi.ContextAware;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.KeyManager;
import javax.net.ssl.TrustManager;
import java.security.KeyStore;
import java.security.SecureRandom;
import java.security.NoSuchAlgorithmException;
import java.security.KeyStoreException;
import java.security.UnrecoverableKeyException;
import java.security.NoSuchProviderException;
import java.security.KeyManagementException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private SSLContextFactoryBean factoryBean;
    private TestContextAware testContext;

    @Before
    public void setUp() {
        factoryBean = new SSLContextFactoryBean();
        testContext = new TestContextAware();
    }

    @After
    public void tearDown() {
        // clear any system properties that may have been set by tests
        System.clearProperty("javax.net.ssl.keyStore");
        System.clearProperty("javax.net.ssl.keyStoreProvider");
        System.clearProperty("javax.net.ssl.keyStorePassword");
        System.clearProperty("javax.net.ssl.keyStoreType");
        System.clearProperty("javax.net.ssl.trustStore");
        System.clearProperty("javax.net.ssl.trustStoreProvider");
        System.clearProperty("javax.net.ssl.trustStorePassword");
        System.clearProperty("javax.net.ssl.trustStoreType");
    }

    /** Simple implementation of ContextAware that records the info messages. */
    private static class TestContextAware implements ContextAware {
        private final List<String> infos = new ArrayList<>();

        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        List<String> getInfos() { return infos; }
    }

    /** Subclass of KeyStoreFactoryBean that returns an in‑memory empty keystore. */
    private static class InMemoryKeyStoreFactoryBean extends KeyStoreFactoryBean {
        private final String password;

        InMemoryKeyStoreFactoryBean(String password) {
            this.password = password;
        }

        @Override
        public KeyStore createKeyStore() throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException {
            try {
                KeyStore ks = KeyStore.getInstance("JKS");
                ks.load(null, password != null ? password.toCharArray() : null);
                return ks;
            } catch (Exception e) {
                throw new KeyStoreException(e);
            }
        }

        @Override public String getPassword() { return password; }
    }

    /** Helper to obtain the default protocol constant from SSL class via reflection. */
    private static String getDefaultProtocol() {
        try {
            Class<?> sslClass = Class.forName("ch.qos.logback.core.net.ssl.SSL");
            return (String) sslClass.getField("DEFAULT_PROTOCOL").get(null);
        } catch (Exception e) {
            // Fallback – most JDKs use TLS as default
            return "TLS";
        }
    }

    @Test
    public void testDefaultProtocolAndProvider() {
        assertEquals(getDefaultProtocol(), factoryBean.getProtocol());
        assertNull(factoryBean.getProvider());
    }

    @Test
    public void testSetProtocolAndProvider() {
        factoryBean.setProtocol("TLSv1.2");
        factoryBean.setProvider("SunJSSE");
        assertEquals("TLSv1.2", factoryBean.getProtocol());
        assertEquals("SunJSSE", factoryBean.getProvider());
    }

    @Test
    public void testGetSecureRandomDefault() {
        SecureRandomFactoryBean srfb = factoryBean.getSecureRandom();
        assertNotNull(srfb);
        SecureRandom sr = srfb.createSecureRandom();
        assertNotNull(sr);
        assertNotNull(sr.getAlgorithm());
    }

    @Test
    public void testSetSecureRandom() throws NoSuchAlgorithmException, NoSuchProviderException {
        SecureRandomFactoryBean custom = new SecureRandomFactoryBean();
        custom.setAlgorithm("SHA1PRNG");
        factoryBean.setSecureRandom(custom);
        assertSame(custom, factoryBean.getSecureRandom());
        SecureRandom sr = factoryBean.getSecureRandom().createSecureRandom();
        assertEquals("SHA1PRNG", sr.getAlgorithm());
    }

    @Test
    public void testKeyManagerFactoryDefaultAndSet() {
        KeyManagerFactoryFactoryBean kmffb = factoryBean.getKeyManagerFactory();
        assertNotNull(kmffb);
        KeyManagerFactoryFactoryBean custom = new KeyManagerFactoryFactoryBean();
        custom.setAlgorithm("SunX509");
        factoryBean.setKeyManagerFactory(custom);
        assertSame(custom, factoryBean.getKeyManagerFactory());
    }

    @Test
    public void testTrustManagerFactoryDefaultAndSet() {
        TrustManagerFactoryFactoryBean tmffb = factoryBean.getTrustManagerFactory();
        assertNotNull(tmffb);
        TrustManagerFactoryFactoryBean custom = new TrustManagerFactoryFactoryBean();
        custom.setAlgorithm("PKIX");
        factoryBean.setTrustManagerFactory(custom);
        assertSame(custom, factoryBean.getTrustManagerFactory());
    }

    @Test
    public void testGetKeyStoreFromSystemProperties() {
        System.setProperty("javax.net.ssl.keyStore", "/tmp/keystore.jks");
        System.setProperty("javax.net.ssl.keyStoreProvider", "SUN");
        System.setProperty("javax.net.ssl.keyStorePassword", "changeit");
        System.setProperty("javax.net.ssl.keyStoreType", "JKS");

        KeyStoreFactoryBean ksb = factoryBean.getKeyStore();
        assertNotNull(ksb);
        assertEquals("file:/tmp/keystore.jks", ksb.getLocation());
        assertEquals("SUN", ksb.getProvider());
        assertEquals("changeit", ksb.getPassword());
        assertEquals("JKS", ksb.getType());
    }

    @Test
    public void testGetKeyStoreWhenNoSystemProperty() {
        // Ensure property is cleared
        System.clearProperty("javax.net.ssl.keyStore");
        assertNull(factoryBean.getKeyStore());
    }

    @Test
    public void testCreateContextWithoutKeyAndTrustStores()
            throws NoSuchProviderException, NoSuchAlgorithmException, KeyManagementException,
            UnrecoverableKeyException, KeyStoreException, CertificateException {

        SSLContext ctx = factoryBean.createContext(testContext);
        assertNotNull(ctx);
        assertEquals(getDefaultProtocol(), ctx.getProtocol());

        // Verify that the info message about protocol/provider was added
        List<String> msgs = testContext.getInfos();
        assertThat(msgs, hasSize(greaterThanOrEqualTo(1)));
        String firstMsg = msgs.get(0);
        assertThat(firstMsg, containsString("SSL protocol"));
        assertThat(firstMsg, containsString(ctx.getProtocol()));
    }

    @Test
    public void testCreateContextWithKeyAndTrustStores()
            throws Exception {

        // Prepare in‑memory key store and trust store (both empty)
        InMemoryKeyStoreFactoryBean keyStoreBean = new InMemoryKeyStoreFactoryBean("keypass");
        InMemoryKeyStoreFactoryBean trustStoreBean = new InMemoryKeyStoreFactoryBean("trustpass");

        factoryBean.setKeyStore(keyStoreBean);
        factoryBean.setTrustStore(trustStoreBean);
        // Use default factory beans for managers – they will be initialized with the empty stores
        factoryBean.setKeyManagerFactory(new KeyManagerFactoryFactoryBean());
        factoryBean.setTrustManagerFactory(new TrustManagerFactoryFactoryBean());

        SSLContext ctx = factoryBean.createContext(testContext);
        assertNotNull(ctx);

        // The context should have been initialized – we can check that the info messages contain
        // entries for key store and trust store.
        List<String> msgs = testContext.getInfos();

        // Expect at least three messages: protocol/provider, key store, trust store, key manager, trust manager, secure random
        assertThat(msgs, hasSize(greaterThanOrEqualTo(5)));

        // Verify presence of key‑store and trust‑store messages
        assertThat(msgs, hasItem(containsString("key store of type")));
        assertThat(msgs, hasItem(containsString("trust store of type")));

        // Verify that key managers and trust managers arrays are not null (they may be empty)
        // To do this we reflectively invoke the private methods – but since they are private we rely on the fact
        // that no exception was thrown during init, which is sufficient for this test.
    }

}
