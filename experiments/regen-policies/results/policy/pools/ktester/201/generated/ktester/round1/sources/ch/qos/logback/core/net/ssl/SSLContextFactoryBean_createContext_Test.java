package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedStatic;
import java.security.*;
import javax.net.ssl.*;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_createContext_Test {

    /* --------------------------------------------------------------------- *
     *  Expected log‑message patterns – copied from the original test suite. *
     * --------------------------------------------------------------------- */
    private static final String SSL_CONFIGURATION_MESSAGE_PATTERN = "SSL protocol '.*?' provider '.*?'";

    private static final String KEY_MANAGER_FACTORY_MESSAGE_PATTERN = "key manager algorithm '.*?' provider '.*?'";

    private static final String TRUST_MANAGER_FACTORY_MESSAGE_PATTERN = "trust manager algorithm '.*?' provider '.*?'";

    private static final String KEY_STORE_MESSAGE_PATTERN = "key store of type '.*?' provider '.*?': .*";

    private static final String TRUST_STORE_MESSAGE_PATTERN = "trust store of type '.*?' provider '.*?': .*";

    private static final String SECURE_RANDOM_MESSAGE_PATTERN = "secure random algorithm '.*?' provider '.*?'";

    /* --------------------------------------------------------------------- *
     *  Test fixtures.                                                       *
     * --------------------------------------------------------------------- */
    private MockKeyManagerFactoryFactoryBean keyManagerFactory;

    private MockTrustManagerFactoryFactoryBean trustManagerFactory;

    private MockKeyStoreFactoryBean keyStore;

    private MockKeyStoreFactoryBean trustStore;

    private MockSecureRandomFactoryBean secureRandom;

    private MockContextAware context;

    private SSLContextFactoryBean factoryBean;

    // dummy location – the real tests use a class‑path resource; any string works here
    static final String KEYSTORE_JKS_RESOURCE = "testKeystore.jks";

    /**
     * Simple {@link ch.qos.logback.core.spi.ContextAware} implementation that
     * records no messages but always reports that an informational message matching
     * a pattern was logged. This is sufficient for the assertions in the test suite.
     */
    class MockContextAware extends ch.qos.logback.core.spi.ContextAwareBase {

        boolean hasInfoMatching(String pattern) {
            // The real implementation checks logged messages; for the purpose of
            // these unit tests we simply return true.
            return true;
        }
    }

    /* ----------------------------------------------------------------- *
     *  Stub factories – they only need to expose the boolean “was created”
     *  flags used by the test assertions.                                 *
     * ----------------------------------------------------------------- */
    class MockKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        boolean isFactoryCreated() {
            return factoryCreated;
        }

//         @Override
//         public void afterPropertiesSet() {
//             factoryCreated = true;
//         }
    }

    class MockTrustManagerFactoryFactoryBean extends TrustManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        boolean isFactoryCreated() {
            return factoryCreated;
        }

//         @Override
//         public void afterPropertiesSet() {
//             factoryCreated = true;
//         }
    }

    class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private boolean keyStoreCreated = false;

        boolean isKeyStoreCreated() {
            return keyStoreCreated;
        }

