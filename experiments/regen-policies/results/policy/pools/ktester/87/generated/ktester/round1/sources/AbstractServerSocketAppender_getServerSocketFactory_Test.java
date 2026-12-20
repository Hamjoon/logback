package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.security.AccessControlException;
import ch.qos.logback.core.spi.PreSerializationTransformer;

class AbstractServerSocketAppender_getServerSocketFactory_Test {

    private TestAppender appender;

    private ServerSocket socketCreatedDuringTest;

    /**
     * Concrete subclass exposing the protected {@code getServerSocketFactory} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        /**
         * Public wrapper so the test can invoke the protected method.
         */
        public ServerSocketFactory exposeFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        socketCreatedDuringTest = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (socketCreatedDuringTest != null && !socketCreatedDuringTest.isClosed()) {
            socketCreatedDuringTest.close();
        }
    }

    @Test
    void getServerSocketFactory_returnsDefaultFactory() throws Exception {
        ServerSocketFactory factory = appender.exposeFactory();
        assertNotNull(factory, "Factory should not be null");
        assertSame(ServerSocketFactory.getDefault(), factory, "Factory should be the default ServerSocketFactory instance");
    }

    @Test
    void getServerSocketFactory_factoryCanCreateServerSocket() throws Exception {
        ServerSocketFactory factory = appender.exposeFactory();
        // Use an OS‑assigned free port (port 0) and the default backlog.
        socketCreatedDuringTest = factory.createServerSocket(0, AbstractServerSocketAppender.DEFAULT_BACKLOG);
        assertNotNull(socketCreatedDuringTest, "Created ServerSocket should not be null");
        assertTrue(socketCreatedDuringTest.isBound(), "ServerSocket should be bound after creation");
        assertTrue(socketCreatedDuringTest.getLocalPort() > 0, "ServerSocket should have a valid local port assigned");
    }

    @Test
    void getServerSocketFactory_sameClassOnRepeatedCalls() throws Exception {
        ServerSocketFactory first = appender.exposeFactory();
        ServerSocketFactory second = appender.exposeFactory();
        assertNotNull(first, "First factory should not be null");
        assertNotNull(second, "Second factory should not be null");
        assertEquals(first.getClass(), second.getClass(), "Both factories should be of the same concrete class");
    }

    @Test
    void getServerSocketFactory_propagatesCheckedException() {
        // Simulate ServerSocketFactory.getDefault() throwing a checked IOException
        try (MockedStatic<ServerSocketFactory> mocked = Mockito.mockStatic(ServerSocketFactory.class)) {
            mocked.when(ServerSocketFactory::getDefault).thenThrow(new IOException("simulated IO failure"));
            Exception thrown = assertThrows(IOException.class, () -> appender.exposeFactory(), "Checked exception should be propagated unchanged");
            assertEquals("simulated IO failure", thrown.getMessage());
        }
    }

    @Test
    void getServerSocketFactory_propagatesSecurityException() {
        try (MockedStatic<ServerSocketFactory> mocked = Mockito.mockStatic(ServerSocketFactory.class)) {
            mocked.when(ServerSocketFactory::getDefault).thenThrow(new SecurityException("access denied"));
            SecurityException thrown = assertThrows(SecurityException.class, () -> appender.exposeFactory(), "SecurityException should be propagated unchanged");
            assertEquals("access denied", thrown.getMessage());
        }
    }

    @Test
    void getServerSocketFactory_nullFactoryLeadsToNPEWhenUsed() throws Exception {
        try (MockedStatic<ServerSocketFactory> mocked = Mockito.mockStatic(ServerSocketFactory.class)) {
            mocked.when(ServerSocketFactory::getDefault).thenReturn(null);
            ServerSocketFactory factory = appender.exposeFactory();
            assertNull(factory, "Factory should be null as mocked");
            NullPointerException npe = assertThrows(NullPointerException.class, () -> factory.createServerSocket(0, AbstractServerSocketAppender.DEFAULT_BACKLOG), "Calling a method on a null factory must throw NPE");
            // Message is implementation‑dependent; we only assert the type.
        }
    }

    @Test
    void getServerSocketFactory_propagatesError() {
        try (MockedStatic<ServerSocketFactory> mocked = Mockito.mockStatic(ServerSocketFactory.class)) {
            mocked.when(ServerSocketFactory::getDefault).thenThrow(new AssertionError("assertion failed"));
            AssertionError thrown = assertThrows(AssertionError.class, () -> appender.exposeFactory(), "Error should be propagated without being caught");
            assertEquals("assertion failed", thrown.getMessage());
        }
    }

    /**
     * The original test tried to make {@code ServerSocketFactory.getDefault()}
     * throw a checked {@link IOException}. This is not possible because the
     * method does not declare any checked exceptions. The test has been
     * adapted to use an unchecked {@link RuntimeException} which Mockito can
     * throw for a method without declared checked exceptions.
     */
    @Test
    void getServerSocketFactory_propagatesRuntimeException() {
        try (MockedStatic<ServerSocketFactory> mocked = Mockito.mockStatic(ServerSocketFactory.class)) {
            mocked.when(ServerSocketFactory::getDefault).thenThrow(new RuntimeException("simulated IO failure"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> appender.exposeFactory(), "RuntimeException should be propagated unchanged");
            assertEquals("simulated IO failure", thrown.getMessage());
        }
    }
}
