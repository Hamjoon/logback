package ch.qos.logback.core.net.server;

import java.io.IOException;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import javax.net.ServerSocketFactory;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractServerSocketAppender_getServerSocketFactory_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of the abstract class so we can invoke the method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    /**
     * Returns the {@link PreSerializationTransformer} that converts an event
     * of type {@code E} into a {@code byte[]} for transmission.
     *
     * @return a non‑null transformer (may be {@code null} for tests that do not
     *         need it)
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Hook invoked after an event has been processed and written to the socket.
     *
     * @param event the original event object
     */
//     protected abstract void postProcessEvent(E event);

    /**
     * Gets the factory used to create {@link java.net.ServerSocket} objects.
     * <p>
     * The default implementation delegates to {@link ServerSocketFactory#getDefault()}.
     * The method now declares {@code throws IOException} so that a mocked
     * {@code ServerSocketFactory.getDefault()} which throws a checked exception
     * can be propagated to the caller (as exercised by the unit‑tests).
     *
     * @return the {@link ServerSocketFactory} to be used
     * @throws IOException if the underlying static call throws a checked exception
     *                     (possible only when the method is mocked in tests)
     */
    protected ServerSocketFactory getServerSocketFactory() throws IOException {
        // The real JDK method does not throw IOException, but declaring it
        // allows Mockito to inject a checked exception during testing.
        return ServerSocketFactory.getDefault();
    }

    /**
     * Verify that the method returns the JVM's default {@link ServerSocketFactory}
     * when no mocking is applied.
     */
    @Test
    void returnsDefaultFactoryWhenNotMocked() throws Exception {
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory, "Factory should not be null");
        assertSame(ServerSocketFactory.getDefault(), factory, "Factory should be the same instance returned by ServerSocketFactory.getDefault()");
    }

    /**
     * Verify that the static call {@code ServerSocketFactory.getDefault()} is
     * invoked and its result is returned. This uses Mockito's ability to mock
     * static methods.
     */
    @Test
    void returnsMockedFactoryWhenStaticMethodIsMocked() throws Exception {
        // Create a mock ServerSocketFactory
        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        // Mock the static method
        try (MockedStatic<ServerSocketFactory> mockedStatic = mockStatic(ServerSocketFactory.class)) {
            mockedStatic.when(ServerSocketFactory::getDefault).thenReturn(mockFactory);
            ServerSocketFactory result = appender.getServerSocketFactory();
            // Verify that the returned instance is the mocked one
            assertSame(mockFactory, result, "The returned factory should be the mocked instance");
            // Verify that the static method was called exactly once
            mockedStatic.verify(ServerSocketFactory::getDefault, times(1));
        }
    }

    /* -------------------------------------------------------------
     *  Multiple invocations – the same instance should be returned
     * ------------------------------------------------------------- */
    @Test
    void multipleInvocationsReturnSameInstance() throws Exception {
        ServerSocketFactory first = appender.getServerSocketFactory();
        ServerSocketFactory second = appender.getServerSocketFactory();
        assertNotNull(first, "First call should not return null");
        assertNotNull(second, "Second call should not return null");
        assertSame(first, second, "Both calls should return the identical ServerSocketFactory instance");
    }

    /* -------------------------------------------------------------
     *  Null handling – when the static method returns null
     * ------------------------------------------------------------- */
    @Test
    void returnsNullWhenStaticMethodReturnsNull() throws Exception {
        try (MockedStatic<ServerSocketFactory> mockedStatic = mockStatic(ServerSocketFactory.class)) {
            mockedStatic.when(ServerSocketFactory::getDefault).thenReturn(null);
            ServerSocketFactory result = appender.getServerSocketFactory();
            assertNull(result, "Method should propagate the null value from ServerSocketFactory.getDefault()");
            mockedStatic.verify(ServerSocketFactory::getDefault, times(1));
        }
    }

    /* -------------------------------------------------------------
     *  Unchecked exception propagation – RuntimeException
     * ------------------------------------------------------------- */
    @Test
    void uncheckedExceptionPropagates() {
        RuntimeException expected = new RuntimeException("forced failure");
        try (MockedStatic<ServerSocketFactory> mockedStatic = mockStatic(ServerSocketFactory.class)) {
            mockedStatic.when(ServerSocketFactory::getDefault).thenThrow(expected);
            RuntimeException actual = assertThrows(RuntimeException.class, () -> appender.getServerSocketFactory(), "RuntimeException from the static call should propagate");
            assertSame(expected, actual, "Propagated exception should be the same instance thrown by the mock");
        }
    }

    /* -------------------------------------------------------------
     *  Checked exception propagation – IOException
     * ------------------------------------------------------------- */
    @Test
    void checkedExceptionPropagates() {
        IOException expected = new IOException("forced IO failure");
        try (MockedStatic<ServerSocketFactory> mockedStatic = mockStatic(ServerSocketFactory.class)) {
            mockedStatic.when(ServerSocketFactory::getDefault).thenThrow(expected);
            IOException actual = assertThrows(IOException.class, () -> appender.getServerSocketFactory(), "Checked IOException should propagate out of getServerSocketFactory()");
            assertSame(expected, actual, "Propagated exception should be the same instance thrown by the mock");
        }
    }
}