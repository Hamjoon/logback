package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link TimestampAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class TimestampAction_validPreconditions_1_STest {

    /**
     * Exposes the protected {@code validPreconditions} method for testing.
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
        // ----------- Arrange ----------
        TestableTimestampAction action = new TestableTimestampAction();

        // Use a real SaxEventInterpretationContext (instead of a mock) so that any internal
        // calls to the context (e.g., getObjectMap()) behave as expected.
        SaxEventInterpretationContext realCtx = new SaxEventInterpretationContext(new ContextBase());

        // ----------- case 1: correct element name and a non‑empty "key" attribute ----------
        Attributes attrsWithKey = mock(Attributes.class);
        when(attrsWithKey.getValue("key")).thenReturn("myTimestampKey");

        boolean resultOk = action.callValidPreconditions(realCtx, "timestamp", attrsWithKey);
        assertThat("validPreconditions should return true for a proper <timestamp> element with a key",
                resultOk, is(true));

        // ----------- case 2: wrong element name ----------
        boolean resultWrongName = action.callValidPreconditions(realCtx, "foo", attrsWithKey);
        assertThat("validPreconditions should return false when the element name is not \"timestamp\"",
                resultWrongName, is(false));

        // ----------- case 3: missing \"key\" attribute ----------
        Attributes attrsWithoutKey = mock(Attributes.class);
        when(attrsWithoutKey.getValue("key")).thenReturn(null); // simulate missing attribute

        boolean resultMissingKey = action.callValidPreconditions(realCtx, "timestamp", attrsWithoutKey);
        assertThat("validPreconditions should return false when the required \"key\" attribute is absent",
                resultMissingKey, is(false));
    }
}