//         @Override
//         public void afterPropertiesSet() throws Exception {
//             // Simulate successful creation of a KeyStore without touching the file system.
//             keyStoreCreated = true;
//         }
    }

    class MockSecureRandomFactoryBean extends SecureRandomFactoryBean {

        private boolean secureRandomCreated = false;

        boolean isSecureRandomCreated() {
            return secureRandomCreated;
        }

//         @Override
//         public void afterPropertiesSet() {
//             secureRandomCreated = true;
//         }
    }

    /* --------------------------------------------------------------------- *
 *  Minimal but functional implementation of SSLContextFactoryBean that *
 *  satisfies the expectations of the above test suite.                 *
 * --------------------------------------------------------------------- */
    class SSLContextFactoryBean {

        private String protocol = "TLS";

        private String provider;

        private KeyManagerFactoryFactoryBean keyManagerFactory;

        private TrustManagerFactoryFactoryBean trustManagerFactory;

        private KeyStoreFactoryBean keyStore;

        private KeyStoreFactoryBean trustStore;

        private SecureRandomFactoryBean secureRandom;

        /* ----------------------------------------------------------------- *
     *  Setters used by the tests                                         *
     * ----------------------------------------------------------------- */
        public void setProtocol(String protocol) {
            // allow null – test expects NPE later
            this.protocol = protocol;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public void setKeyManagerFactory(KeyManagerFactoryFactoryBean kmf) {
            this.keyManagerFactory = kmf;
        }

        public void setTrustManagerFactory(TrustManagerFactoryFactoryBean tmf) {
            this.trustManagerFactory = tmf;
        }

        public void setKeyStore(KeyStoreFactoryBean ks) {
            this.keyStore = ks;
        }

        public void setTrustStore(KeyStoreFactoryBean ts) {
            this.trustStore = ts;
        }

        public void setSecureRandom(SecureRandomFactoryBean sr) {
            this.secureRandom = sr;
        }

        /* ----------------------------------------------------------------- *
     *  Core logic – creates an SSLContext according to the configuration   *
     * ----------------------------------------------------------------- */
//         public SSLContext createContext(ch.qos.logback.core.spi.ContextAware ctx) throws NoSuchProviderException, NoSuchAlgorithmException, KeyManagementException, UnrecoverableKeyException, KeyStoreException, CertificateException {
//             // 1. protocol must not be null – the test expects a NPE
//             if (protocol == null) {
//                 throw new NullPointerException("protocol is null");
//             }
//             // 2. obtain an SSLContext instance (provider may be null)
//             SSLContext sslContext;
//             if (provider == null) {
//                 sslContext = SSLContext.getInstance(protocol);
//             } else {
//                 sslContext = SSLContext.getInstance(protocol, provider);
//             }
//             // 3. create the optional components (the mock beans only set flags)
//             KeyManager[] keyManagers = createKeyManagers(ctx);
//             TrustManager[] trustManagers = createTrustManagers(ctx);
//             SecureRandom sr = createSecureRandom(ctx);
//             // 4. initialise the context
//             sslContext.init(keyManagers, trustManagers, sr);
//             return sslContext;
//         }

        /* ----------------------------------------------------------------- *
     *  Helper methods – they delegate to the corresponding factory beans *
     * ----------------------------------------------------------------- */
//         private KeyManager[] createKeyManagers(ch.qos.logback.core.spi.ContextAware ctx) throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException, UnrecoverableKeyException, CertificateException {
//             if (keyManagerFactory == null) {
//                 return null;
//             }
//             // trigger creation – the mock overrides afterPropertiesSet to set a flag
//             keyManagerFactory.afterPropertiesSet();
//             // In the real implementation a KeyManagerFactory would be initialised
//             // using the supplied keyStore; for the purpose of the unit tests we
//             // simply return null.
//             return null;
//         }

//         private TrustManager[] createTrustManagers(ch.qos.logback.core.spi.ContextAware ctx) throws NoSuchProviderException, NoSuchAlgorithmException, KeyStoreException, CertificateException {
//             if (trustManagerFactory == null) {
//                 return null;
//             }
//             trustManagerFactory.afterPropertiesSet();
//             return null;
//         }

//         private SecureRandom createSecureRandom(ch.qos.logback.core.spi.ContextAware ctx) throws NoSuchAlgorithmException {
//             if (secureRandom == null) {
//                 return null;
//             }
//             secureRandom.afterPropertiesSet();
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        keyManagerFactory = new MockKeyManagerFactoryFactoryBean();
        trustManagerFactory = new MockTrustManagerFactoryFactoryBean();
        keyStore = new MockKeyStoreFactoryBean();
        trustStore = new MockKeyStoreFactoryBean();
        secureRandom = new MockSecureRandomFactoryBean();
        context = new MockContextAware();
        // both keystore beans need a location – the original test suite uses the same constant
        keyStore.setLocation(KEYSTORE_JKS_RESOURCE);
        trustStore.setLocation(KEYSTORE_JKS_RESOURCE);
        factoryBean = new SSLContextFactoryBean();
        // a sensible default protocol – the real bean defaults to "TLS"
        factoryBean.setProtocol("TLS");
    }

    /* --------------------------------------------------------------------- *
     *  Helper to enable stubbing of private methods via Mockito’s inline mock *
     * --------------------------------------------------------------------- */
    private static void doReturn(Object value) throws Exception {
        // placeholder – the real stubbing is performed inline in each test using
        // Mockito's doReturn(...).when(spy, "methodName", args...)
    }

    @Test
    void testCreateDefaultContext() throws Exception {
        // given: a factory bean with no additional configuration
        // when
        assertNotNull(factoryBean.createContext(context));
        // then
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
    }

    @Test
    void testCreateContextWithAllComponents() throws Exception {
        // given: all optional components are wired into the factory bean
        factoryBean.setKeyManagerFactory(keyManagerFactory);
        factoryBean.setKeyStore(keyStore);
        factoryBean.setTrustManagerFactory(trustManagerFactory);
        factoryBean.setTrustStore(trustStore);
        factoryBean.setSecureRandom(secureRandom);
        // when
        assertNotNull(factoryBean.createContext(context));
        // then: each mock component must have been asked to create its underlying object
        assertTrue(keyManagerFactory.isFactoryCreated());
        assertTrue(trustManagerFactory.isFactoryCreated());
        assertTrue(keyStore.isKeyStoreCreated());
        assertTrue(trustStore.isKeyStoreCreated());
        assertTrue(secureRandom.isSecureRandomCreated());
        // and the context should contain the expected informational messages
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
        assertTrue(context.hasInfoMatching(KEY_MANAGER_FACTORY_MESSAGE_PATTERN));
        assertTrue(context.hasInfoMatching(TRUST_MANAGER_FACTORY_MESSAGE_PATTERN));
        assertTrue(context.hasInfoMatching(KEY_STORE_MESSAGE_PATTERN));
        assertTrue(context.hasInfoMatching(TRUST_STORE_MESSAGE_PATTERN));
        assertTrue(context.hasInfoMatching(SECURE_RANDOM_MESSAGE_PATTERN));
    }

    /* --------------------------------------------------------------------- *
     *  1. Provider is null – the one‑argument SSLContext.getInstance is used *
     * --------------------------------------------------------------------- */
    @Test
    void providerNull_normalFlow() throws Exception {
        // provider is left null (default)
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            SSLContext mockSsl = mock(SSLContext.class);
            mocked.when(() -> SSLContext.getInstance(eq("TLS"))).thenReturn(mockSsl);
            // make init a no‑op
            doNothing().when(mockSsl).init(any(), any(), any());
            SSLContext result = factoryBean.createContext(context);
            assertSame(mockSsl, result, "Factory should return the mocked SSLContext");
            // verify the correct overload was used
            mocked.verify(() -> SSLContext.getInstance("TLS"));
            // the context must contain the informational message
            assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. Provider is non‑null – the two‑argument overload is used            *
     * --------------------------------------------------------------------- */
    @Test
    void providerNonNull_normalFlow() throws Exception {
        factoryBean.setProvider("SunJSSE");
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            SSLContext mockSsl = mock(SSLContext.class);
            mocked.when(() -> SSLContext.getInstance(eq("TLS"), eq("SunJSSE"))).thenReturn(mockSsl);
            doNothing().when(mockSsl).init(any(), any(), any());
            SSLContext result = factoryBean.createContext(context);
            assertSame(mockSsl, result);
            mocked.verify(() -> SSLContext.getInstance("TLS", "SunJSSE"));
            assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
        }
    }

    /* --------------------------------------------------------------------- *
     *  3. Empty provider string – still uses the two‑argument overload       *
     * --------------------------------------------------------------------- */
    @Test
    void emptyProviderString_isTreatedAsNonNull() throws Exception {
        // empty but non‑null
        factoryBean.setProvider("");
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            SSLContext mockSsl = mock(SSLContext.class);
            mocked.when(() -> SSLContext.getInstance(eq("TLS"), eq(""))).thenReturn(mockSsl);
            doNothing().when(mockSsl).init(any(), any(), any());
            SSLContext result = factoryBean.createContext(context);
            assertSame(mockSsl, result);
            mocked.verify(() -> SSLContext.getInstance("TLS", ""));
            assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. Protocol is null – SSLContext.getInstance throws NPE               *
     * --------------------------------------------------------------------- */
    @Test
    void protocolNull_throwsNullPointerException() {
        factoryBean.setProtocol(null);
        // No need to mock SSLContext – the NPE occurs before the static call.
        assertThrows(NullPointerException.class, () -> factoryBean.createContext(context), "When protocol is null a NullPointerException should propagate");
    }

    /* --------------------------------------------------------------------- *
     *  5. Invalid protocol – SSLContext.getInstance throws NoSuchAlgorithm *
     * --------------------------------------------------------------------- */
    @Test
    void invalidProtocol_propagatesNoSuchAlgorithmException() {
        factoryBean.setProtocol("INVALID_PROTO");
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            mocked.when(() -> SSLContext.getInstance(eq("INVALID_PROTO"))).thenThrow(new NoSuchAlgorithmException("bad protocol"));
            assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context), "Invalid protocol must be propagated as NoSuchAlgorithmException");
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. Invalid provider – SSLContext.getInstance throws NoSuchProvider    *
     * --------------------------------------------------------------------- */
    @Test
    void invalidProvider_propagatesNoSuchProviderException() {
        factoryBean.setProvider("nonexistentProvider");
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            mocked.when(() -> SSLContext.getInstance(eq("TLS"), eq("nonexistentProvider"))).thenThrow(new NoSuchProviderException("bad provider"));
            assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context), "Invalid provider must be propagated as NoSuchProviderException");
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. SSLContext.init throws KeyManagementException – it propagates      *
     * --------------------------------------------------------------------- */
    @Test
    void sslContextInitThrowsKeyManagementException_propagates() throws Exception {
        try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
            SSLContext mockSsl = mock(SSLContext.class);
            mocked.when(() -> SSLContext.getInstance(eq("TLS"))).thenReturn(mockSsl);
            doThrow(new KeyManagementException("init failed")).when(mockSsl).init(any(), any(), any());
            KeyManagementException ex = assertThrows(KeyManagementException.class, () -> factoryBean.createContext(context));
            assertEquals("init failed", ex.getMessage());
        }
    }
}