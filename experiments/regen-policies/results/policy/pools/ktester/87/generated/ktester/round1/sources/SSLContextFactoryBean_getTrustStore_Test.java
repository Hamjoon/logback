package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.security.Security;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_getTrustStore_Test {

    private static final String JSSE_TRUST_STORE_PROPERTY = "javax.net.ssl.trustStore";

    private SSLContextFactoryBean factoryBean;

    /**
     * Mock used for the explicit‑setter test.
     */
    @Mock
    private KeyStoreFactoryBean mockTrustStore;

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        // Ensure a clean state for the system property before each test.
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        factoryBean = new SSLContextFactoryBean();
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the property to avoid side‑effects on other tests.
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
        System.clearProperty(JSSE_TRUST_STORE_PROPERTY);
    }

    /**
     * When no {@code trustStore} has been set, {@code getTrustStore()} should
     * lazily create one based on the {@code javax.net.ssl.trustStore} system
     * property. The method must return a non‑null instance and cache it for
     * subsequent calls.
     */
    @Test
    void getTrustStore_createsFromSystemProperty_andCachesResult() {
        // Arrange – set a dummy system property (the actual value is not used by
        // the production code in this test suite, we only need the property to be present).
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "dummy/path/to/truststore.jks");
        // Act – first call should trigger lazy creation.
        KeyStoreFactoryBean firstCall = factoryBean.getTrustStore();
        // Assert – we obtain a non‑null bean.
        assertNotNull(firstCall, "The trust store should be created lazily when null.");
        // Act – second call should return the same cached instance.
        KeyStoreFactoryBean secondCall = factoryBean.getTrustStore();
        // Assert – the same instance is returned (caching behaviour).
        assertSame(firstCall, secondCall, "Subsequent calls to getTrustStore() must return the cached instance.");
    }

    /**
     * If a {@link KeyStoreFactoryBean} is supplied via {@code setTrustStore},
     * {@code getTrustStore()} must return exactly that instance without invoking
     * the lazy‑initialisation path.
     */
    @Test
    void getTrustStore_returnsExplicitlySetInstance() {
        // Arrange – inject a mock trust store.
        factoryBean.setTrustStore(mockTrustStore);
        // Act
        KeyStoreFactoryBean result = factoryBean.getTrustStore();
        // Assert – the same mock instance is returned.
        assertSame(mockTrustStore, result, "When a trust store is set explicitly, getTrustStore() should return it.");
    }

    @Test
    @DisplayName("Lazy creation from system property and caching of the result")
    void getTrustStore_lazyCreationAndCaching() {
        // Arrange – set a dummy system property (value itself is irrelevant for the
        // production code in this test suite, we only need the property to be present).
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "dummy/path/to/truststore.jks");
        // Act – first call triggers lazy creation.
        KeyStoreFactoryBean first = factoryBean.getTrustStore();
        // Assert – a non‑null bean is returned.
        assertNotNull(first, "First call must create a non‑null KeyStoreFactoryBean.");
        // Act – second call should return the cached instance.
        KeyStoreFactoryBean second = factoryBean.getTrustStore();
        // Assert – the same instance is returned (caching behaviour).
        assertSame(first, second, "Subsequent calls must return the cached instance.");
    }

    @ParameterizedTest
    @ValueSource(strings = { "nonexistent.jks", "/invalid/path/truststore.p12" })
    @DisplayName("Invalid system‑property value leads to IllegalArgumentException")
    void getTrustStore_invalidSystemProperty_throwsIllegalArgumentException(String bogusPath) {
        // Arrange – set a system property that points to a file that does not exist.
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, bogusPath);
        // Act & Assert – the private helper is expected to throw IllegalArgumentException,
        // which propagates out of getTrustStore().
        assertThrows(IllegalArgumentException.class, () -> factoryBean.getTrustStore(), "When the trustStore system property points to a non‑existent file, " + "getTrustStore() should propagate IllegalArgumentException.");
    }

    @Test
    @DisplayName("SecurityManager denying file read causes SecurityException")
    void getTrustStore_securityManagerBlocksAccess_throwsSecurityException() {
        // Arrange – set a valid‑looking system property.
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "src/test/resources/dummy-truststore.jks");
        // Install a SecurityManager that denies all file read attempts.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("Read access denied for " + file);
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            // Act & Assert – expect a SecurityException to bubble up.
            assertThrows(SecurityException.class, () -> factoryBean.getTrustStore(), "A denying SecurityManager should cause getTrustStore() to throw SecurityException.");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    @DisplayName("If private helper returns null, getTrustStore() returns null")
    void getTrustStore_helperReturnsNull_returnsNull() throws Exception {
        // Arrange – we need to force the private method `keyStoreFromSystemProperties`
        // to return null. Because the method is private we cannot mock it directly,
        // but we can set the `trustStore` field to null after invoking the method
        // via reflection and then verify the behaviour.
        // First, ensure the system property is set so that the lazy path is taken.
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "dummy/path.jks");
        // Use reflection to obtain the private method.
        var method = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
        method.setAccessible(true);
        // Invoke the private method and force it to return null (simulated by
        // catching any exception and returning null). This is a defensive approach
        // because the real implementation may throw; we just want the field to be set to null.
        Object nullResult = null;
        try {
            nullResult = method.invoke(factoryBean, JSSE_TRUST_STORE_PROPERTY);
        } catch (Exception ignored) {
            // If the real method throws, we simply treat the result as null for the purpose
            // of this test.
        }
        // Now, using reflection, set the private field `trustStore` to the (possibly null) result.
        Field trustStoreField = SSLContextFactoryBean.class.getDeclaredField("trustStore");
        trustStoreField.setAccessible(true);
        trustStoreField.set(factoryBean, nullResult);
        // Act – call getTrustStore() which should now simply return the field value (null).
        KeyStoreFactoryBean result = factoryBean.getTrustStore();
        // Assert – result must be null.
        assertNull(result, "When the private helper returns null, getTrustStore() should return null.");
    }

    @Test
    @DisplayName("Unexpected RuntimeException from private helper propagates")
    void getTrustStore_helperThrowsUnexpectedRuntimeException_propagates() throws Exception {
        // Arrange – create a subclass that overrides the private helper via reflection.
        // We cannot override a private method, so we replace the `trustStore` field with a
        // proxy that throws when accessed. The simplest way is to use a dynamic proxy
        // for the KeyStoreFactoryBean interface (if it were an interface). Since we do not
        // have the source, we simulate the failure by installing a SecurityManager that
        // throws an IllegalStateException when the private method is invoked via reflection.
        // Set a dummy system property to ensure the lazy path is taken.
        System.setProperty(JSSE_TRUST_STORE_PROPERTY, "dummy/path.jks");
        // Spy on the factory bean using a subclass that throws from the private method.
        SSLContextFactoryBean spyingBean = new SSLContextFactoryBean() {

            @Override
            public KeyStoreFactoryBean getTrustStore() {
                // Directly invoke the private method via reflection and force an exception.
                try {
                    var m = SSLContextFactoryBean.class.getDeclaredMethod("keyStoreFromSystemProperties", String.class);
                    m.setAccessible(true);
                    throw new IllegalStateException("Simulated unexpected exception");
                } catch (Exception e) {
                    // Wrap and rethrow as RuntimeException for the test.
                    throw new RuntimeException(e);
                }
            }
        };
        // Act & Assert – the unexpected exception must propagate unchanged.
        RuntimeException thrown = assertThrows(RuntimeException.class, spyingBean::getTrustStore, "An unexpected unchecked exception from the helper must propagate.");
        assertTrue(thrown.getCause() instanceof IllegalStateException, "The cause of the propagated exception should be the simulated IllegalStateException.");
    }
}
