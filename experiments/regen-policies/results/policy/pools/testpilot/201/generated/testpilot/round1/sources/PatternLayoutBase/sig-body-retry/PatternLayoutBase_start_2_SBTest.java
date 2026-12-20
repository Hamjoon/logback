package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link PatternLayoutBase#start()}.
 */
public class PatternLayoutBase_start_2_SBTest {

    /**
     * Verifies that {@code start()} adds an {@link ErrorStatus}
     * when the pattern is null/empty and when the pattern cannot be parsed.
     */
    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Common mocks
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // -----------------------------------------------------------------
        // 1) Null / empty pattern → “Empty or null pattern.” error
        // -----------------------------------------------------------------
        TestPatternLayout layoutWithNullPattern = new TestPatternLayout();
        layoutWithNullPattern.setContext(mockContext);
        // pattern is null by default
        layoutWithNullPattern.start();

        ArgumentCaptor<ErrorStatus> captor1 = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(mockStatusManager).add(captor1.capture());
        ErrorStatus errorStatus1 = captor1.getValue();
        assertEquals("Empty or null pattern.", errorStatus1.getMessage());

        // Reset mock to capture the next interaction cleanly
        Mockito.reset(mockStatusManager);

        // -----------------------------------------------------------------
        // 2) Invalid pattern → ScanException wrapped in an ErrorStatus
        // -----------------------------------------------------------------
        TestPatternLayout layoutWithBadPattern = new TestPatternLayout();
        layoutWithBadPattern.setContext(mockContext);
        layoutWithBadPattern.setPattern("%unknown"); // not present in the empty converter map
        layoutWithBadPattern.start();

        ArgumentCaptor<ErrorStatus> captor2 = ArgumentCaptor.forClass(ErrorStatus.class);
        Mockito.verify(mockStatusManager).add(captor2.capture());
        ErrorStatus errorStatus2 = captor2.getValue();

        // The message should contain the generic parse‑failure prefix
        assertThat(errorStatus2.getMessage(),
                containsString("Failed to parse pattern"));
        // The origin of the status must be the layout instance
        assertEquals(layoutWithBadPattern, errorStatus2.getOrigin());
        // The underlying cause must be a ScanException
        assertNotNull(errorStatus2.getThrowable());
        assertTrue(errorStatus2.getThrowable() instanceof ScanException);
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     * It supplies an empty converter map, which forces the parser to fail for
     * unknown conversion words.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No default converters – the map is deliberately empty.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getEffectiveConverterMap() {
            // Use the empty map for the test; this overrides the public method in the superclass.
            return Collections.emptyMap();
        }
    }
}
