package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TimestampAction_validPreconditions_1_STest {

    // expose the protected method for testing
    private static class TestableTimestampAction extends TimestampAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // common mocks
        Attributes attrs = Mockito.mock(Attributes.class);
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Model model = Mockito.mock(Model.class);
        Mockito.when(ctx.getModel()).thenReturn(model);

        TestableTimestampAction action = new TestableTimestampAction();

        // -------------------------------------------------
        // 1. Valid case: correct element name, key present, model non‑null
        Mockito.when(attrs.getValue("key")).thenReturn("myKey");
        assertTrue("validPreconditions should return true for a correct <timestamp> element",
                action.callValidPreconditions(ctx, "timestamp", attrs));

        // -------------------------------------------------
        // 2. Invalid case: missing 'key' attribute
        Mockito.when(attrs.getValue("key")).thenReturn(null);
        assertFalse("validPreconditions should return false when 'key' attribute is missing",
                action.callValidPreconditions(ctx, "timestamp", attrs));

        // -------------------------------------------------
        // 3. Invalid case: wrong element name
        Mockito.when(attrs.getValue("key")).thenReturn("myKey"); // restore key for this check
        assertFalse("validPreconditions should return false for an unexpected element name",
                action.callValidPreconditions(ctx, "notTimestamp", attrs));

        // -------------------------------------------------
        // 4. Invalid case: null model in the interpretation context
        Mockito.when(ctx.getModel()).thenReturn(null);
        assertFalse("validPreconditions should return false when the context model is null",
                action.callValidPreconditions(ctx, "timestamp", attrs));
    }
}
