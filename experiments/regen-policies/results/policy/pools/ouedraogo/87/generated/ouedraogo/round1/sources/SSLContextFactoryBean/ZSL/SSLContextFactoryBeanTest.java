package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.*;
import java.io.File;
import java.io.FileOutputStream;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SSLContextFactoryBeanTest {

    private static final String KEY_STORE_PROP = "javax.net.ssl.keyStore";
    private static final String TRUST_STORE_PROP = "javax.net.ssl.trustStore";

    private List<String> infoMessages;
    private SimpleContextAware contextAware;

    @Before
    public void setUp() {
        infoMessages = new ArrayList<>();
        contextAware = new SimpleContextAware(infoMessages);
    }

    @After
    public void tearDown() {
        // clean up any system properties that may have been set by the tests
        System.clearProperty(KEY_STORE_PROP);
        System.clearProperty(KEY_STORE_PROP + "Password");
        System.clearProperty(KEY_STORE_PROP + "Type");
        System.clearProperty(KEY_STORE_PROP + "Provider");
        System.clearProperty(TRUST_STORE_PROP);
        System.clearProperty(TRUST_STORE_PROP + "Password");
        System.clearProperty(TRUST_STORE_PROP + "Type");
        System.clearProperty(TRUST_STORE_PROP + "Provider");
    }

    /**
     * Simple implementation of ContextAware that only records info messages.
     */
    private static class SimpleContextAware implements ContextAware {
        private final List<String> infoMessages;

        SimpleContextAware(List<String> infoMessages) {
            this.infoMessages = infoMessages;
        }

        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) { infoMessages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infoMessages.add(msg + " - " + ex); }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Helper that creates a temporary JKS keystore containing a single self‑signed
     * certificate. The keystore is written to a temporary file and the file is
     * returned.
     */
    private File createTempKeyStore(String password) throws Exception {
        KeyStore ks = KeyStore.getInstance("JKS");
        ks.load(null, password.toCharArray());

        // generate a dummy key pair
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(1024);
        KeyPair kp = kpg.generateKeyPair();

        // create a self‑signed certificate (using the JDK internal APIs via reflection)
        // For the purpose of the test we can store the public key as a dummy cert.
        X509Certificate cert = generateSelfSignedCertificate(kp);
        ks.setKeyEntry("alias", kp.getPrivate(), password.toCharArray(), new Certificate[]{cert});

        File tmpFile = File.createTempFile("keystore", ".jks");
        tmpFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tmpFile)) {
            ks.store(fos, password.toCharArray());
        }
        return tmpFile;
    }

    /**
     * Very small utility that creates a self‑signed X509Certificate using the
     * standard Java APIs (available since Java 9 via the CertAndKeyGen class).
     * To keep the test library‑free we generate a minimal certificate using the
     * sun.security.x509 package via reflection (this works on standard JDKs).
     */
    private X509Certificate generateSelfSignedCertificate(KeyPair keyPair) throws Exception {
        // Use reflection to avoid compile‑time dependency on sun.* classes
        Class<?> certInfoClass = Class.forName("sun.security.x509.X509CertInfo");
        Class<?> algIdClass = Class.forName("sun.security.x509.AlgorithmId");
        Class<?> certImplClass = Class.forName("sun.security.x509.X509CertImpl");
        Class<?> certValidityClass = Class.forName("sun.security.x509.CertificateValidity");
        Class<?> x500NameClass = Class.forName("sun.security.x509.X500Name");
        Class<?> certSerialNumberClass = Class.forName("sun.security.x509.CertificateSerialNumber");
        Class<?> certVersionClass = Class.forName("sun.security.x509.CertificateVersion");
        Class<?> certAlgorithmIdClass = Class.forName("sun.security.x509.CertificateAlgorithmId");
        Class<?> certSubjectNameClass = Class.forName("sun.security.x509.CertificateSubjectName");
        Class<?> certIssuerNameClass = Class.forName("sun.security.x509.CertificateIssuerName");
        Class<?> certPublicKeyClass = Class.forName("sun.security.x509.CertificateX509Key");

        // validity (now -> now + 1 day)
        long now = System.currentTimeMillis();
        java.util.Date from = new java.util.Date(now - 1000L);
        java.util.Date to = new java.util.Date(now + 86400000L);
        Object validity = certValidityClass.getConstructor(java.util.Date.class, java.util.Date.class)
                .newInstance(from, to);

        // create X500Name (use simple CN)
        Object owner = x500NameClass.getConstructor(String.class).newInstance("CN=Test");

        // assemble cert info
        Object certInfo = certInfoClass.getConstructor().newInstance();
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "validity", validity);
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "subject", owner);
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "issuer", owner);
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "key", 
                certPublicKeyClass.getConstructor(PublicKey.class).newInstance(keyPair.getPublic()));
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "version", 
                certVersionClass.getConstructor(int.class).newInstance(2));
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "serialNumber", 
                certSerialNumberClass.getConstructor(java.math.BigInteger.class).newInstance(java.math.BigInteger.ONE));
        // algorithm
        Object algId = algIdClass.getConstructor(String.class).newInstance("SHA256withRSA");
        certInfoClass.getMethod("set", String.class, Object.class).invoke(certInfo, "algorithmID", 
                certAlgorithmIdClass.getConstructor(algIdClass).newInstance(algId));

        // sign the cert to produce X509CertImpl
        Object cert = certImplClass.getConstructor(certInfoClass).newInstance(certInfo);
        certImplClass.getMethod("sign", PrivateKey.class, String.class).invoke(cert, keyPair.getPrivate(), "SHA256withRSA");
        return (X509Certificate) cert;
    }

    @Test
    public void testDefaultProtocolAndProvider() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        // default protocol should be SSL.DEFAULT_PROTOCOL (usually "TLS")
        assertNotNull("Default protocol should not be null", bean.getProtocol());
        // provider defaults to null
        assertNull("Default provider should be null", bean.getProvider());
    }

    @Test
    public void testSetAndGetProtocolProvider() {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setProtocol("TLSv1.2");
        bean.setProvider("SunJSSE");
        assertEquals("TLSv1.2", bean.getProtocol());
        assertEquals("SunJSSE", bean.getProvider());
    }

    @Test
    public void testKeyStoreFromSystemProperties() throws Exception {
        // prepare a temporary keystore file
        String password = "changeit";
        File ksFile = createTempKeyStore(password);

        System.setProperty(KEY_STORE_PROP, ksFile.getAbsolutePath());
        System.setProperty(KEY_STORE_PROP + "Password", password);
        System.setProperty(KEY_STORE_PROP + "Type", "JKS");
        System.setProperty(KEY_STORE_PROP + "Provider", "SUN");

        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        KeyStoreFactoryBean ksBean = bean.getKeyStore();
        assertNotNull("KeyStoreFactoryBean should be created from system properties", ksBean);
        assertThat(ksBean.getLocation(), startsWith("file:"));
        assertEquals("JKS", ksBean.getType());
        assertEquals("SUN", ksBean.getProvider());
        assertEquals(password, ksBean.getPassword());
    }

    @Test
    public void testLocationFromSystemPropertyAddsFilePrefix() throws Exception {
        System.setProperty(KEY_STORE_PROP, "/tmp/keystore.jks");
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // use reflection to invoke the private method
        java.lang.reflect.Method method = SSLContextFactoryBean.class
                .getDeclaredMethod("locationFromSystemProperty", String.class);
        method.setAccessible(true);
        String location = (String) method.invoke(bean, KEY_STORE_PROP);
        assertEquals("file:/tmp/keystore.jks", location);
    }

    @Test
    public void testCreateContextWithAllComponents() throws Exception {
        // create keystore and truststore (both using same file for simplicity)
        String password = "changeit";
        File ksFile = createTempKeyStore(password);
        File tsFile = createTempKeyStore(password);

        // configure key store bean
        KeyStoreFactoryBean keyStoreBean = new KeyStoreFactoryBean();
        keyStoreBean.setLocation(ksFile.getAbsolutePath());
        keyStoreBean.setPassword(password);
        keyStoreBean.setType("JKS");

        // configure trust store bean
        KeyStoreFactoryBean trustStoreBean = new KeyStoreFactoryBean();
        trustStoreBean.setLocation(tsFile.getAbsolutePath());
        trustStoreBean.setPassword(password);
        trustStoreBean.setType("JKS");

        // create the SSLContextFactoryBean and inject all collaborators
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setKeyStore(keyStoreBean);
        bean.setTrustStore(trustStoreBean);
        bean.setSecureRandom(new SecureRandomFactoryBean()); // defaults
        bean.setKeyManagerFactory(new KeyManagerFactoryFactoryBean()); // defaults
        bean.setTrustManagerFactory(new TrustManagerFactoryFactoryBean()); // defaults
        bean.setProtocol("TLS"); // explicit protocol for deterministic test

        SSLContext sslContext = bean.createContext(contextAware);
        assertNotNull("SSLContext should be created", sslContext);
        assertEquals("TLS", sslContext.getProtocol());

        // verify that info messages contain expected substrings
        boolean hasProtocolMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("SSL protocol 'TLS'"));
        assertTrue("Info messages should contain protocol information", hasProtocolMsg);

        // key store info
        boolean hasKeyStoreMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("key store of type 'JKS'"));
        assertTrue("Info messages should contain key store information", hasKeyStoreMsg);

        // key manager info
        boolean hasKeyMgrMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("key manager algorithm"));
        assertTrue("Info messages should contain key manager algorithm", hasKeyMgrMsg);

        // trust store info
        boolean hasTrustStoreMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("trust store of type 'JKS'"));
        assertTrue("Info messages should contain trust store information", hasTrustStoreMsg);

        // trust manager info
        boolean hasTrustMgrMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("trust manager algorithm"));
        assertTrue("Info messages should contain trust manager algorithm", hasTrustMgrMsg);

        // secure random info
        boolean hasSecureRandomMsg = infoMessages.stream()
                .anyMatch(msg -> msg.contains("secure random algorithm"));
        assertTrue("Info messages should contain secure random algorithm", hasSecureRandomMsg);
    }

    @Test
    public void testCreateContextWithoutKeyStoreOrTrustStore() throws Exception {
        SSLContextFactoryBean bean = new SSLContextFactoryBean();
        bean.setSecureRandom(new SecureRandomFactoryBean()); // defaults only
        bean.setProtocol("TLS");

        SSLContext sslContext = bean.createContext(contextAware);
        assertNotNull("SSLContext should be created even without keystore/truststore", sslContext);
        assertEquals("TLS", sslContext.getProtocol());

        // ensure that only the SSL protocol/provider and secure random messages appear
        boolean hasKeyStoreMsg = infoMessages.stream()
                .anyMatch(msg -> msg.toLowerCase().contains("key store"));
        assertFalse("No key store message should be logged", hasKeyStoreMsg);

        boolean hasTrustStoreMsg = infoMessages.stream()
                .anyMatch(msg -> msg.toLowerCase().contains("trust store"));
        assertFalse("No trust store message should be logged", hasTrustStoreMsg);
    }
}
