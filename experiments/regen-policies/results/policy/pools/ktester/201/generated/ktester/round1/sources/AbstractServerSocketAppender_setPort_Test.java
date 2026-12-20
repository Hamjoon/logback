package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import java.net.ServerSocket;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setPort_Test {

    private TestableServerSocketAppender appender;

    /**
     * Concrete subclass used only for testing the {@code setPort} method.
     */
    private static class TestableServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // No‑arg constructor – the superclass does not require any parameters.
        TestableServerSocketAppender() {
            // Nothing to initialise for the purpose of this test.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for the setPort test.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No processing required for this test.
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Not used in the setPort test.
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, java.util.concurrent.Executor executor) {
            // Not used in the setPort test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestableServerSocketAppender();
    }

    /**
     * Supplies all single‑value test cases extracted from the provided JSON.
     */
    private static Stream<Arguments> singlePortProvider() {
        return Stream.of(// group: setPort functionality
        // typical valid port
        Arguments.of(8080, 8080), // edge case zero
        Arguments.of(0, 0), // negative value
        Arguments.of(-1, -1), // max TCP/UDP port
        Arguments.of(65535, 65535), // extreme positive
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // extreme negative
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), // group: setPort beyond typical TCP range
        // just above max TCP port
        Arguments.of(65536, 65536), // negative beyond typical range
        Arguments.of(-65536, -65536), // group: setPort near‑int‑boundary values
        // 2147483646
        Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE - 1), // -2147483647
        Arguments.of(Integer.MIN_VALUE + 1, Integer.MIN_VALUE + 1));
    }

    /**
     * Supplies the repeated‑assignment test cases from the JSON.
     */
    private static Stream<Arguments> repeatedPortProvider() {
        return Stream.of(// first case: different values, later overwrites earlier
        Arguments.of(new int[] { 1234, 5678 }, 5678), // second case: same value twice, idempotent behaviour
        Arguments.of(new int[] { 8080, 8080 }, 8080));
    }

    @Test
    void setPortShouldUpdatePortField() {
        // given
        int expectedPort = 12345;
        // when
        appender.setPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "The port set via setPort(int) should be returned by getPort()");
    }

    @Test
    void setPortCanBeCalledMultipleTimes() {
        // given
        int firstPort = 8000;
        int secondPort = 9000;
        // when
        appender.setPort(firstPort);
        appender.setPort(secondPort);
        // then
        assertEquals(secondPort, appender.getPort(), "Subsequent calls to setPort(int) should overwrite the previous value");
    }

    /**
     * Verifies that a single call to {@code setPort(int)} stores the supplied value
     * and that {@code getPort()} returns exactly the same integer, regardless of
     * whether the value is typical, edge‑case, or out‑of‑range.
     */
    @ParameterizedTest(name = "[{index}] setPort({0}) → getPort() == {1}")
    @MethodSource("singlePortProvider")
    void setPortSingleValue_ShouldBeReturnedByGetPort(int inputPort, int expectedPort) {
        // when
        appender.setPort(inputPort);
        // then
        assertEquals(expectedPort, appender.getPort(), "The port set via setPort(int) should be returned unchanged by getPort()");
    }

    /**
     * Checks that multiple invocations of {@code setPort(int)} overwrite the previous
     * value, leaving only the last supplied integer as the effective state.
     */
    @ParameterizedTest(name = "[{index}] setPort sequence {0} → final getPort() == {1}")
    @MethodSource("repeatedPortProvider")
    void setPortMultipleCalls_ShouldKeepLastValue(int[] portsSequence, int expectedFinalPort) {
        // when – invoke setPort for each element in the sequence
        for (int p : portsSequence) {
            appender.setPort(p);
        }
        // then – only the last value should be visible via getPort()
        assertEquals(expectedFinalPort, appender.getPort(), "After multiple setPort calls, getPort() must return the last supplied value");
    }
}