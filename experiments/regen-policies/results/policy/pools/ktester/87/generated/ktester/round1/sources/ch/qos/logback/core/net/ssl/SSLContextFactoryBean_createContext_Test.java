package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import java.security.SecureRandom;
import org.junit.jupiter.api.extension.ExtendWith;
import java.security.NoSuchProviderException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import javax.net.ssl.TrustManager;
import javax.net.ssl.SSLContext;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.UnrecoverableKeyException;
import org.junit.jupiter.params.provider.CsvSource;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.params.ParameterizedTest;
import java.security.KeyStoreException;
import org.junit.jupiter.api.BeforeEach;
import javax.net.ssl.KeyManager;
import java.security.Provider;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.security.KeyStore;
// import java.security.ManagerFactoryParameters;
import java.security.cert.CertPathParameters;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_createContext_Test extends ContextAwareBase implements ContextAware {

    /* --------------------------------------------------------------------- *
     *  Message patterns used by the {@link MockContextAware} implementation *
     * --------------------------------------------------------------------- */
    private static final String SSL_CONFIGURATION_MESSAGE_PATTERN = "SSL protocol '.*?' provider '.*?'";

    private static final String KEY_MANAGER_FACTORY_MESSAGE_PATTERN = "key manager algorithm '.*?' provider '.*?'";

    private static final String TRUST_MANAGER_FACTORY_MESSAGE_PATTERN = "trust manager algorithm '.*?' provider '.*?'";

    private static final String KEY_STORE_MESSAGE_PATTERN = "key store of type '.*?' provider '.*?': .*";

    private static final String TRUST_STORE_MESSAGE_PATTERN = "trust store of type '.*?' provider '.*?': .*";

    private static final String SECURE_RANDOM_MESSAGE_PATTERN = "secure random algorithm '.*?' provider '.*?'";

    /* --------------------------------------------------------------------- *
     *  Test fixtures                                                       *
     * --------------------------------------------------------------------- */
    private SSLContextFactoryBean factoryBean;

    private MockContextAware context;

    private MockKeyManagerFactoryFactoryBean keyManagerFactory;

    private MockTrustManagerFactoryFactoryBean trustManagerFactory;

    private MockKeyStoreFactoryBean keyStore;

    private MockKeyStoreFactoryBean trustStore;

    private MockSecureRandomFactoryBean secureRandom;

    private final List<String> infoMessages = new ArrayList<>();

    /**
     * Simple constant holder used by the tests.
     */
    static class SSLTestConstants {

        static final String KEYSTORE_JKS_RESOURCE = "test-keystore.jks";
    }

    /**
     * Mock {@link ContextAware} that records info messages.
     */
    static class MockContextAware extends ContextAwareBase implements ContextAware {

        private final List<String> msgs = new ArrayList<>();

        @Override
        public void addInfo(String msg) {
            msgs.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            msgs.add(msg);
            super.addInfo(msg, ex);
        }

        boolean hasInfoMatching(String regex) {
            Pattern p = Pattern.compile(regex);
            return msgs.stream().anyMatch(m -> p.matcher(m).matches());
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }
    }

    /**
     * Mock {@link KeyManagerFactoryFactoryBean}.
     */
    static class MockKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        private Exception createException;

        private KeyManager[] result;

        void setCreateKeyManagersException(Exception e) {
            this.createException = e;
        }

        void setCreateKeyManagersResult(KeyManager[] km) {
            this.result = km;
        }

        boolean isFactoryCreated() {
            return factoryCreated;
        }

//         @Override
//         protected javax.net.ssl.KeyManagerFactory createInstance() throws Exception {
//             factoryCreated = true;
//             if (createException != null) {
//                 throw createException;
//             }
//             // Return a dummy KeyManagerFactory that yields the configured result.
//             return new DummyKeyManagerFactory(result != null ? result : new KeyManager[0]);
//         }
    }

    /**
     * Dummy {@link KeyManagerFactory} that returns a predefined array.
     */
    static class DummyKeyManagerFactory extends javax.net.ssl.KeyManagerFactory {

        private final KeyManager[] km;

        DummyKeyManagerFactory(KeyManager[] km) {
            super(new javax.net.ssl.KeyManagerFactorySpi() {

                @Override
                protected void engineInit(KeyStore ks, char[] password) {
                }

//                 @Override
//                 protected void engineInit(ManagerFactoryParameters spec) {
//                 }

                @Override
                protected KeyManager[] engineGetKeyManagers() {
                    return km;
                }
            }, null, "Dummy");
            this.km = km;
        }
    }

    /**
     * Mock {@link TrustManagerFactoryFactoryBean}.
     */
    static class MockTrustManagerFactoryFactoryBean extends TrustManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        private Exception createException;

        private TrustManager[] result;

        void setCreateTrustManagersException(Exception e) {
            this.createException = e;
        }

        void setCreateTrustManagersResult(TrustManager[] tm) {
            this.result = tm;
        }

        boolean isFactoryCreated() {
            return factoryCreated;
        }

