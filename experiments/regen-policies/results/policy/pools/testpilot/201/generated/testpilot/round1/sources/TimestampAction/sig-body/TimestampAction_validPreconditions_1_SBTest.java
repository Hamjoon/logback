package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TimestampAction_validPreconditions_1_SBTest {

    /**
     * A thin wrapper around {@link TimestampAction} that makes the protected
     * {@code validPreconditions} method publicly accessible and captures any
     * error messages that {@code addError} would normally log.
     */
    private static class TestableTimestampAction extends TimestampAction {
        private final List<String> errors = new ArrayList<>();

        @Override
        protected void addError(String msg) {
            errors.add(msg);
        }

        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public List<String> getErrors() {
            return errors;
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Setup common test fixtures
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        TestableTimestampAction action = new TestableTimestampAction();

        // --------------------------------------------------------------------
        // 1) Both required attributes are present and non‑empty → valid = true
        // --------------------------------------------------------------------
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertTrue("validPreconditions should return true when both attributes are valid", result);
        assertTrue("No errors should be recorded when attributes are valid", action.getErrors().isEmpty());

        // --------------------------------------------------------------------
        // 2) Missing 'key' attribute → valid = false, appropriate error recorded
        // --------------------------------------------------------------------
        action.getErrors().clear();
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'key' is missing", result);
        assertEquals("Exactly one error should be recorded for missing key", 1, action.getErrors().size());
        assertTrue("Error message should mention the key attribute",
                action.getErrors().get(0).contains(TimestampAction.KEY_ATTRIBUTE));

        // --------------------------------------------------------------------
        // 3) Missing 'datePattern' attribute → valid = false, appropriate error recorded
        // --------------------------------------------------------------------
        action.getErrors().clear();
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(null);
        result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'datePattern' is missing", result);
        assertEquals("Exactly one error should be recorded for missing datePattern", 1, action.getErrors().size());
        assertTrue("Error message should mention the datePattern attribute",
                action.getErrors().get(0).contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));

        // --------------------------------------------------------------------
        // 4) Both attributes missing → valid = false, two errors recorded
        // --------------------------------------------------------------------
        action.getErrors().clear();
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("   "); // all spaces
        result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when both attributes are empty", result);
        assertEquals("Two errors should be recorded when both attributes are invalid", 2, action.getErrors().size());
        assertTrue("First error should refer to key attribute",
                action.getErrors().get(0).contains(TimestampAction.KEY_ATTRIBUTE));
        assertTrue("Second error should refer to datePattern attribute",
                action.getErrors().get(1).contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }
}
