package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_stop_Test {

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return "";
        }

        /**
         * Helper to set the protected {@code started} flag to {@code true}.
         */
        void setStartedTrue() {
            this.started = true;
        }

        /**
         * Expose the {@link StatusManager} for testing purposes.
         * The {@code DynamicConverter} itself does not provide a public accessor,
         * but the underlying {@link Context} does.
         */
        StatusManager getStatusManager() {
            Context ctx = getContext();
            return ctx != null ? ctx.getStatusManager() : null;
        }
    }

    @Test
    void stopShouldResetStartedFlag() {
        // GIVEN a converter whose started flag is true
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setStartedTrue();
        assertTrue(converter.isStarted(), "Precondition: converter must be started");
        // WHEN stop() is invoked
        converter.stop();
        // THEN the started flag is false
        assertFalse(converter.isStarted(), "stop() should set started to false");
    }

    @Test
    void stopOnNeverStartedConverterLeavesStartedFalse() {
        // GIVEN a freshly created converter (not started)
        TestDynamicConverter converter = new TestDynamicConverter();
        assertFalse(converter.isStarted(), "Converter should not be started initially");
        // WHEN stop() is invoked
        converter.stop();
        // THEN the started flag remains false
        assertFalse(converter.isStarted(), "stop() on a non‑started converter should keep started false");
    }

    @Test
    void stopAfterSuccessfulStartResetsStartedFlag() {
        // GIVEN a converter that has been started via start()
        TestDynamicConverter converter = new TestDynamicConverter();
        // should set started = true
        converter.start();
        assertTrue(converter.isStarted(), "Converter must be started after start()");
        // WHEN stop() is invoked
        converter.stop();
        // THEN started flag is false
        assertFalse(converter.isStarted(), "After stop() the converter must not be started");
    }

    @Test
    void stopIdempotentWhenCalledTwiceConsecutively() {
        // GIVEN a started converter
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.start();
        assertTrue(converter.isStarted());
        // WHEN stop() is called twice
        converter.stop();
        // second call should have no side‑effects
        converter.stop();
        // THEN started flag stays false and no exception is thrown
        assertFalse(converter.isStarted(), "Started flag must remain false after second stop()");
    }

    @Test
    void stopDoesNotAlterOptionList() {
        // GIVEN a converter with a specific option list
        TestDynamicConverter converter = new TestDynamicConverter();
        List<String> initialOptions = new ArrayList<>(Arrays.asList("opt1", "opt2"));
        converter.setOptionList(initialOptions);
        // start does not modify the list
        converter.start();
        // Capture the reference before stop()
        List<String> beforeStop = converter.getOptionList();
        // WHEN stop() is invoked
        converter.stop();
        // THEN the option list reference (and contents) are unchanged
        assertSame(beforeStop, converter.getOptionList(), "Option list reference must remain the same after stop()");
        assertEquals(initialOptions, converter.getOptionList(), "Option list contents must remain unchanged after stop()");
    }

    @Test
    void stopDoesNotChangeInjectedContext(@Mock Context mockContext) {
        // GIVEN a converter with a mocked Context injected
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setContext(mockContext);
        assertSame(mockContext, converter.getContext(), "Context must be set correctly before stop()");
        // WHEN stop() is called without a prior start()
        converter.stop();
        // THEN the same Context instance is still returned
        assertSame(mockContext, converter.getContext(), "stop() must not modify the previously injected Context");
    }

    @Test
    void stopPreservesPreviouslyAddedErrorStatus() {
        // GIVEN a converter that has recorded an error status
        TestDynamicConverter converter = new TestDynamicConverter();
        // Use a real Context implementation so that a StatusManager is available
        ContextBase ctx = new ContextBase();
        converter.setContext(ctx);
        String errorMsg = "sample error";
        converter.addError(errorMsg);
        // Verify that the error status is indeed present before stop()
        StatusManager smBefore = converter.getStatusManager();
        List<Status> statusListBefore = smBefore.getCopyOfStatusList();
        assertTrue(statusListBefore.stream().anyMatch(s -> s.getMessage().equals(errorMsg)), "Error status must be present before stop()");
        // WHEN stop() is invoked
        converter.stop();
        // THEN the error status is still present
        StatusManager smAfter = converter.getStatusManager();
        List<Status> statusListAfter = smAfter.getCopyOfStatusList();
        assertTrue(statusListAfter.stream().anyMatch(s -> s.getMessage().equals(errorMsg)), "Error status must remain after stop()");
        assertFalse(converter.isStarted(), "started flag must be false after stop()");
    }

    @Test
    void stopDoesNotModifyOptionListWhenListIsReplacedAfterStart() {
        // GIVEN a converter where the option list is replaced after start()
        TestDynamicConverter converter = new TestDynamicConverter();
        List<String> firstList = Arrays.asList("first");
        converter.setOptionList(firstList);
        converter.start();
        List<String> secondList = Arrays.asList("second", "third");
        // replace after start()
        converter.setOptionList(secondList);
        // the list we expect to see after stop()
        List<String> expected = secondList;
        // WHEN stop() is called
        converter.stop();
        // THEN the option list equals the list that was set last (unchanged by stop)
        assertEquals(expected, converter.getOptionList(), "Option list must remain exactly as set before stop()");
    }

    @Test
    void multipleStartsFollowedByStopResultInStartedFalse() {
        // GIVEN a converter that receives two start() calls
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.start();
        // second call should be harmless
        converter.start();
        assertTrue(converter.isStarted(), "Converter must be started after two start() calls");
        // WHEN stop() is invoked once
        converter.stop();
        // THEN started flag is false
        assertFalse(converter.isStarted(), "After stop() the converter must not be started, regardless of how many times start() was called");
    }

    @Test
    void startAfterStopCanRestartConverter() {
        // GIVEN a converter that has been started, stopped, and then started again
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.start();
        assertTrue(converter.isStarted(), "Should be started after first start()");
        converter.stop();
        assertFalse(converter.isStarted(), "Should be stopped after stop()");
        // WHEN start() is called again
        converter.start();
        // THEN the converter is started again
        assertTrue(converter.isStarted(), "Converter must be startable again after a previous stop()");
    }
}
