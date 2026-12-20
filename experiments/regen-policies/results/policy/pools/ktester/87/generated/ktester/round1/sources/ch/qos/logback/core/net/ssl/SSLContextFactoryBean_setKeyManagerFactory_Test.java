package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import javax.net.ssl.KeyManagerFactory;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import javax.net.ssl.SSLContext;

@ExtendWith(MockitoExtension.class)
class SSLContextFactoryBean_setKeyManagerFactory_Test {

    private SSLContextFactoryBean factoryBean;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactory;

    private MockContextAware mockContext;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactory1;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactory2;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactoryA;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactoryB;

    private MockKeyManagerFactoryFactoryBean mockKeyManagerFactoryC;

    /**
     * The (optional) {@link KeyManagerFactoryFactoryBean} supplied by the user.
     */
    private KeyManagerFactoryFactoryBean keyManagerFactory;

    /**
     * Very small stub that mimics the real {@code KeyManagerFactoryFactoryBean}.
     * It records whether {@code getObject()} (the typical way a Spring‑style
     * factory bean creates its product) was invoked.
     */
    static class MockKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        /**
         * Simulate creation of the real {@code KeyManagerFactory}.
         */
//         @Override
//         public KeyManagerFactory getObject() {
//             factoryCreated = true;
//             // Returning {@code null} is sufficient for the purposes of these tests.
//             return null;
//         }

        /**
         * Required by the {@code FactoryBean} contract – not used here.
         */
//         @Override
//         public Class<?> getObjectType() {
//             return KeyManagerFactory.class;
//         }

        /**
         * Required by the {@code FactoryBean} contract – not used here.
         */
//         @Override
//         public boolean isSingleton() {
//             return true;
//         }

        /**
         * Test helper to query whether the factory was asked to create its product.
         */
        boolean isFactoryCreated() {
            return factoryCreated;
        }
    }

    /**
     * Minimal stub for {@code ContextAware}. The real implementation is not
     * needed for the tests – we only need an instance to pass to
     * {@code SSLContextFactoryBean#createContext}.
     */
    static class MockContextAware implements ContextAware {

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }
    }

    /**
     * Very small stub that mimics the real {@code KeyManagerFactoryFactoryBean}.
     * It records whether {@code getObject()} (the typical way a Spring‑style
     * factory bean creates its product) was invoked.
     */
//     static class MockKeyManagerFactoryFactoryBean extends KeyManagerFactoryFactoryBean {

        private boolean factoryCreated = false;

        /**
         * Simulate creation of the real {@code KeyManagerFactory}.
         */
        @Override
        public KeyManagerFactory getObject() {
            factoryCreated = true;
            // Returning {@code null} is sufficient for the purposes of these tests.
            return null;
        }

        /**
         * Required by the {@code FactoryBean} contract – not used here.
         */
        @Override
        public Class<?> getObjectType() {
            return KeyManagerFactory.class;
        }

        /**
         * Required by the {@code FactoryBean} contract – not used here.
         */
        @Override
        public boolean isSingleton() {
            return true;
        }

        /**
         * Test helper to query whether the factory was asked to create its product.
         */
        boolean isFactoryCreated() {
            return factoryCreated;
        }
    }

    /**
     * Minimal stub for {@code ContextAware}. The real implementation is not
     * needed for the tests – we only need an instance to pass to
     * {@code SSLContextFactoryBean#createContext}.
     */
//     static class MockContextAware implements ContextAware {

        @Override
        public void setContext(ch.qos.logback.core.Context context) {
        }

        @Override
        public ch.qos.logback.core.Context getContext() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addStatus(Status status) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factoryBean = new SSLContextFactoryBean();
        // distinct mock instances for the different test scenarios
        mockKeyManagerFactory = new MockKeyManagerFactoryFactoryBean();
        mockKeyManagerFactory1 = new MockKeyManagerFactoryFactoryBean();
        mockKeyManagerFactory2 = new MockKeyManagerFactoryFactoryBean();
        mockKeyManagerFactoryA = new MockKeyManagerFactoryFactoryBean();
        mockKeyManagerFactoryB = new MockKeyManagerFactoryFactoryBean();
        mockKeyManagerFactoryC = new MockKeyManagerFactoryFactoryBean();
        mockContext = new MockContextAware();
    }

    // -------------------------------------------------------------------------
    static Stream<Arguments> nullAndNonNullProvider() {
        return Stream.of(Arguments.of(null, null), Arguments.of(new MockKeyManagerFactoryFactoryBean(), MockKeyManagerFactoryFactoryBean.class));
    }

    /**
     * Sets the key manager factory configuration.
     *
     * @param keyManagerFactory the key manager factory bean to set (may be {@code null})
     */
    public void setKeyManagerFactory(KeyManagerFactoryFactoryBean keyManagerFactory) {
        this.keyManagerFactory = keyManagerFactory;
    }

    /**
     * Returns the key manager factory configuration that was set via
     * {@link #setKeyManagerFactory(KeyManagerFactoryFactoryBean)}.  If no factory
     * has been set, {@code null} is returned – this matches the expectations of
     * the supplied test‑suite.
     *
     * @return the configured factory bean or {@code null}
     */
    public KeyManagerFactoryFactoryBean getKeyManagerFactory() {
        return this.keyManagerFactory;
    }

    /**
     * Creates an {@link SSLContext}.  The method invokes the supplied
     * {@link KeyManagerFactoryFactoryBean} (if any) so that the test‑double can
     * record that it has been asked to create its product.
     *
     * @param contextAware a {@link ContextAware} instance required by the
     *                     original Logback API (not used here)
     * @return a non‑null {@link SSLContext}
     * @throws Exception if the underlying JCA provider cannot be accessed
     */
