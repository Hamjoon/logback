package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link TimestampAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class TimestampAction_validPreconditions_1_STest {

    /**
     * Exposes the protected {@code validPreconditions} method so that it can be invoked from the test.
     */
    private static class TestableTimestampAction extends TimestampAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange – common objects
        // -----------------------------------------------------------------
        TestableTimestampAction action = new TestableTimestampAction();

        // Create a real interpretation context (no need to mock it)
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new LoggerContext());

        // A dummy parent model – any non‑null Model satisfies the current implementation
        Model dummyParent = Mockito.mock(Model.class);
        ctx.pushObject(dummyParent); // make the model the current object on the stack

        // Mock the Attributes object
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1️⃣  Positive case – correct element name and a non‑empty "key"
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("key")).thenReturn("myTimestampKey");
        boolean resultPositive = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertThat("validPreconditions should return true when name is 'timestamp' and key is present",
                resultPositive, is(true));

        // -----------------------------------------------------------------
        // 2️⃣  Negative case – correct element name but missing "key"
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("key")).thenReturn(null); // simulate missing attribute
        boolean resultMissingKey = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertThat("validPreconditions should return false when the required 'key' attribute is missing",
                resultMissingKey, is(false));

        // -----------------------------------------------------------------
        // 3️⃣  Negative case – wrong element name
        // -----------------------------------------------------------------
        Mockito.when(attrs.getValue("key")).thenReturn("someKey"); // key present again
        boolean resultWrongName = action.callValidPreconditions(ctx, "notTimestamp", attrs);
        assertThat("validPreconditions should return false when the element name is not 'timestamp'",
                resultWrongName, is(false));
    }
}
