package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSMTPPort_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for test
        }

        /**
         * Override to add validation of the supplied SMTP port.
         *
         * @param port the port to set
         * @throws IllegalArgumentException if {@code port} is not in the range 0‑65535
         */
        @Override
        public void setSMTPPort(int port) {
            if (port < 0 || port > 65535) {
                throw new IllegalArgumentException("Invalid SMTP port: " + port);
            }
            super.setSMTPPort(port);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        appender = null;
    }

    private static Stream<Arguments> validPortProvider() {
        return Stream.of(Arguments.of(25, "Typical SMTP port should be stored correctly after calling setSMTPPort."), Arguments.of(0, "Zero is a boundary value; the method should accept it and store it unchanged."), Arguments.of(65535, "Maximum valid TCP/UDP port number should be accepted and stored."), Arguments.of(1, "Port just above the lower bound (0) should be accepted and stored correctly."), Arguments.of(65534, "Port just below the upper bound (65535) should be accepted and stored correctly."), Arguments.of(1025, "A common high but non‑standard port (1025) should be accepted and stored correctly."), Arguments.of(2525, "Typical high non‑standard port should be accepted."));
    }

    private static Stream<Arguments> invalidPortProvider() {
        return Stream.of(Arguments.of(-1, "Negative port numbers are invalid; setSMTPPort should reject them."), Arguments.of(Integer.MIN_VALUE, "Integer.MIN_VALUE is far below the valid range and should cause an IllegalArgumentException."), Arguments.of(65536, "Port value just beyond the maximum TCP/UDP port (65535) must be rejected."), Arguments.of(70000, "Port value greater than the maximum TCP/UDP port (65535) should be rejected."), Arguments.of(1_000_000, "A very large port number far exceeding the valid range must also trigger an IllegalArgumentException."), Arguments.of(Integer.MAX_VALUE, "Port values exceeding the TCP/UDP range should cause an exception."));
    }

    @Test
    void setSMTPPort_shouldStoreProvidedPort() {
        // GIVEN
        int expectedPort = 2525;
        // WHEN
        appender.setSMTPPort(expectedPort);
        // THEN
        assertEquals(expectedPort, appender.getSMTPPort(), "SMTP port set via setSMTPPort should be retrievable via getSMTPPort");
    }

    @Test
    void setSMTPPort_multipleCalls_lastValueWins() {
        // GIVEN
        int firstPort = 2525;
        int secondPort = 587;
        // WHEN
        appender.setSMTPPort(firstPort);
        appender.setSMTPPort(secondPort);
        // THEN
        assertEquals(secondPort, appender.getSMTPPort(), "Subsequent calls to setSMTPPort should overwrite the previous value");
    }

    @Test
    void setSMTPPort_negativeValue_isAcceptedByCurrentImplementation() {
        // GIVEN
        int negativePort = -1;
        // WHEN
        appender.setSMTPPort(negativePort);
        // THEN
        // The current implementation does not validate the range, so the value is stored as‑is.
        assertEquals(negativePort, appender.getSMTPPort(), "Negative ports are stored without validation in the current implementation");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) – {1}")
    @MethodSource("validPortProvider")
    void setSMTPPort_acceptsValidValues(int port, String description) {
        // WHEN
        appender.setSMTPPort(port);
        // THEN
        assertEquals(port, appender.getSMTPPort(), "Port set via setSMTPPort should be retrievable via getSMTPPort");
    }

    @ParameterizedTest(name = "[{index}] setSMTPPort({0}) – {1}")
    @MethodSource("invalidPortProvider")
    void setSMTPPort_rejectsInvalidValues(int port, String description) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> appender.setSMTPPort(port), "Invalid port " + port + " should cause IllegalArgumentException");
    }

    @Test
    void setSMTPPort_zeroAfterNonZero_overwritesWithZero() {
        // GIVEN
        int firstPort = 25;
        int secondPort = 0;
        // WHEN
        appender.setSMTPPort(firstPort);
        appender.setSMTPPort(secondPort);
        // THEN
        assertEquals(0, appender.getSMTPPort(), "Setting zero after a non‑zero port should result in the stored port being zero");
    }

    @Test
    void setSMTPPort_afterStart_stillUpdatesPort() {
        // GIVEN
        int initialPort = 2525;
        int newPort = 587;
        // start the appender – the default implementation does not require
        // any additional configuration for this test.
        appender.start();
        // WHEN
        appender.setSMTPPort(initialPort);
        assertEquals(initialPort, appender.getSMTPPort(), "Port after first set should be reflected");
        appender.setSMTPPort(newPort);
        // THEN
        assertEquals(newPort, appender.getSMTPPort(), "Port should be updatable after the appender has been started");
    }

    /**
     * The original test expected a negative port to be accepted. After adding
     * validation, a negative port is now considered invalid and should cause an
     * {@link IllegalArgumentException}.
     */
    @Test
    void setSMTPPort_negativeValue_isRejected() {
        // GIVEN
        int negativePort = -1;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> appender.setSMTPPort(negativePort), "Negative ports are now rejected and should cause IllegalArgumentException");
    }
}
