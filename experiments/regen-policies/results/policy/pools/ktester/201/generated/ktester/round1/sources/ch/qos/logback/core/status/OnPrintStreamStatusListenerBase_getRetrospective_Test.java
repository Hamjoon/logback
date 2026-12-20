package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_getRetrospective_Test {

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected PrintStream getPrintStream() {
            // Use a harmless PrintStream for the purpose of the test.
            return System.out;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh listener before each test to avoid state leakage.
        listener = new TestListener();
        // Fresh instance for every test to guarantee isolation.
        listener = new TestListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests.
        listener = null;
        listener = null;
    }

    /**
     * Supplies the various threshold values required by the parameterized test.
     */
    private static Stream<Arguments> provideRetrospectiveValues() {
        return Stream.of(// default (no explicit set) – handled by a dedicated test below
        Arguments.of(0L), Arguments.of(-100L), Arguments.of(5000L), Arguments.of(Long.MAX_VALUE), Arguments.of(Long.MIN_VALUE), Arguments.of(12345L));
    }

    @Test
    void getRetrospective_returnsDefaultValue() {
        // GIVEN a newly created listener (setup in @BeforeEach)
        // WHEN we query the retrospective threshold
        long actual = listener.getRetrospective();
        // THEN it should equal the class‑level default.
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, actual, "Default retrospective threshold should match the constant value.");
    }

    @Test
    void getRetrospective_reflectsValueSetViaSetter() {
        // GIVEN a listener and a custom threshold
        long customThreshold = 1234L;
        listener.setRetrospective(customThreshold);
        // WHEN we retrieve the threshold
        long actual = listener.getRetrospective();
        // THEN it should be the value we set.
        assertEquals(customThreshold, actual, "Retrospective threshold should reflect the value set by setRetrospective().");
    }

    @Test
    void getRetrospective_unchangedAfterStartAndStop() {
        long custom = 12345L;
        listener.setRetrospective(custom);
        // start() and stop() are part of the LifeCycle contract
        listener.start();
        listener.stop();
        assertEquals(custom, listener.getRetrospective(), "Lifecycle transitions must not alter the retrospective threshold.");
    }

    @Test
    void getRetrospective_canBeChangedAfterStart() {
        listener.setRetrospective(0L);
        // listener is now started
        listener.start();
        // change after start
        listener.setRetrospective(200L);
        assertEquals(200L, listener.getRetrospective(), "Retrospective threshold should be mutable after the listener has been started.");
    }

    @Test
    void getRetrospective_canBeChangedAfterStop() {
        listener.setRetrospective(400L);
        // stop without a prior start is allowed
        listener.stop();
        // change after stop
        listener.setRetrospective(800L);
        assertEquals(800L, listener.getRetrospective(), "Retrospective threshold should be mutable after the listener has been stopped.");
    }

    @Test
    void getRetrospective_lastSetWins() {
        listener.setRetrospective(111L);
        // overwrite
        listener.setRetrospective(777L);
        assertEquals(777L, listener.getRetrospective(), "The most recent call to setRetrospective should overwrite previous values.");
    }

    @Test
    void getRetrospective_unchangedBySetPrefix() {
        listener.setPrefix("testPrefix");
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, listener.getRetrospective(), "Setting a prefix must not modify the retrospective threshold.");
    }

    @Test
    void getRetrospective_unchangedBySetResetResistant() {
        listener.setResetResistant(true);
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, listener.getRetrospective(), "Enabling reset resistance must not modify the retrospective threshold.");
    }

    @Test
    void getRetrospective_unchangedByAddStatusEvent(@Mock Status dummyStatus) {
        // Arrange: set a known threshold
        listener.setRetrospective(123L);
        // Act: add a status event (the listener prints it, but we only care about side‑effects)
        listener.addStatusEvent(dummyStatus);
        // Assert: threshold stays the same
        assertEquals(123L, listener.getRetrospective(), "Adding a status event must not alter the retrospective threshold.");
    }

    @Test
    void getRetrospective_defaultWithConcretePrintStreamImplementation() {
        // The TestListener already provides a non‑null PrintStream.
        assertNotNull(listener.getPrintStream(), "Concrete implementation must return a non‑null PrintStream.");
        assertEquals(OnPrintStreamStatusListenerBase.DEFAULT_RETROSPECTIVE, listener.getRetrospective(), "Without any configuration, the default retrospective threshold must be returned.");
    }
}