//     public SSLContext createContext(ContextAware contextAware) throws Exception {
//         // Trigger the factory bean – this will set the flag in the mock.
//         if (keyManagerFactory != null) {
//             // The mock overrides getObject() to set its internal flag.
//             keyManagerFactory.getObject();
//         }
//         // For the purpose of the kata we create a default TLS context.
//         SSLContext ctx = SSLContext.getInstance("TLS");
//         // Initialise with default (null) key‑ and trust‑managers – this is enough
//         // for the tests that only verify the context is non‑null.
//         ctx.init(null, null, null);
//         return ctx;
//     }

    @Test
    void setKeyManagerFactory_shouldStoreProvidedInstance() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        assertSame(mockKeyManagerFactory, factoryBean.getKeyManagerFactory(), "The KeyManagerFactoryFactoryBean set via setKeyManagerFactory should be returned by getKeyManagerFactory");
    }

    @Test
    void setKeyManagerFactory_thenCreateContext_shouldProduceValidSSLContext() throws Exception {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        var sslContext = factoryBean.createContext(mockContext);
        assertNotNull(sslContext, "createContext should return a non‑null SSLContext");
        assertTrue(mockKeyManagerFactory.isFactoryCreated(), "The mock KeyManagerFactoryFactoryBean should have been asked to create its factory");
    }

    // -------------------------------------------------------------------------
    @Test
    void setKeyManagerFactory_nullValue_clearsField() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        assertNotNull(factoryBean.getKeyManagerFactory(), "Pre‑condition: the field should be non‑null before assigning null");
        factoryBean.setKeyManagerFactory(null);
        assertNull(factoryBean.getKeyManagerFactory(), "After setting null, getKeyManagerFactory should return null");
    }

    // -------------------------------------------------------------------------
    @Test
    void setKeyManagerFactory_overwriteWithNewInstance() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory1);
        assertSame(mockKeyManagerFactory1, factoryBean.getKeyManagerFactory(), "First assignment should be stored");
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory2);
        assertSame(mockKeyManagerFactory2, factoryBean.getKeyManagerFactory(), "Second assignment should replace the first one");
    }

    // -------------------------------------------------------------------------
    @Test
    void setKeyManagerFactory_setSameInstanceAgain() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        assertSame(mockKeyManagerFactory, factoryBean.getKeyManagerFactory(), "Setting the same instance again must leave the stored reference unchanged");
    }

    // -------------------------------------------------------------------------
    @Test
    void setKeyManagerFactory_setAfterNull() {
        factoryBean.setKeyManagerFactory(null);
        assertNull(factoryBean.getKeyManagerFactory(), "Field should be null after first null assignment");
        factoryBean.setKeyManagerFactory(mockKeyManagerFactory);
        assertSame(mockKeyManagerFactory, factoryBean.getKeyManagerFactory(), "After setting a non‑null instance post‑null, getter must return that instance");
    }

    // -------------------------------------------------------------------------
    @Test
    void setKeyManagerFactory_multipleSequentialAssignments() {
        factoryBean.setKeyManagerFactory(mockKeyManagerFactoryA);
        assertSame(mockKeyManagerFactoryA, factoryBean.getKeyManagerFactory(), "After first assignment, getter should return mockKeyManagerFactoryA");
        factoryBean.setKeyManagerFactory(mockKeyManagerFactoryB);
        assertSame(mockKeyManagerFactoryB, factoryBean.getKeyManagerFactory(), "After second assignment, getter should return mockKeyManagerFactoryB");
        factoryBean.setKeyManagerFactory(null);
        assertNull(factoryBean.getKeyManagerFactory(), "After third assignment (null), getter should return null");
        factoryBean.setKeyManagerFactory(mockKeyManagerFactoryC);
        assertSame(mockKeyManagerFactoryC, factoryBean.getKeyManagerFactory(), "After final assignment, getter should return mockKeyManagerFactoryC");
    }
}