//         @Override
//         protected javax.net.ssl.TrustManagerFactory createInstance() throws Exception {
//             factoryCreated = true;
//             if (createException != null) {
//                 throw createException;
//             }
//             return new DummyTrustManagerFactory(result);
//         }
    }

    /**
     * Dummy {@link TrustManagerFactory} that returns a predefined array.
     */
    static class DummyTrustManagerFactory extends javax.net.ssl.TrustManagerFactory {

        private final TrustManager[] tm;

        DummyTrustManagerFactory(TrustManager[] tm) {
            super(new javax.net.ssl.TrustManagerFactorySpi() {

//                 @Override
//                 protected void engineInit(KeyStore ks) {
//                 }

//                 @Override
//                 protected void engineInit(ManagerFactoryParameters spec) {
//                 }

                @Override
                protected TrustManager[] engineGetTrustManagers() {
                    return tm;
                }
            }, null, "Dummy");
            this.tm = tm;
        }
    }

    /**
     * Mock {@link KeyStoreFactoryBean}.
     */
    static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private boolean created = false;

        private String location;

        public void setLocation(String loc) {
            this.location = loc;
        }

        boolean isKeyStoreCreated() {
            return created;
        }

//         @Override
//         protected KeyStore createInstance() throws Exception {
//             created = true;
//             // Return an empty in‑memory keystore – sufficient for the tests.
//             KeyStore ks = KeyStore.getInstance("JKS");
//             ks.load(null, null);
//             return ks;
//         }
    }

    /**
     * Mock {@link SecureRandomFactoryBean}.
     */
    static class MockSecureRandomFactoryBean extends SecureRandomFactoryBean {

        private boolean created = false;

        private Exception createException;

        void setCreateSecureRandomException(Exception e) {
            this.createException = e;
        }

        boolean isSecureRandomCreated() {
            return created;
        }

//         @Override
//         protected SecureRandom createInstance() throws Exception {
//             created = true;
//             if (createException != null) {
//                 throw createException;
//             }
//             return new SecureRandom();
//         }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Core factory bean under test
        factoryBean = new SSLContextFactoryBean();
        // Mocked collaborators
        context = new MockContextAware();
        keyManagerFactory = new MockKeyManagerFactoryFactoryBean();
        trustManagerFactory = new MockTrustManagerFactoryFactoryBean();
        keyStore = new MockKeyStoreFactoryBean();
        trustStore = new MockKeyStoreFactoryBean();
        secureRandom = new MockSecureRandomFactoryBean();
        // Configure keystore locations – required by the mock factories
        keyStore.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        trustStore.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
    }

    @AfterEach
    void teardownAfterEach() {
        factoryBean = null;
        context = null;
        keyManagerFactory = null;
        trustManagerFactory = null;
        keyStore = null;
        trustStore = null;
        secureRandom = null;
    }

    // The test only needs this helper
    public boolean hasInfoMatching(String regex) {
        Pattern p = Pattern.compile(regex);
        return infoMessages.stream().anyMatch(m -> p.matcher(m).matches());
    }

    @Test
    void testCreateDefaultContext() throws Exception {
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext, "Factory should create a non‑null SSLContext with default configuration");
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN), "Context should contain an SSL configuration info message");
    }

    @Test
    void testCreateContextWithAllComponentsConfigured() throws Exception {
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        factoryBean.setKeyStore(keyStore);
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        factoryBean.setTrustStore(trustStore);
        factoryBean.setSecureRandom(secureRandom);
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext, "Factory should create a non‑null SSLContext when fully configured");
        assertTrue(keyManagerFactory.isFactoryCreated(), "KeyManagerFactory should have been created");
        assertTrue(trustManagerFactory.isFactoryCreated(), "TrustManagerFactory should have been created");
        assertTrue(keyStore.isKeyStoreCreated(), "KeyStore should have been created");
        assertTrue(trustStore.isKeyStoreCreated(), "TrustStore should have been created");
        assertTrue(secureRandom.isSecureRandomCreated(), "SecureRandom should have been created");
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN), "Context should contain the generic SSL configuration message");
        assertTrue(context.hasInfoMatching(KEY_MANAGER_FACTORY_MESSAGE_PATTERN), "Context should contain a key‑manager‑factory info message");
        assertTrue(context.hasInfoMatching(TRUST_MANAGER_FACTORY_MESSAGE_PATTERN), "Context should contain a trust‑manager‑factory info message");
        assertTrue(context.hasInfoMatching(KEY_STORE_MESSAGE_PATTERN), "Context should contain a key‑store info message");
        assertTrue(context.hasInfoMatching(TRUST_STORE_MESSAGE_PATTERN), "Context should contain a trust‑store info message");
        assertTrue(context.hasInfoMatching(SECURE_RANDOM_MESSAGE_PATTERN), "Context should contain a secure‑random info message");
    }

    @ParameterizedTest
    @CsvSource({ // provider == null → default provider should be used
    // explicit provider
    "null,   true", "'SunJSSE', false" })
    void testProviderBehaviour(String providerName, boolean expectDefaultProvider) throws Exception {
        factoryBean.setProtocol("TLS");
        if (!"null".equals(providerName)) {
            factoryBean.setProvider(providerName);
        }
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext, "SSLContext must not be null");
        assertEquals("TLS", sslContext.getProtocol(), "Protocol must match bean's protocol");
        Provider provider = sslContext.getProvider();
        assertNotNull(provider, "Provider must not be null");
        if (expectDefaultProvider) {
            assertFalse(provider.getName().isEmpty(), "Default provider name should be non‑empty");
        } else {
            assertEquals(providerName, provider.getName(), "Explicit provider name must be honoured");
        }
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN), "Context should contain a message with protocol and provider");
    }

    @Test
    void testProviderIsNonExistent() {
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider("non‑existent‑provider");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "Using a non‑existent provider must result in NoSuchProviderException");
    }

    @Test
    void testProviderIsEmptyString() {
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider("");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "Empty provider string must cause NoSuchProviderException");
    }

    @Test
    void testProtocolIsNull() {
        factoryBean.setProtocol(null);
        assertThrows(NullPointerException.class, () -> factoryBean.createContext(context), "Null protocol must cause NullPointerException");
    }

    @Test
    void testProtocolIsEmptyString() {
        factoryBean.setProtocol("");
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context), "Empty protocol must cause NoSuchAlgorithmException");
    }

    @Test
    void testKeyManagersCreationFailure_UnrecoverableKeyException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        keyManagerFactory.setCreateKeyManagersException(new UnrecoverableKeyException("bad key"));
        assertThrows(UnrecoverableKeyException.class, () -> factoryBean.createContext(context), "UnrecoverableKeyException from key manager creation must propagate");
    }

    @Test
    void testKeyManagersCreationFailure_NoSuchAlgorithmException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        keyManagerFactory.setCreateKeyManagersException(new NoSuchAlgorithmException("bad algo"));
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context), "NoSuchAlgorithmException from key manager creation must propagate");
    }

    @Test
    void testKeyManagersCreationFailure_NoSuchProviderException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        keyManagerFactory.setCreateKeyManagersException(new NoSuchProviderException("bad provider"));
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "NoSuchProviderException from key manager creation must propagate");
    }

    @Test
    void testKeyManagersCreationFailure_KeyStoreException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        keyManagerFactory.setCreateKeyManagersException(new KeyStoreException("bad keystore"));
        assertThrows(KeyStoreException.class, () -> factoryBean.createContext(context), "KeyStoreException from key manager creation must propagate");
    }

    @Test
    void testTrustManagersCreationFailure_NoSuchAlgorithmException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        trustManagerFactory.setCreateTrustManagersException(new NoSuchAlgorithmException("bad algo"));
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context), "NoSuchAlgorithmException from trust manager creation must propagate");
    }

    @Test
    void testTrustManagersCreationFailure_NoSuchProviderException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        trustManagerFactory.setCreateTrustManagersException(new NoSuchProviderException("bad provider"));
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "NoSuchProviderException from trust manager creation must propagate");
    }

    @Test
    void testTrustManagersCreationFailure_KeyStoreException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        trustManagerFactory.setCreateTrustManagersException(new KeyStoreException("bad keystore"));
        assertThrows(KeyStoreException.class, () -> factoryBean.createContext(context), "KeyStoreException from trust manager creation must propagate");
    }

    @Test
    void testSecureRandomCreationFailure_NoSuchAlgorithmException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setSecureRandom(secureRandom);
        secureRandom.setCreateSecureRandomException(new NoSuchAlgorithmException("bad algo"));
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context), "NoSuchAlgorithmException from SecureRandom creation must propagate");
    }

    @Test
    void testSecureRandomCreationFailure_NoSuchProviderException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setSecureRandom(secureRandom);
        secureRandom.setCreateSecureRandomException(new NoSuchProviderException("bad provider"));
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "NoSuchProviderException from SecureRandom creation must propagate");
    }

    @Test
    void testSslContextInitThrowsKeyManagementException() throws Exception {
        SSLContext mockSslContext = mock(SSLContext.class);
        doThrow(new java.security.KeyManagementException("init failure")).when(mockSslContext).init(any(KeyManager[].class), any(TrustManager[].class), any(SecureRandom.class));
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            mocked.when(() -> SSLContext.getInstance(anyString())).thenReturn(mockSslContext);
            factoryBean.setProtocol("TLS");
            assertThrows(java.security.KeyManagementException.class, () -> factoryBean.createContext(context), "KeyManagementException from SSLContext.init must propagate");
        }
    }

    @Test
    void testSslContextInitThrowsIllegalArgumentException_dueToNullKeyManager() throws Exception {
        SSLContext mockSslContext = mock(SSLContext.class);
        doThrow(new IllegalArgumentException("null element")).when(mockSslContext).init(any(KeyManager[].class), any(TrustManager[].class), any(SecureRandom.class));
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            mocked.when(() -> SSLContext.getInstance(anyString())).thenReturn(mockSslContext);
            factoryBean.setProtocol("TLS");
            keyManagerFactory.setCreateKeyManagersResult(new KeyManager[] { null });
            factoryBean.setKeyManagerFactory(keyManagerFactory);
            assertThrows(IllegalArgumentException.class, () -> factoryBean.createContext(context), "IllegalArgumentException from SSLContext.init (null element) must propagate");
        }
    }

    @Test
    void testEmptyKeyManagersAndNullTrustManagers() throws Exception {
        factoryBean.setProtocol("TLS");
        keyManagerFactory.setCreateKeyManagersResult(new KeyManager[0]);
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        trustManagerFactory.setCreateTrustManagersResult(null);
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext, "SSLContext should be created even with empty/key‑manager and null trust‑manager");
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN), "Context should contain the generic SSL configuration message");
    }

    @Test
    void testNullContextAwareArgument() {
        factoryBean.setProtocol("TLS");
        assertThrows(NullPointerException.class, () -> factoryBean.createContext(null), "Null ContextAware must cause NullPointerException");
    }

//     @Override
//     public void addInfo(String msg) {
//         infoMessages.add(msg);
//         super.addInfo(msg, ex);
//     }

    @Override
    public void addInfo(String msg, Throwable ex) {
        infoMessages.add(msg);
        super.addInfo(msg, ex);
    }

    // The remaining ContextAware methods are no‑ops for the test
    @Override
    public void addError(String msg) {
    }

    @Override
    public void addError(String msg, Throwable ex) {
    }

    @Override
    public void addWarn(String msg) {
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
    }
}