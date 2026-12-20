package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_getPort_Test {

    private TestServerSocketAppender appender;

    /**
     * Simple concrete implementation used only for exercising the
     *  {@code getPort}/{@code setPort} methods.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Abstract methods – minimal stub implementations are sufficient
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for the getPort tests
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Return a dummy factory that will never be used in these tests
            return new ServerSocketFactory() {

                @Override
                public ServerSocket createServerSocket() {
                    throw new UnsupportedOperationException();
                }

                @Override
                public ServerSocket createServerSocket(int port) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public ServerSocket createServerSocket(int port, int backlog, java.net.InetAddress ifAddress) {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test
        appender = new TestServerSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> typicalPortProvider() {
        return Stream.of(Arguments.of(8080, 8080), Arguments.of(1, 1), Arguments.of(0, 0));
    }

    private static Stream<Arguments> edgeCasePortProvider() {
        return Stream.of(Arguments.of(-1, -1), Arguments.of(65535, 65535), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> multipleSetCallsProvider() {
        return Stream.of(Arguments.of(5000, 6000, 6000));
    }

    @Test
    @DisplayName("Default port is AbstractSocketAppender.DEFAULT_PORT")
    void defaultPortIsCorrect() {
        // When the appender is freshly created, the port should be the default
        int expected = AbstractSocketAppender.DEFAULT_PORT;
        assertEquals(expected, appender.getPort(), "The default port should match AbstractSocketAppender.DEFAULT_PORT");
    }

    @Test
    @DisplayName("Port can be changed via setPort")
    void setPortChangesValue() {
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort(), "After calling setPort, getPort should return the newly set value");
    }

    @Test
    @DisplayName("Setting a negative port is allowed (no validation in base class)")
    void setNegativePort() {
        int negativePort = -1;
        appender.setPort(negativePort);
        assertEquals(negativePort, appender.getPort(), "The base class does not validate the port value, so a negative value should be returned as‑is");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {1}")
    @MethodSource("typicalPortProvider")
    @DisplayName("Typical values set via setPort are returned by getPort")
    void typicalValues(int portToSet, int expected) {
        appender.setPort(portToSet);
        assertEquals(expected, appender.getPort(), () -> "After setPort(" + portToSet + "), getPort() should return " + expected);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {1}")
    @MethodSource("edgeCasePortProvider")
    @DisplayName("Edge‑case values set via setPort are returned by getPort")
    void edgeCaseValues(int portToSet, int expected) {
        appender.setPort(portToSet);
        assertEquals(expected, appender.getPort(), () -> "After setPort(" + portToSet + "), getPort() should return " + expected);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setPort({0}) then setPort({1}) → getPort() = {2}")
    @MethodSource("multipleSetCallsProvider")
    @DisplayName("The last setPort call wins")
    void multipleSetCalls(int firstPort, int secondPort, int expected) {
        appender.setPort(firstPort);
        appender.setPort(secondPort);
        assertEquals(expected, appender.getPort(), () -> "After setPort(" + firstPort + ") and setPort(" + secondPort + "), getPort() should return " + expected);
    }
}
