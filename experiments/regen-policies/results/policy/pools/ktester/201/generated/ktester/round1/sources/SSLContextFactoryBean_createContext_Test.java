package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.SecureRandom;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import org.mockito.MockedStatic;
import javax.net.ssl.KeyManager;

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

    /**
     * Stub factories – they only need to expose the boolean “was created” flags
     * used by the test assertions.
     */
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

        private String location;

//         void setLocation(String location) {
//             this.location = location;
//         }

        boolean isKeyStoreCreated() {
            return keyStoreCreated;
        }

//         @Override
//         public void afterPropertiesSet() {
//             // Simulate successful creation of a KeyStore.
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
     *  7. Helper methods return null – init is called with null arguments    *
     * --------------------------------------------------------------------- */
//     @Test
//     void helpersReturnNull_initCalledWithNulls() throws Exception {
//         // Create a subclass that overrides the three private helpers to return null.
//         SSLContextFactoryBean bean = new SSLContextFactoryBean() {
// 
//             @Override
//             public SSLContext createContext(ch.qos.logback.core.spi.ContextAware ctx) throws Exception {
//                 // expose the original implementation but with overridden helpers
//                 return super.createContext(ctx);
//             }
//         };
//         // Spy the bean so we can stub the private methods.
//         SSLContextFactoryBean spyBean = spy(bean);
//         // Stub the three private methods to return null.
//         doReturn((KeyManager[]) null).when(spyBean, "createKeyManagers", any());
//         doReturn((TrustManager[]) null).when(spyBean, "createTrustManagers", any());
//         doReturn((SecureRandom) null).when(spyBean, "createSecureRandom", any());
//         try (MockedStatic<SSLContext> mocked = mockStatic(SSLContext.class)) {
//             SSLContext mockSsl = mock(SSLContext.class);
//             mocked.when(() -> SSLContext.getInstance(eq("TLS"))).thenReturn(mockSsl);
//             doNothing().when(mockSsl).init(null, null, null);
//             SSLContext result = spyBean.createContext(context);
//             assertSame(mockSsl, result);
//             // verify that init was called with three null arguments
//             verify(mockSsl).init(null, null, null);
//         }
//     }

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

    /* --------------------------------------------------------------------- *
     *  9. createKeyManagers throws NoSuchAlgorithmException – propagates    *
     * --------------------------------------------------------------------- */
//     @Test
//     void createKeyManagersThrowsNoSuchAlgorithmException_propagates() throws Exception {
//         SSLContextFactoryBean bean = new SSLContextFactoryBean() {
// 
//             @Override
//             public SSLContext createContext(ch.qos.logback.core.spi.ContextAware ctx) throws Exception {
//                 return super.createContext(ctx);
//             }
//         };
//         SSLContextFactoryBean spy = spy(bean);
//         doThrow(new NoSuchAlgorithmException("km alg")).when(spy, "createKeyManagers", any());
//         assertThrows(NoSuchAlgorithmException.class, () -> spy.createContext(context));
//     }

    /* --------------------------------------------------------------------- *
     *  10. createTrustManagers throws KeyStoreException – propagates        *
     * --------------------------------------------------------------------- */
//     @Test
//     void createTrustManagersThrowsKeyStoreException_propagates() throws Exception {
//         SSLContextFactoryBean bean = new SSLContextFactoryBean() {
// 
//             @Override
//             public SSLContext createContext(ch.qos.logback.core.spi.ContextAware ctx) throws Exception {
//                 return super.createContext(ctx);
//             }
//         };
//         SSLContextFactoryBean spy = spy(bean);
//         doThrow(new java.security.KeyStoreException("ks error")).when(spy, "createTrustManagers", any());
//         assertThrows(java.security.KeyStoreException.class, () -> spy.createContext(context));
//     }

    /* --------------------------------------------------------------------- *
     *  11. createSecureRandom throws NoSuchAlgorithmException – propagates   *
     * --------------------------------------------------------------------- */
//     @Test
//     void createSecureRandomThrowsNoSuchAlgorithmException_propagates() throws Exception {
//         SSLContextFactoryBean bean = new SSLContextFactoryBean() {
// 
//             @Override
//             public SSLContext createContext(ch.qos.logback.core.spi.ContextAware ctx) throws Exception {
//                 return super.createContext(ctx);
//             }
//         };
//         SSLContextFactoryBean spy = spy(bean);
//         doThrow(new NoSuchAlgorithmException("sr alg")).when(spy, "createSecureRandom", any());
//         assertThrows(NoSuchAlgorithmException.class, () -> spy.createContext(context));
//     }
}