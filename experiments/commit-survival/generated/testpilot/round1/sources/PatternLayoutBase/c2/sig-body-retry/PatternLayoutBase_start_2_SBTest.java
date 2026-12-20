package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PatternLayoutBase_start_2_SBTest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} that supplies empty
     * converter maps. This is sufficient for parsing a literal pattern such as "Hello".
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        // Required by PatternLayoutBase – returns a map of converter words to class names.
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }

        // Returns a map of converter words to actual Converter classes.
        @Override
        public Map<String, Class<? extends Converter<Object>>> getEffectiveConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // 1. Successful start with a non‑empty literal pattern
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);
        layout.setPattern("Hello"); // literal text – no converters required
        layout.start();

        // the layout should be marked as started
        assertTrue("Layout should be started for a valid pattern", layout.isStarted());

        // no error status must have been added to the status manager
        verify(mockStatusManager, never()).add(any(ErrorStatus.class));

        // -----------------------------------------------------------------
        // 2. Failure when pattern is null (empty or null pattern case)
        // -----------------------------------------------------------------
        // Reset interactions so that we only capture statuses from the second start
        reset(mockStatusManager);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        TestPatternLayout layoutWithNullPattern = new TestPatternLayout();
        layoutWithNullPattern.setContext(mockContext);
        layoutWithNullPattern.setPattern(null); // trigger the early‑exit path
        layoutWithNullPattern.start();

        // layout must not be started
        assertFalse("Layout must not start when pattern is null", layoutWithNullPattern.isStarted());

        // an ErrorStatus with the expected message should have been added
        ArgumentCaptor<ErrorStatus> captor = ArgumentCaptor.forClass(ErrorStatus.class);
        verify(mockStatusManager, atLeastOnce()).add(captor.capture());

        boolean foundExpectedMessage = captor.getAllValues().stream()
                .anyMatch(es -> es.getMessage().contains("Empty or null pattern."));
        assertTrue("An ErrorStatus with message about empty or null pattern must be added",
                foundExpectedMessage);
    }
}
