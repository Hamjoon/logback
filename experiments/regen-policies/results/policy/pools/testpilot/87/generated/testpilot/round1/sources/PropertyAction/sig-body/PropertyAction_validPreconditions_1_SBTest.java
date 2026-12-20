package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link PropertyAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class PropertyAction_validPreconditions_1_SBTest {

    /**
     * A testable subclass that captures calls to {@code addWarn}.
     */
    private static class TestablePropertyAction extends PropertyAction {
        String lastWarnMessage = null;

        @Override
        protected void addWarn(String msg) {
            this.lastWarnMessage = msg;
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestablePropertyAction action = new TestablePropertyAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act & Assert for deprecated element name
        boolean resultDep = action.validPreconditions(ctx, "substitutionProperty", attrs);
        assertTrue("validPreconditions should always return true", resultDep);
        assertThat("A deprecation warning must be issued for 'substitutionProperty'",
                action.lastWarnMessage,
                containsString("[substitutionProperty] element has been deprecated. Please use the [variable] element instead."));

        // Reset captured warning
        action.lastWarnMessage = null;

        // Act & Assert for a normal element name
        boolean resultNormal = action.validPreconditions(ctx, "variable", attrs);
        assertTrue("validPreconditions should always return true", resultNormal);
        assertNull("No warning should be issued for non‑deprecated element names", action.lastWarnMessage);
    }
}
