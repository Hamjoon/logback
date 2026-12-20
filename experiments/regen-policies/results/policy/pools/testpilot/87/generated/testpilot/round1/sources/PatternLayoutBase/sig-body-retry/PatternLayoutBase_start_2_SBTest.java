package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;          // <-- corrected import
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PatternLayoutBase#start()}.
 */
public class PatternLayoutBase_start_2_SBTest {

    /**
     * Verifies that {@code start()} behaves correctly for a null/empty pattern
     * (adds an {@link ErrorStatus}) and for a valid pattern (initialises the layout
     * without adding errors and marks the layout as started).
     */
    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1) Null pattern → should add an ErrorStatus
        // -------------------------------------------------
        Context mockContext1 = Mockito.mock(Context.class);
        StatusManager mockStatusManager1 = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext1.getStatusManager()).thenReturn(mockStatusManager1);

        TestPatternLayout layoutWithNullPattern = new TestPatternLayout();
        layoutWithNullPattern.setContext(mockContext1);
        layoutWithNullPattern.setPattern(null); // null pattern triggers the error path
        layoutWithNullPattern.start();

        // capture the ErrorStatus that was added
        ArgumentCaptor<ErrorStatus> errorCaptor = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(mockStatusManager1).add(errorCaptor.capture());
        assertThat(errorCaptor.getValue().getMessage(),
                containsString("Empty or null pattern"));

        // -------------------------------------------------
        // 2) Valid pattern → should start without errors
        // -------------------------------------------------
        Context mockContext2 = Mockito.mock(Context.class);
        StatusManager mockStatusManager2 = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext2.getStatusManager()).thenReturn(mockStatusManager2);

        TestPatternLayout layoutWithValidPattern = new TestPatternLayout();
        layoutWithValidPattern.setContext(mockContext2);
        layoutWithValidPattern.setPattern("%msg"); // a simple, valid pattern
        layoutWithValidPattern.start();

        // layout must be marked as started
        assertTrue("Layout should be started for a valid pattern", layoutWithValidPattern.isStarted());

        // no error status should have been added for the successful case
        Mockito.verify(mockStatusManager2, Mockito.never()).add(Mockito.any(ErrorStatus.class));
    }

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // Not needed for the start() tests
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test an empty map is sufficient.
            return Collections.emptyMap();
        }
    }
}
