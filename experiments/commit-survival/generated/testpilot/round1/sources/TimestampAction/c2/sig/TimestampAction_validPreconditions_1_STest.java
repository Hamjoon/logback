package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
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
        // Arrange
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);

        // ----------- case 1: correct element name and a non‑empty "key" attribute ----------
        Attributes attrsWithKey = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithKey.getValue("key")).thenReturn("myTimestampKey");

        boolean resultOk = action.callValidPreconditions(mockCtx, "timestamp", attrsWithKey);
        assertThat("validPreconditions should return true for a proper <timestamp> element with a key",
                resultOk, is(true));

        // ----------- case 2: wrong element name ----------
        boolean resultWrongName = action.callValidPreconditions(mockCtx, "foo", attrsWithKey);
        assertThat("validPreconditions should return false when the element name is not \"timestamp\"",
                resultWrongName, is(false));

        // ----------- case 3: missing \"key\" attribute ----------
        Attributes attrsWithoutKey = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutKey.getValue("key")).thenReturn(null); // simulate missing attribute

        boolean resultMissingKey = action.callValidPreconditions(mockCtx, "timestamp", attrsWithoutKey);
        assertThat("validPreconditions should return false when the required \"key\" attribute is absent",
                resultMissingKey, is(false));
    }
}
