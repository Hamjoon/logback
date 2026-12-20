package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class TimestampAction_validPreconditions_1_SBTest {

    /**
     * Tests {@link TimestampAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * <p>
     * The method checks that the required attributes {@code key} and {@code datePattern}
     * are present and non‑empty.  It returns {@code true} only when both are supplied,
     * otherwise it records an error via {@code addError(String)} and returns {@code false}.
     * </p>
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Helper subclass that captures error messages instead of delegating to
        // the real ActionBase implementation.
        // --------------------------------------------------------------------
        class TestTimestampAction extends TimestampAction {
            private final List<String> errors = new ArrayList<>();

            @Override
            public void addError(String msg) {   // must be public to match ContextAware signature
                errors.add(msg);
            }

            List<String> getErrors() {
                return errors;
            }
        }

        // --------------------------------------------------------------------
        // Scenario 1: both required attributes are present and non‑empty.
        // --------------------------------------------------------------------
        TestTimestampAction action1 = new TestTimestampAction();
        Attributes attrs1 = Mockito.mock(Attributes.class);
        Mockito.when(attrs1.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs1.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        SaxEventInterpretationContext ctx1 = Mockito.mock(SaxEventInterpretationContext.class);

        boolean result1 = action1.validPreconditions(ctx1, "timestamp", attrs1);
        assertTrue("validPreconditions should return true when both attributes are valid", result1);
        assertThat("No errors should be recorded", action1.getErrors(), is(empty()));

        // --------------------------------------------------------------------
        // Scenario 2: missing 'key' attribute.
        // --------------------------------------------------------------------
        TestTimestampAction action2 = new TestTimestampAction();
        Attributes attrs2 = Mockito.mock(Attributes.class);
        Mockito.when(attrs2.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn(null); // missing
        Mockito.when(attrs2.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn("yyyy-MM-dd");
        SaxEventInterpretationContext ctx2 = Mockito.mock(SaxEventInterpretationContext.class);

        boolean result2 = action2.validPreconditions(ctx2, "timestamp", attrs2);
        assertFalse("validPreconditions should return false when 'key' is missing", result2);
        assertThat("An error about the missing key attribute must be recorded",
                action2.getErrors(),
                hasItem("Attribute named [" + TimestampAction.KEY_ATTRIBUTE + "] cannot be empty"));

        // --------------------------------------------------------------------
        // Scenario 3: missing 'datePattern' attribute.
        // --------------------------------------------------------------------
        TestTimestampAction action3 = new TestTimestampAction();
        Attributes attrs3 = Mockito.mock(Attributes.class);
        Mockito.when(attrs3.getValue(TimestampAction.KEY_ATTRIBUTE)).thenReturn("myKey");
        Mockito.when(attrs3.getValue(TimestampAction.DATE_PATTERN_ATTRIBUTE)).thenReturn(""); // empty
        SaxEventInterpretationContext ctx3 = Mockito.mock(SaxEventInterpretationContext.class);

        boolean result3 = action3.validPreconditions(ctx3, "timestamp", attrs3);
        assertFalse("validPreconditions should return false when 'datePattern' is empty", result3);
        assertThat("An error about the missing datePattern attribute must be recorded",
                action3.getErrors(),
                hasItem("Attribute named [" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "] cannot be empty"));
    }
}
