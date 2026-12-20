package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code start()} method of {@link PatternLayoutBase}.
 */
public class PatternLayoutBase_start_2_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} that supplies a
     * simple converter map containing the {@code %msg} conversion word.
     */
    private static class MyPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            Map<String, String> map = new HashMap<>();
            // IdentityCompositeConverter simply returns the formatted event unchanged.
            map.put("msg", "ch.qos.logback.core.pattern.IdentityCompositeConverter");
            return map;
        }

        // Required abstract method from PatternLayoutBase
        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters needed for this test.
            return new HashMap<>();
        }
    }

    @Test
    public void testStart() {
        // --------------------------------------------------------------------
        // Set up mocks for Context and StatusManager
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // --------------------------------------------------------------------
        // 1) Verify behaviour when pattern is null (error should be reported,
        //    layout must not be started)
        // --------------------------------------------------------------------
        MyPatternLayout layoutWithNullPattern = new MyPatternLayout();
        layoutWithNullPattern.setContext(mockContext);
        layoutWithNullPattern.setPattern(null); // explicitly null
        layoutWithNullPattern.start();

        assertFalse("Layout must not be started when pattern is null", layoutWithNullPattern.isStarted());

        // Capture the error status that should have been added
        ArgumentCaptor<ErrorStatus> errorCaptor = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(mockStatusManager).add(errorCaptor.capture());
        ErrorStatus capturedError = errorCaptor.getValue();
        assertThat("Error message should mention empty pattern",
                capturedError.getMessage(), containsString("Empty pattern"));

        // Reset mock interactions before the next scenario
        Mockito.reset(mockStatusManager);

        // --------------------------------------------------------------------
        // 2) Verify successful start with a valid pattern
        // --------------------------------------------------------------------
        MyPatternLayout layoutWithValidPattern = new MyPatternLayout();
        layoutWithValidPattern.setContext(mockContext);
        layoutWithValidPattern.setPattern("%msg"); // uses the converter supplied above
        layoutWithValidPattern.start();

        assertTrue("Layout should be started with a valid pattern", layoutWithValidPattern.isStarted());

        // No error status should have been added for the successful case
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(ErrorStatus.class));
    }
}
