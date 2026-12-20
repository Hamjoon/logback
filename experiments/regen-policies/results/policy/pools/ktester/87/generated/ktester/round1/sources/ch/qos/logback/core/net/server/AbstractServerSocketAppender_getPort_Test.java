package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import javax.net.ServerSocketFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_getPort_Test {

    private TestAppender appender;

    /**
     * Concrete implementation used only for testing {@code getPort}/{@code setPort}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        // No‑arg constructor – the superclass does not require any arguments.
        TestAppender() {
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the current tests – return null.
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for the current tests – return null.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op – not relevant for the current tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice,
        // even though the current tests never start it).
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> validPortProvider() {
        return Stream.of(Arguments.of(8080), Arguments.of(12345));
    }

    private static Stream<Arguments> boundaryPortProvider() {
        return Stream.of(// OS‑assigned ephemeral port
        Arguments.of(0), // highest valid TCP/UDP port
        Arguments.of(65535), // int upper bound
        Arguments.of(Integer.MAX_VALUE), // negative, technically invalid
        Arguments.of(-1));
    }

    @Test
    void defaultPortShouldBeAbstractSocketAppenderDefaultPort() {
        // The default value is defined in AbstractSocketAppender.DEFAULT_PORT.
        int expected = AbstractSocketAppender.DEFAULT_PORT;
        assertEquals(expected, appender.getPort(), "The default port should be AbstractSocketAppender.DEFAULT_PORT");
    }

    @Test
    void setPortShouldUpdateReturnedPort() {
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals(newPort, appender.getPort(), "After calling setPort, getPort should return the value that was set");
    }

    /**
     * Test edge‑case values, including the special value {@code 0},
     * the maximum TCP/UDP port, {@code Integer.MAX_VALUE} and a
     * negative value.  The setter does not perform validation, therefore
     * {@code getPort} must simply return whatever was supplied.
     */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() = {0}")
    @MethodSource("boundaryPortProvider")
    void setPortBoundaryValuesAreReturnedUnchanged(int portToSet) {
        appender.setPort(portToSet);
        assertEquals(portToSet, appender.getPort(), "Port should be stored verbatim, even for boundary/invalid values");
    }

    @Test
    void getPortRemainsUnchangedAfterStartAndStop() {
        int expectedPort = 9090;
        appender.setPort(expectedPort);
        // Some implementations of start() may try to bind a socket.
        // We protect the test from unexpected runtime exceptions by
        // catching any throwable – the contract we verify is that the
        // port value itself is not altered by the life‑cycle calls.
        try {
            appender.start();
        } catch (Throwable t) {
            // Ignored: the purpose of this test is not to validate start()
            // behaviour, only that it does not mutate the port field.
        }
        // Stop the appender – again, ignore possible side‑effects.
        try {
            appender.stop();
        } catch (Throwable t) {
            // Ignored for the same reason as above.
        }
        assertEquals(expectedPort, appender.getPort(), "Port value must stay the same after start() and stop() calls");
    }
}