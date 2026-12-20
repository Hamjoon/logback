package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import org.mockito.Mock;
import org.mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_stop_Test {

    private TestDynamicConverter converter;

    /**
     * Minimal concrete subclass used for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public void start() {
            // The protected field {@code started} is defined in the super‑class.
            // Setting it to {@code true} mimics the normal start behaviour.
            started = true;
        }

        @Override
        public String convert(Object event) {
            // The conversion logic is irrelevant for the {@code stop()} test.
            return null;
        }
    }

    /**
     * Subclass that exposes the protected {@code getOptionList()} for verification.
     */
    private static class TestDynamicConverterWithOption extends TestDynamicConverter {

        public List<String> getOptionListPublic() {
            // Directly return the protected list.
            return super.getOptionList();
        }
    }

    /**
     * Subclass that overrides {@code start()} and sets an additional flag.
     */
    private static class OverriddenStartConverter extends TestDynamicConverter {

        private boolean extraFlag = false;

        @Override
        public void start() {
            super.start();
            // custom behaviour added by the subclass
            extraFlag = true;
        }

        public boolean isExtraFlagSet() {
            return extraFlag;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the pattern consistent.
        converter = null;
    }

    @Test
    @DisplayName("stop() should set started flag to false when it was true")
    void stopShouldResetStartedFlag() {
        // given: the converter has been started
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started before calling stop()");
        // when: stop() is invoked
        converter.stop();
        // then: the started flag must be false
        assertFalse(converter.isStarted(), "Converter should not be started after stop()");
    }

    @Test
    @DisplayName("stop() should leave started flag false when it was already false")
    void stopWhenAlreadyStoppedDoesNotChangeState() {
        // given: the converter has never been started (started == false)
        assertFalse(converter.isStarted(), "Converter should initially be not started");
        // when: stop() is invoked
        converter.stop();
        // then: the started flag remains false
        assertFalse(converter.isStarted(), "Converter should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() called twice after start leaves started flag false")
    void stopCalledTwiceAfterStart() {
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition: converter must be started");
        // first stop
        converter.stop();
        // second stop – should be idempotent
        converter.stop();
        assertFalse(converter.isStarted(), "Converter must be stopped after two stop() calls");
    }

    @Test
    @DisplayName("converter can be restarted after stop")
    void startAfterStop() {
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started");
        converter.stop();
        assertFalse(converter.isStarted(), "Converter should be stopped after stop()");
        // restart
        converter.start();
        assertTrue(converter.isStarted(), "Converter must be started again after restart");
    }

    @Test
    @DisplayName("multiple starts before stop keep the flag true, then stop clears it")
    void multipleStartsBeforeStop() {
        converter.start();
        // second start – should have no adverse effect
        converter.start();
        assertTrue(converter.isStarted(), "Started flag must remain true after multiple starts");
        converter.stop();
        assertFalse(converter.isStarted(), "Started flag must be false after stop()");
    }

    @Test
    @DisplayName("multiple start‑stop cycles end in stopped state")
    void startStopCyclesEndStopped() {
        converter.start();
        converter.stop();
        converter.start();
        converter.stop();
        assertFalse(converter.isStarted(), "Final state must be stopped after even number of cycles");
    }

    @Test
    @DisplayName("odd number of start‑stop cycles leaves converter started")
    void oddStartStopCyclesLeaveStarted() {
        converter.start();
        converter.stop();
        converter.start();
        converter.stop();
        // one extra start
        converter.start();
        assertTrue(converter.isStarted(), "Final state must be started after odd number of starts");
    }

    @Test
    @DisplayName("option list remains unchanged after start/stop")
    void optionListUnchangedAfterStartStop() {
        // Prepare a non‑empty option list
        List<String> originalList = new ArrayList<>();
        originalList.add("firstOption");
        originalList.add("secondOption");
        // Use the subclass that exposes getOptionList()
        TestDynamicConverterWithOption conv = new TestDynamicConverterWithOption();
        conv.setOptionList(originalList);
        // start should not modify the list
        conv.start();
        // stop should also leave it untouched
        conv.stop();
        // Verify that the same instance (and thus the same contents) is returned
        assertSame(originalList, conv.getOptionListPublic(), "Option list must be the exact same instance after start/stop");
    }

    @Test
    @DisplayName("context remains unchanged after start/stop")
    void contextUnchangedAfterStartStop(@Mock Context mockContext) {
        // Assign a mock Context
        converter.setContext(mockContext);
        converter.start();
        converter.stop();
        // The getter must return the very same Context instance that was set
        assertSame(mockContext, converter.getContext(), "Context should be unchanged by start() and stop()");
    }

    @Test
    @DisplayName("subclass overriding start() works correctly with stop()")
    void overriddenStartDoesNotBreakStop() {
        OverriddenStartConverter conv = new OverriddenStartConverter();
        // Invoke the overridden start()
        conv.start();
        // Verify both the standard started flag and the extra flag are set
        assertTrue(conv.isStarted(), "Converter must be started after overridden start()");
        assertTrue(conv.isExtraFlagSet(), "Extra flag set by subclass must be true");
        // stop() should not throw and must clear the started flag
        assertDoesNotThrow(conv::stop, "stop() should not throw even when start() is overridden");
        assertFalse(conv.isStarted(), "Started flag must be cleared after stop()");
    }
}