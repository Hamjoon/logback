package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampAction_validPreconditions_1_SBTest {

    /**
     * A thin wrapper around {@link TimestampAction} that makes the protected
     * {@code validPreconditions} method public and captures error messages
     * passed to {@code addError}.
     */
    private static class TestableTimestampAction extends TimestampAction {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        public List<String> getErrors() {
            return errors;
        }

        // expose the protected method for testing
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                              String name,
                                              Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        TestableTimestampAction action = new TestableTimestampAction();

        // -----------------------------------------------------------------
        // 1. Both required attributes are present and non‑empty → valid = true
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertTrue("validPreconditions should return true when both attributes are set", result);
        assertThat("No errors should be recorded", action.getErrors(), empty());

        // -----------------------------------------------------------------
        // 2. Missing 'key' attribute → valid = false, appropriate error added
        // -----------------------------------------------------------------
        action.getErrors().clear(); // reset
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");

        result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'key' is missing", result);
        assertThat("Exactly one error should be recorded for missing key",
                action.getErrors(), hasSize(1));
        assertThat(action.getErrors().get(0),
                containsString("Attribute named [" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty"));

        // -----------------------------------------------------------------
        // 3. Missing 'datePattern' attribute → valid = false, appropriate error added
        // -----------------------------------------------------------------
        action.getErrors().clear(); // reset
        Mockito.when(attrs.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("   "); // spaces only

        result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when 'datePattern' is empty/blank", result);
        assertThat("Exactly one error should be recorded for missing datePattern",
                action.getErrors(), hasSize(1));
        assertThat(action.getErrors().get(0),
                containsString("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }
}
