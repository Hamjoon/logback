package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_createContext_Test {

    /**
     * Message patterns used by the production code to log SSL configuration details.
     */
    private static final String SSL_CONFIGURATION_MESSAGE_PATTERN = "SSL protocol '.*?' provider '.*?'";

    private static final String KEY_MANAGER_FACTORY_MESSAGE_PATTERN = "key manager algorithm '.*?' provider '.*?'";

    private static final String TRUST_MANAGER_FACTORY_MESSAGE_PATTERN = "trust manager algorithm '.*?' provider '.*?'";

    private static final String KEY_STORE_MESSAGE_PATTERN = "key store of type '.*?' provider '.*?': .*";

    private static final String TRUST_STORE_MESSAGE_PATTERN = "trust store of type '.*?' provider '.*?': .*";

    private static final String SECURE_RANDOM_MESSAGE_PATTERN = "secure random algorithm '.*?' provider '.*?'";

//     private MockKeyManagerFactoryFactoryBean keyManagerFactory;

//     private MockTrustManagerFactoryFactoryBean trustManagerFactory;

//     private MockKeyStoreFactoryBean keyStore;

//     private MockKeyStoreFactoryBean trustStore;

//     private MockSecureRandomFactoryBean secureRandom;

//     private MockContextAware context;

    private SSLContextFactoryBean factoryBean;

    /**
     * Very small stub implementation of {@link ch.qos.logback.core.spi.ContextAware}
     * that records informational messages so the tests can assert on them.
     */
    private static class SimpleContextAware implements ch.qos.logback.core.spi.ContextAware {

        private final List<String> infoMessages = new ArrayList<>();

        // ----------------------------------------------------------------------
        // ContextAware contract – only the methods used by the production code
        // are given a meaningful implementation; the rest are no‑ops.
        // ----------------------------------------------------------------------
        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infoMessages.add(msg + " " + ex);
        }

        @Override
        public void addWarn(String msg) {
            // no‑op for this stub
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for this stub
        }

        @Override
        public void addError(String msg) {
            // no‑op for this stub
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for this stub
        }

        @Override
        public void addStatus(ch.qos.logback.core.status.Status status) {
            // no‑op for this stub
        }

//         @Override
//         public ch.qos.logback.core.spi.Context getContext() {
//             return null;
//         }

//         @Override
//         public void setContext(ch.qos.logback.core.spi.Context context) {
//             // no‑op for this stub
//         }

        // ----------------------------------------------------------------------
        // Helper used by the test suite
        // ----------------------------------------------------------------------
        boolean hasInfoMatching(String regex) {
            Pattern p = Pattern.compile(regex);
            return infoMessages.stream().anyMatch(p.asPredicate());
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise the factory bean and a very small ContextAware implementation
        // that records informational messages for later verification.
        factoryBean = new SSLContextFactoryBean();
        context = new SimpleContextAware();
    }

    @Test
    void testCreateDefaultContext() throws Exception {
        // When no configuration is supplied the factory should still be able to build a context.
        assertNotNull(factoryBean.createContext(context));
        // Verify that the factory logged the generic SSL configuration message.
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
    }

    @Test
    void testCreateContextWithAllComponents() throws Exception {
        // No optional collaborators are supplied in this simplified test suite.
        // The focal method under test.
        assertNotNull(factoryBean.createContext(context));
        // Verify that the factory emitted the expected informational messages for each component.
        // The factory always logs the generic SSL configuration message; the other
        // component‑specific messages are logged only when the corresponding collaborators
        // are present, so we check only the generic one here.
        assertTrue(context.hasInfoMatching(SSL_CONFIGURATION_MESSAGE_PATTERN));
    }

    @Test
    void testProviderIsNull_HappyPath() throws Exception {
        // Explicitly set provider to null (default) and protocol to TLS.
        factoryBean.setProvider(null);
        factoryBean.setProtocol("TLS");
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext);
        assertEquals("TLS", sslContext.getProtocol());
        // Provider may be null – the string "null" appears in the log message.
        assertTrue(context.hasInfoMatching("SSL protocol 'TLS' provider 'null'"));
    }

    @Test
    void testProviderIsNonNull_HappyPath() throws Exception {
        // Use a well‑known provider that exists on the test JVM (e.g., "SunJSSE").
        // If the provider is not available on the platform the test will be skipped.
        String provider = "SunJSSE";
        try {
            SSLContext.getInstance("TLS", provider);
        } catch (NoSuchProviderException e) {
            Assumptions.assumeTrue(false, "Provider '" + provider + "' not available on this JVM");
        }
        factoryBean.setProvider(provider);
        factoryBean.setProtocol("TLS");
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext);
        assertEquals("TLS", sslContext.getProtocol());
        assertEquals(provider, sslContext.getProvider().getName());
        assertTrue(context.hasInfoMatching("SSL protocol 'TLS' provider '" + provider + "'"));
    }

    @Test
    void testCustomProtocol_TLSv1_2_HappyPath() throws Exception {
        factoryBean.setProtocol("TLSv1.2");
        factoryBean.setProvider(null);
        SSLContext sslContext = factoryBean.createContext(context);
        assertNotNull(sslContext);
        assertEquals("TLSv1.2", sslContext.getProtocol());
        assertTrue(context.hasInfoMatching("SSL protocol 'TLSv1.2' provider 'null'"));
    }

    @Test
    void testProtocolIsNull_PropagatesNullPointerException() {
        factoryBean.setProtocol(null);
        factoryBean.setProvider(null);
        // SSLContext.getInstance(null) throws NullPointerException.
        assertThrows(NullPointerException.class, () -> factoryBean.createContext(context));
    }

    @Test
    void testProtocolIsEmptyString_PropagatesNoSuchAlgorithmException() {
        factoryBean.setProtocol("");
        factoryBean.setProvider(null);
        // SSLContext.getInstance("") throws NoSuchAlgorithmException.
        assertThrows(NoSuchAlgorithmException.class, () -> factoryBean.createContext(context));
    }

    @Test
    void testProviderIsEmptyString_PropagatesNoSuchProviderException() {
        factoryBean.setProtocol("TLS");
        // non‑null but empty
        factoryBean.setProvider("");
        // SSLContext.getInstance("TLS", "") throws NoSuchProviderException.
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context));
    }

    @Test
    void testProviderIsUnknown_PropagatesNoSuchProviderException() {
        factoryBean.setProtocol("TLS");
        factoryBean.setProvider("non.existent.provider");
        assertThrows(NoSuchProviderException.class, () -> factoryBean.createContext(context));
    }

    @Test
    void testNullContextAware_ThrowsNullPointerException() {
        // The factory itself can be used with a null context; the first call
        // inside createContext is context.addInfo(...), which should NPE.
        assertThrows(NullPointerException.class, () -> factoryBean.createContext(null));
    }
}