package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpPort_Test {

    private TestSMTPAppender appender;

    /**
     * Simple concrete implementation used only for testing the setter/getter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase).
        if (appender != null) {
            appender.stop();
        }
    }

    // ---------- ValidPortValues ----------
    private static Stream<Arguments> validPortValuesProvider() {
        return Stream.of(Arguments.of(25), Arguments.of(587), Arguments.of(2525));
    }

    // ---------- BoundaryPortValues ----------
    private static Stream<Arguments> boundaryPortValuesProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(65535), Arguments.of(-1), Arguments.of(Integer.MAX_VALUE));
    }

    // ---------- RepeatedAssignments ----------
    private static Stream<Arguments> repeatedAssignmentsProvider() {
        return Stream.of(Arguments.of(25), Arguments.of(587), // same as previous to test idempotence
        Arguments.of(587));
    }

    // ---------- GetterConsistency ----------
    private static Stream<Arguments> getterConsistencyProvider() {
        return Stream.of(Arguments.of(1), Arguments.of(65534));
    }

    @Test
    void setSmtpPort_assignsPortCorrectly() {
        // given
        int expectedPort = 2525;
        // when
        appender.setSmtpPort(expectedPort);
        // then
        assertEquals(expectedPort, appender.getSMTPPort(), "SMTP port set via setSmtpPort should be returned by getSMTPPort");
    }

    @Test
    void setSmtpPort_allowsZeroAndNegativeValues() {
        // given
        int[] testPorts = { 0, -1, -25 };
        for (int port : testPorts) {
            // when
            appender.setSmtpPort(port);
            // then
            assertEquals(port, appender.getSMTPPort(), "SMTP port should be stored exactly as supplied, even if zero or negative");
        }
    }

    @ParameterizedTest(name = "ValidPortValues: set port {0}")
    @MethodSource("validPortValuesProvider")
    void validPortValues(int port) {
        appender.setSmtpPort(port);
        assertEquals(port, appender.getSMTPPort(), "Getter should return the same value that was set");
    }

    @ParameterizedTest(name = "BoundaryPortValues: set port {0}")
    @MethodSource("boundaryPortValuesProvider")
    void boundaryPortValues(int port) {
        appender.setSmtpPort(port);
        assertEquals(port, appender.getSMTPPort(), "Boundary values must be stored unchanged");
    }

    @ParameterizedTest(name = "RepeatedAssignments: set port {0}")
    @MethodSource("repeatedAssignmentsProvider")
    void repeatedAssignments(int port) {
        appender.setSmtpPort(port);
        assertEquals(port, appender.getSMTPPort(), "Each assignment should overwrite the previous value");
    }

    @ParameterizedTest(name = "GetterConsistency: set port {0}")
    @MethodSource("getterConsistencyProvider")
    void getterConsistency(int port) {
        appender.setSmtpPort(port);
        // Both getters should return the same integer value
        assertAll(() -> assertEquals(port, appender.getSMTPPort(), "getSMTPPort() should reflect the set value"), () -> assertEquals(port, appender.getSmtpPort(), "getSmtpPort() should reflect the set value"));
    }

    // ---------- ExtremeNegativeValues ----------
    @Test
    void extremeNegativeValue() {
        // -2147483648
        int port = Integer.MIN_VALUE;
        appender.setSmtpPort(port);
        assertEquals(port, appender.getSMTPPort(), "Extreme negative values must be stored without alteration");
    }

    // ---------- SequentialMixedSetters ----------
    @Test
    void sequentialMixedSetters() {
        // unrelated properties
        String username = "user";
        String smtpHost = "smtp.example.com";
        appender.setUsername(username);
        appender.setSMTPHost(smtpHost);
        // port assignment
        int port = 12345;
        appender.setSmtpPort(port);
        // verify port
        assertEquals(port, appender.getSMTPPort(), "Port should be stored correctly after other setters");
        // verify that unrelated fields remain unchanged
        assertEquals(username, appender.getUsername(), "Username should remain unchanged");
        assertEquals(smtpHost, appender.getSMTPHost(), "SMTP host should remain unchanged");
    }

    // ---------- ConcurrentAssignments ----------
    @Test
    void concurrentAssignments() throws InterruptedException, ExecutionException {
        final int firstPort = 12345;
        final int secondPort = 54321;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Void> task1 = () -> {
            appender.setSmtpPort(firstPort);
            return null;
        };
        Callable<Void> task2 = () -> {
            appender.setSmtpPort(secondPort);
            return null;
        };
        // launch both tasks concurrently
        Future<Void> f1 = executor.submit(task1);
        Future<Void> f2 = executor.submit(task2);
        // wait for completion
        f1.get();
        f2.get();
        executor.shutdownNow();
        int stored = appender.getSMTPPort();
        boolean ok = (stored == firstPort) || (stored == secondPort);
        assertTrue(ok, "After concurrent writes, the stored port should be one of the two values");
    }

    // ---------- PortAfterStartStop ----------
    @Test
    void portAfterStartStop() {
        // Minimal configuration required for start() to succeed
        appender.setSMTPHost("localhost");
        // may internally build a Session; host is sufficient for our test
        appender.start();
        int newPort = 65534;
        appender.setSmtpPort(newPort);
        appender.stop();
        assertEquals(newPort, appender.getSMTPPort(), "Port value must survive start() and stop() lifecycle calls");
    }
}