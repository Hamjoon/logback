import java.net.InetAddress;
import java.net.Socket;
import java.security.Permission;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.net.AbstractSocketAppender;
import javax.net.SocketFactory;

class AbstractSocketAppender_getSocketFactory_Test {

    private TestAppender appender;

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} that simply
     * exposes the protected {@code getSocketFactory()} method.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        TestAppender() {
            super();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required.
        }

        /**
         * Public wrapper that forwards to the protected method under test.
         */
        SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    /**
     * Helper class used to simulate a broken {@link SocketFactory} provider.
     *
     * <p>The static initializer deliberately throws a {@link RuntimeException},
     * which causes {@link SocketFactory#getDefault()} to fail with an
     * {@link ExceptionInInitializerError} when this class is used as the
     * provider via the {@code socketFactory.provider} system property.</p>
     */
    public static class FailingSocketFactoryProvider extends SocketFactory {

        static {
            // Throw only when the provider property is set; this condition is
            // not a compile‑time constant, so the compiler accepts it.
            if (System.getProperty("socketFactory.provider") != null) {
                throw new RuntimeException("Intentional failure in static initializer");
            }
        }

        @Override
        public Socket createSocket(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(InetAddress host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Minimal concrete subclass used in a few tests.
     */
    class MinimalAppender extends AbstractSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op
        }

        SocketFactory expose() {
            return super.getSocketFactory();
        }
    }

    // No‑op
    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getSocketFactory_returnsDefaultSocketFactory() {
        SocketFactory socketFactory = appender.exposeGetSocketFactory();
        assertSame(SocketFactory.getDefault(), socketFactory, "AbstractSocketAppender#getSocketFactory() should return the default SocketFactory");
    }

    @Test
    void getSocketFactory_returnsNonNullInstance() {
        SocketFactory factory = appender.exposeGetSocketFactory();
        assertNotNull(factory, "SocketFactory should never be null");
    }

    @Test
    void getSocketFactory_returnsDefaultInstance() {
        SocketFactory factory = appender.exposeGetSocketFactory();
        assertSame(SocketFactory.getDefault(), factory, "AbstractSocketAppender#getSocketFactory() must return the platform default SocketFactory");
    }

    @Test
    void getSocketFactory_returnsSameInstanceOnRepeatedCalls() {
        SocketFactory first = appender.exposeGetSocketFactory();
        SocketFactory second = appender.exposeGetSocketFactory();
        assertSame(first, second, "Multiple invocations should return the identical SocketFactory instance (==)");
    }

    @Test
    void getSocketFactory_equalsDefaultFactory() {
        SocketFactory factory = appender.exposeGetSocketFactory();
        assertEquals(SocketFactory.getDefault(), factory, "Returned SocketFactory should be equal to SocketFactory.getDefault() (equals)");
    }

    @Test
    void getSocketFactory_concurrentAccessReturnsIdenticalInstance() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Future<SocketFactory>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> appender.exposeGetSocketFactory()));
        }
        SocketFactory first = futures.get(0).get();
        for (Future<SocketFactory> f : futures) {
            SocketFactory sf = f.get();
            assertSame(first, sf, "All threads must receive the same SocketFactory instance");
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate cleanly");
    }

    @Test
    void getSocketFactory_afterStartAndStop_isUnchanged() {
        appender.start();
        SocketFactory beforeStop = appender.exposeGetSocketFactory();
        appender.stop();
        SocketFactory afterStop = appender.exposeGetSocketFactory();
        assertNotNull(afterStop, "SocketFactory must remain non‑null after stop()");
        assertSame(beforeStop, afterStop, "SocketFactory instance must be identical before and after stop()");
    }

    @Test
    void getSocketFactory_withoutStart_returnsDefaultFactory() {
        SocketFactory factory = appender.exposeGetSocketFactory();
        assertNotNull(factory, "SocketFactory should be non‑null even if appender is not started");
        assertSame(SocketFactory.getDefault(), factory, "Factory must be the default instance irrespective of lifecycle state");
    }

    @Test
    void subclass_withoutOverride_returnsDefaultFactory() {
        SocketFactory factory = appender.exposeGetSocketFactory();
        assertSame(SocketFactory.getDefault(), factory, "Inherited implementation should return the default SocketFactory");
    }

    @Test
    void subclass_withOtherAbstractMethodsImplemented_returnsDefaultFactory() {
        MinimalAppender minimal = new MinimalAppender();
        SocketFactory factory = minimal.expose();
        assertNotNull(factory, "Factory must not be null");
        assertSame(SocketFactory.getDefault(), factory, "Even with other abstract methods overridden, the default factory should be returned");
    }

    @Test
    void getSocketFactory_securityManagerDeniesAccess_throwsSecurityException() {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                throw new SecurityException("Permission denied by test SecurityManager");
            }
        });
        try {
            assertThrows(SecurityException.class, () -> appender.exposeGetSocketFactory(), "Expected SecurityException when SecurityManager denies access to SocketFactory.getDefault()");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void getSocketFactory_providerInitializationFails_propagatesError() {
        String originalProvider = System.getProperty("socketFactory.provider");
        String failingProviderClass = AbstractSocketAppender_getSocketFactory_Test.FailingSocketFactoryProvider.class.getName();
        System.setProperty("socketFactory.provider", failingProviderClass);
        TestAppender failingAppender = new TestAppender();
        try {
            assertThrows(ExceptionInInitializerError.class, () -> failingAppender.exposeGetSocketFactory(), "Provider with failing static initializer should cause ExceptionInInitializerError");
        } finally {
            if (originalProvider != null) {
                System.setProperty("socketFactory.provider", originalProvider);
            } else {
                System.clearProperty("socketFactory.provider");
            }
        }
    }
}
