package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ServerSocketFactory;
import javax.net.ServerSocketFactory;

class AbstractServerSocketAppender_getServerSocketFactory_Test {

    private TestAppender appender;

    /**
     * Concrete subclass used only for testing the protected {@code getServerSocketFactory()}
     * method. All abstract members are stubbed with no‑op implementations.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ch.qos.logback.core.spi.PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for test purposes.
        }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        ServerSocketFactory callGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @Test
    void getServerSocketFactory_returnsDefaultFactory() throws Exception {
        // When
        ServerSocketFactory factory = appender.callGetServerSocketFactory();
        // Then
        assertNotNull(factory, "Factory should not be null");
        assertSame(ServerSocketFactory.getDefault(), factory, "Factory should be the default ServerSocketFactory");
    }

    @Test
    void subsequentCallsReturnSameInstance() throws Exception {
        // First call
        ServerSocketFactory first = appender.callGetServerSocketFactory();
        // Second call on the same instance
        ServerSocketFactory second = appender.callGetServerSocketFactory();
        assertSame(first, second, "Repeated calls on the same appender must return the identical ServerSocketFactory instance");
    }

    @Test
    void differentAppenderInstancesShareFactory() throws Exception {
        TestAppender anotherAppender = new TestAppender();
        ServerSocketFactory factory1 = appender.callGetServerSocketFactory();
        ServerSocketFactory factory2 = anotherAppender.callGetServerSocketFactory();
        assertSame(factory1, factory2, "Separate appender instances should obtain the same default ServerSocketFactory (singleton)");
    }

    @Test
    void concurrentAccessReturnsSameFactoryWithoutException() throws Exception {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<ServerSocketFactory> results = Collections.synchronizedList(new ArrayList<>());
        AtomicReference<Exception> caught = new AtomicReference<>(null);
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // synchronize start
                    startLatch.await();
                    ServerSocketFactory f = appender.callGetServerSocketFactory();
                    results.add(f);
                } catch (Exception e) {
                    caught.set(e);
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all to finish
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        assertNull(caught.get(), "No thread should have thrown an exception");
        assertEquals(threadCount, results.size(), "All threads should have recorded a result");
        ServerSocketFactory expected = ServerSocketFactory.getDefault();
        for (ServerSocketFactory f : results) {
            assertSame(expected, f, "Each thread must receive the default ServerSocketFactory instance");
        }
    }

    @Test
    void factoryCanCreateBindableServerSocket() throws Exception {
        ServerSocketFactory factory = appender.callGetServerSocketFactory();
        // Use loopback address and an automatically assigned port (0)
        try (ServerSocket socket = factory.createServerSocket(// port 0 => any free port
        0, AbstractServerSocketAppender.DEFAULT_BACKLOG, InetAddress.getLoopbackAddress())) {
            assertTrue(socket.isBound(), "ServerSocket created by the factory must be bound");
            // Additional sanity check: the socket should be bound to the loopback address
            assertEquals(InetAddress.getLoopbackAddress(), socket.getInetAddress(), "ServerSocket should be bound to the loopback address");
        }
    }

    @Test
    void factoryIsUnaffectedByAppenderAddressAndPortConfiguration() throws Exception {
        // Configure the appender with arbitrary values
        appender.setAddress("127.0.0.1");
        appender.setPort(6000);
        ServerSocketFactory factory = appender.callGetServerSocketFactory();
        assertSame(ServerSocketFactory.getDefault(), factory, "Even after setting address/port, the method must still return the default factory");
    }

    @Test
    void methodDoesNotThrowDespiteDeclaredException() {
        try {
            ServerSocketFactory factory = appender.callGetServerSocketFactory();
            assertNotNull(factory, "Factory should be non‑null even though the method declares throws Exception");
        } catch (Exception e) {
            fail("Method declared to throw Exception but no exception should be raised", e);
        }
    }
}