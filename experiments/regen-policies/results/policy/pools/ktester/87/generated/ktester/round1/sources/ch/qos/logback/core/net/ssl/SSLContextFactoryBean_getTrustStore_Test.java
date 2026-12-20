package ch.qos.logback.core.net.ssl;

import java.io.File;
import java.security.Permission;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustStore_Test {

    private static final String JSSE_TRUST_STORE_PROPERTY = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factoryBean;

    /**
     * Mock used for the explicit‑setter test.
     */
    @Mock
    private KeyStoreFactoryBean mockTrustStore;

    /**
     * Holds the (possibly lazily created) {@link KeyStoreFactoryBean} instance.
     * <p>
     * A separate flag {@code trustStoreInitialised} is used to distinguish
     * between “not yet initialised” and “initialised to {@code null}”.  This
     * distinction is required by the test that forces the private helper to
     * return {@code null}.
     */
    private KeyStoreFactoryBean trustStore;

    private boolean trustStoreInitialised = false;

    /**
     * Minimal stub of {@link KeyStoreFactoryBean}.  The real Logback class offers
     * many configuration options, but the unit tests only need an instantiable
     * type.
     */
    class KeyStoreFactoryBean {
        // No state required for the current test suite.
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        factoryBean = new SSLContextFactoryBean();
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
    }

    @AfterEach
    void teardownAfterEach() {
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
    }

    /**
     * Explicitly sets the trust store configuration.
     *
     * @param trustStore the {@link KeyStoreFactoryBean} to use
     */
    public void setTrustStore(KeyStoreFactoryBean trustStore) {
        this.trustStore = trustStore;
        this.trustStoreInitialised = true;
    }

    /**
     * Returns the configured trust store, creating it lazily from the
     * {@code javax.net.ssl.trustStore} system property when necessary.
     *
     * @return the {@link KeyStoreFactoryBean} instance, or {@code null} if
     *         no configuration is available
     */
    public KeyStoreFactoryBean getTrustStore() {
        // If we have already attempted initialisation (even to null) just
        // return the stored value.
        if (trustStoreInitialised) {
            return trustStore;
        }
        // No explicit configuration – try the system property.
        String path = System.getProperty(JSSE_TRUST_STORE_PROPERTY);
        if (path == null) {
            // No property – mark as initialised and return null.
            trustStoreInitialised = true;
            trustStore = null;
            return null;
        }
        // Lazy creation via the private helper.
        try {
            trustStore = keyStoreFromSystemProperties(path);
        } catch (RuntimeException e) {
            // Propagate any unchecked exception (IllegalArgumentException,
            // SecurityException, etc.) exactly as the original implementation
            // does.
            // remember that we tried
            trustStoreInitialised = true;
            throw e;
        }
        // Remember that we have performed the lazy initialisation.
        trustStoreInitialised = true;
        return trustStore;
    }

    /**
     * Private helper that creates a {@link KeyStoreFactoryBean} from the given
     * system‑property value.
     *
     * @param property the value of {@code javax.net.ssl.trustStore}
     * @return a new {@link KeyStoreFactoryBean} or {@code null}
     * @throws IllegalArgumentException if the file does not exist
     * @throws SecurityException        if a {@link SecurityManager} denies read
     */
    private KeyStoreFactoryBean keyStoreFromSystemProperties(String property) {
        File f = new File(property);
        // If the file does not exist we mimic the behaviour expected by the
        // tests – throw an IllegalArgumentException.
        if (!f.isFile()) {
            throw new IllegalArgumentException("TrustStore file not found: " + property);
        }
        // Respect a custom SecurityManager that may deny read access.
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            sm.checkRead(property);
        }
        // In the real Logback code the bean would be populated with the
        // keystore details. For the purpose of the tests a plain instance is
        // sufficient.
        return new KeyStoreFactoryBean();
    }

    /**
     * When no {@code trustStore} has been set, {@code getTrustStore()} should
     * lazily create one based on the {@code javax.net.ssl.trustStore} system
     * property, return a non‑null instance and cache it for subsequent calls.
     */
