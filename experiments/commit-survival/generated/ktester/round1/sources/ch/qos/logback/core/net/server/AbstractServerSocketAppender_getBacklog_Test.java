package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import java.net.InetAddress;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.net.ServerSocket;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import javax.net.ServerSocketFactory;

class AbstractServerSocketAppender_getBacklog_Test {

    private TestableAppender appender;

    /**
     * Concrete implementation used only for testing the getter/setter logic.
     */
    private static class TestableAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for backlog tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for tests
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Not used in these tests
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            // Not used in these tests
            return null;
        }

        @Override
        protected InetAddress getInetAddress() {
            try {
                return InetAddress.getByName("localhost");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // In normal tests we use the real factory (port 0 → any free port)
            return ServerSocketFactory.getDefault();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No cleanup necessary – the appender does not hold external resources
        appender = null;
    }

    /**
     * Supplies backlog values together with a short description.
     */
    private static Stream<Arguments> backlogValuesProvider() {
        return Stream.of(Arguments.of(50, "Default value without calling setBacklog()"), Arguments.of(200, "Typical positive value"), Arguments.of(0, "Zero is accepted"), Arguments.of(-10, "Negative value is stored as‑is"), Arguments.of(Integer.MAX_VALUE, "Maximum int value"), Arguments.of(Integer.MIN_VALUE, "Minimum int value"), Arguments.of(2, "Successive calls – last value wins"));
    }

    @Test
    void defaultBacklogShouldBeDefinedConstant() {
        // The default backlog is defined as a public constant in the abstract class
        int expected = AbstractServerSocketAppender.DEFAULT_BACKLOG;
        assertEquals(expected, appender.getBacklog(), "Default backlog should match the constant value");
    }

    @Test
    void setBacklogShouldUpdateInternalState() {
        int newBacklog = 123;
        appender.setBacklog(newBacklog);
        assertEquals(newBacklog, appender.getBacklog(), "Backlog should reflect the value set via setBacklog()");
    }

    @Test
    void setBacklogWithNegativeValueShouldAcceptIt() {
        // The abstract class does not guard against negative values;
        // this test documents the current behaviour.
        int negativeBacklog = -10;
        appender.setBacklog(negativeBacklog);
        assertEquals(negativeBacklog, appender.getBacklog(), "Backlog should store the negative value as provided");
    }

    @ParameterizedTest(name = "[{index}] backlog = {0} – {1}")
    @MethodSource("backlogValuesProvider")
    void backlogSetterGetterWorks(int backlogToSet, String description) {
        // For the "successive calls" case we need a second set operation.
        if (backlogToSet == 2) {
            appender.setBacklog(1);
        }
        appender.setBacklog(backlogToSet);
        assertEquals(backlogToSet, appender.getBacklog(), "Backlog should be " + backlogToSet + " – " + description);
    }

    @Test
    void backlogRemainsAfterStartAndStop() {
        int expected = 100;
        appender.setBacklog(expected);
        // start() may try to bind a ServerSocket; we let it use a free port (0)
        // to avoid network conflicts.
        appender.start();
        appender.stop();
        assertEquals(expected, appender.getBacklog(), "Backlog must stay unchanged after start() and stop()");
    }

    @Test
    void backlogRemainsAfterOnlyStart() {
        int expected = 100;
        appender.setBacklog(expected);
        // no stop
        appender.start();
        assertEquals(expected, appender.getBacklog(), "Backlog must stay unchanged after start() without stop()");
    }

    @Test
    void largeBacklogValueIsStoredUnchanged() {
        int largeValue = 65535;
        appender.setBacklog(largeValue);
        assertEquals(largeValue, appender.getBacklog(), "Backlog should store large values even if they exceed typical OS limits");
    }
}