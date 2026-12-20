package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.security.KeyStore;
import java.io.InputStream;
import java.io.IOException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
// import ch.qos.logback.core.util.Resource;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setTrustStore_Test {

    private SSLContextFactoryBean factoryBean;

    private MockKeyStoreFactoryBean trustStore;

//     private MockContextAware context;

    /**
     * Minimal stub that mimics the behaviour of the original {@code MockKeyStoreFactoryBean}
     * used in the upstream tests. It extends {@link KeyStoreFactoryBean} just enough for the
     * {@link SSLContextFactoryBean} test suite to compile and run.
     */
    static class MockKeyStoreFactoryBean extends KeyStoreFactoryBean {

        private boolean created = false;

//         @Override
//         public void setLocation(Resource location) {
//             // In the real test a location is supplied; we simply mark the bean as “created”.
//             created = true;
//         }

        public boolean isKeyStoreCreated() {
            return created;
        }

        /**
         * Returns a minimal, empty {@link KeyStore} instance.
         */
//         @Override
//         public KeyStore getObject() throws Exception {
//             KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
//             ks.load(null, null);
//             return ks;
//         }
    }

    /**
     * Holds constants required by the test suite. Only a dummy {@link Resource}
     * is needed for the {@code setLocation} call.
     */
    static class SSLTestConstants {

//         static final Resource KEYSTORE_JKS_RESOURCE = new Resource() {

//             @Override
//             public InputStream getInputStream() throws IOException {
//                 // No actual keystore file is required for the test.
//                 return null;
//             }

//             @Override
//             public String getDescription() {
//                 return "dummy keystore resource";
//             }
        };
    }

    /**
     * Very small {@link ContextAware} implementation used only as a stub
     * for {@code SSLContextFactoryBean#createContext(ContextAware)}.
     */
    static class SimpleContextAware implements ContextAware {

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

//         @Override
//         public void addInfo(String msg, Object... args) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex, Object... args) {
//         }

//         @Override
//         public void addInfo(String msg, Exception ex) {
//         }

//         @Override
//         public void addInfo(String msg, Exception ex, Object... args) {
//         }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

//         @Override
//         public void addWarn(String msg, Object... args) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex, Object... args) {
//         }

//         @Override
//         public void addWarn(String msg, Exception ex) {
//         }

//         @Override
//         public void addWarn(String msg, Exception ex, Object... args) {
//         }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

//         @Override
//         public void addError(String msg, Object... args) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex, Object... args) {
//         }

//         @Override
//         public void addError(String msg, Exception ex) {
//         }

//         @Override
//         public void addError(String msg, Exception ex, Object... args) {
//         }

        @Override
        public void addStatus(Status status) {
        }

        @Override
        public void setContext(Context context) {
        }

        @Override
        public Context getContext() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        trustStore = new MockKeyStoreFactoryBean();
        context = new SimpleContextAware();
    }

    /**
     * Supplies a {@code null} and a real {@link MockKeyStoreFactoryBean} instance for the
     * parameterized test above.
     */
    private static Stream<Arguments> provideKeyStoreVariants() {
        MockKeyStoreFactoryBean mock = new MockKeyStoreFactoryBean();
        return Stream.of(Arguments.of((KeyStoreFactoryBean) null), Arguments.of(mock));
    }

    @Test
    void testSetTrustStore_assignsTrustStore() {
        factoryBean.setTrustStore(trustStore);
        assertSame(trustStore, factoryBean.getTrustStore(), "The trustStore set via setTrustStore should be returned by getTrustStore");
    }

    @Test
    void testCreateContextUsesConfiguredTrustStore() throws Exception {
        // Configure the trust store location so that it can be loaded.
        trustStore.setLocation(SSLTestConstants.KEYSTORE_JKS_RESOURCE);
        factoryBean.setTrustStore(trustStore);
        // When
        assertNotNull(factoryBean.createContext(context), "createContext should return a non‑null SSLContext when a trustStore is configured");
        // Then – the mock trust store should have been asked to create its underlying KeyStore.
        assertTrue(trustStore.isKeyStoreCreated(), "The configured trustStore should have been created during context creation");
    }

    /**
     * Verify that a {@code null} argument clears the previously configured trust store.
     */
    @Test
    void testSetTrustStore_withNullClearsPrevious() {
        // Arrange – first set a non‑null store
        factoryBean.setTrustStore(trustStore);
        assertNotNull(factoryBean.getTrustStore(), "Pre‑condition: trustStore should be set");
        // Act – now set null
        factoryBean.setTrustStore(null);
        // Assert
        assertNull(factoryBean.getTrustStore(), "Setting a null trustStore should clear the configuration");
    }

    /**
     * Ensure that a second call to {@code setTrustStore} overwrites the earlier value.
     */
    @Test
    void testSetTrustStore_overwritesPreviousValue() {
        // First store
        MockKeyStoreFactoryBean first = new MockKeyStoreFactoryBean();
        factoryBean.setTrustStore(first);
        assertSame(first, factoryBean.getTrustStore(), "First trustStore should be stored");
        // Second store
        MockKeyStoreFactoryBean second = new MockKeyStoreFactoryBean();
        factoryBean.setTrustStore(second);
        // Verify that the second instance is now returned
        assertSame(second, factoryBean.getTrustStore(), "The later trustStore should replace the earlier one");
        assertNotSame(first, factoryBean.getTrustStore(), "The earlier trustStore must no longer be referenced");
    }

    /**
     * Parameterized test that verifies {@code setTrustStore} accepts both {@code null}
     * and a valid {@link KeyStoreFactoryBean} without throwing.
     *
     * @param ks the key store to set (may be {@code null})
     */
    @ParameterizedTest
    @MethodSource("provideKeyStoreVariants")
    void testSetTrustStore_acceptsVariousInputs(KeyStoreFactoryBean ks) {
        // When – no exception should be thrown
        assertDoesNotThrow(() -> factoryBean.setTrustStore(ks), "setTrustStore should accept null or non‑null arguments without throwing");
        // Then – the getter must return exactly what was supplied
        assertSame(ks, factoryBean.getTrustStore(), "getTrustStore must return the same instance that was set");
    }

    /**
     * Demonstrates that a Mockito mock can be used as a {@link KeyStoreFactoryBean}
     * and that the factory bean stores the reference correctly.
     */
    @Test
    void testSetTrustStore_withMockitoMock() {
        // Create a Mockito mock of the abstract type (or interface) KeyStoreFactoryBean
        KeyStoreFactoryBean mockKs = mock(KeyStoreFactoryBean.class);
        // When
        factoryBean.setTrustStore(mockKs);
        // Then – the mock should be stored unchanged
        assertSame(mockKs, factoryBean.getTrustStore(), "Mockito mock should be stored and returned unchanged");
    }

//     @Override
//     public void addInfo(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Exception ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Throwable ex, String... args) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Exception ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Exception ex) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Exception ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Exception ex) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Exception ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Exception ex) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Exception ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addWarn(String msg, Throwable ex, Object... args) {
//         // no‑op
//     }

//     @Override
//     public void addError(String msg, Throwable ex, Object... args) {
//         // no‑op
//     }
}