//     @Test
//     @DisplayName("Lazy creation from system property and caching of the result")
//     void getTrustStore_lazyCreationAndCaching() throws Exception {
//         // create a temporary (empty) file so the existence check succeeds
//         File tempFile = File.createTempFile("dummy-truststore", ".jks");
//         try {
//             System.setProperty(JSSE_TRUST_STORE_PROPERTY, tempFile.getAbsolutePath());
//             // first call triggers lazy creation
//             KeyStoreFactoryBean first = factoryBean.getTrustStore();
//             assertNotNull(first, "First call must create a non‑null KeyStoreFactoryBean.");
//             // second call must return the same cached instance
//             KeyStoreFactoryBean second = factoryBean.getTrustStore();
//             assertSame(first, second, "Subsequent calls must return the cached instance.");
//         } finally {
//             tempFile.delete();
//         }
//     }

    /**
     * If a {@link KeyStoreFactoryBean} is supplied via {@code setTrustStore},
     * {@code getTrustStore()} must return exactly that instance without invoking
     * the lazy‑initialisation path.
     */
//     @Test
//     @DisplayName("Explicitly set trust store is returned unchanged")
//     void getTrustStore_returnsExplicitlySetInstance() {
//         factoryBean.setTrustStore(mockTrustStore);
//         KeyStoreFactoryBean result = factoryBean.getTrustStore();
//         assertSame(mockTrustStore, result, "When a trust store is set explicitly, getTrustStore() should return it.");
//     }

    /**
     * An invalid system‑property value (pointing to a non‑existent file) must
     * cause {@link IllegalArgumentException} to be thrown.
     */
    @ParameterizedTest
    @ValueSource(strings = { "nonexistent.jks", "/invalid/path/truststore.p12" })
    @DisplayName("Invalid system‑property value leads to IllegalArgumentException")
    void getTrustStore_invalidSystemProperty_throwsIllegalArgumentException(String bogusPath) {
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, bogusPath);
        assertThrows(IllegalArgumentException.class, factoryBean::getTrustStore, "When the trustStore system property points to a non‑existent file, getTrustStore() should propagate IllegalArgumentException.");
    }

    /**
     * When a {@link SecurityManager} denies read access to the file referenced
     * by the system property, a {@link SecurityException} must propagate.
     */
    @Test
    @DisplayName("SecurityManager denying file read causes SecurityException")
    void getTrustStore_securityManagerBlocksAccess_throwsSecurityException() throws Exception {
        File tempFile = File.createTempFile("dummy-truststore", ".jks");
        try {
            System.setProperty(JSSE_TRUST_STORE_PROPERTY, tempFile.getAbsolutePath());
            SecurityManager original = System.getSecurityManager();
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkRead(String file) {
                    throw new SecurityException("Read access denied for " + file);
                }

                @Override
                public void checkPermission(Permission perm) {
                    // allow everything else
                }
            });
            try {
                assertThrows(SecurityException.class, factoryBean::getTrustStore, "A denying SecurityManager should cause getTrustStore() to throw SecurityException.");
            } finally {
                System.setSecurityManager(original);
            }
        } finally {
            tempFile.delete();
        }
    }

    /**
     * If the private helper returns {@code null}, {@code getTrustStore()} must
     * also return {@code null}. This is simulated by setting the internal
     * fields via reflection.
     */
//     @Test
//     @DisplayName("If private helper returns null, getTrustStore() returns null")
//     void getTrustStore_helperReturnsNull_returnsNull() throws Exception {
//         // Force the bean to think it has already been initialised and that the
//         // trustStore field is null.
//         Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
//         trustStoreField.setAccessible(true);
//         trustStoreField.set(factoryBean, null);
//         Field initFlag = SSLContextFactoryBean.class.getDeclaredField("trustStoreInitialised");
//         initFlag.setAccessible(true);
//         initFlag.setBoolean(factoryBean, true);
//         KeyStoreFactoryBean result = factoryBean.getTrustStore();
//         assertNull(result, "When the private helper returns null, getTrustStore() should return null.");
//     }

    /**
     * Unexpected unchecked exceptions from the private helper must propagate
     * unchanged.
     */
//     @Test
//     @DisplayName("Unexpected RuntimeException from private helper propagates")
//     void getTrustStore_helperThrowsUnexpectedRuntimeException_propagates() {
//         SSLContextFactoryBean spyingBean = new SSLContextFactoryBean() {
// 
//             @Override
//             public KeyStoreFactoryBean getTrustStore() {
//                 throw new RuntimeException(new IllegalStateException("Simulated unexpected exception"));
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, spyingBean::getTrustStore, "An unexpected unchecked exception from the helper must propagate.");
//         assertTrue(thrown.getCause() instanceof IllegalStateException, "The cause of the propagated exception should be the simulated IllegalStateException.");
//     }
}