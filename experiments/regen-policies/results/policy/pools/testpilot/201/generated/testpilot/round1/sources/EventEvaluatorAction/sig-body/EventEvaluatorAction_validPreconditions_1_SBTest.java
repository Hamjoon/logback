package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_SBTest {

    /**
     * Subclass that makes the protected {@code validPreconditions} method accessible for testing.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String elementName, Attributes attrs) {
            return super.validPreconditions(ctx, elementName, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "evaluator";

        // Attributes with a valid "name" attribute
        Attributes attrsWithName = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithName.getValue("name")).thenReturn("myEvaluator");

        // Attributes without a "name" attribute (null)
        Attributes attrsWithoutName = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithoutName.getValue("name")).thenReturn(null);

        // Act & Assert
        // When the required "name" attribute is present, the pre‑condition should be satisfied.
        assertTrue("validPreconditions should return true when a non‑null name attribute is supplied",
                action.callValidPreconditions(mockContext, elementName, attrsWithName));

        // When the required "name" attribute is missing, the pre‑condition should fail.
        assertFalse("validPreconditions should return false when the name attribute is missing",
                action.callValidPreconditions(mockContext, elementName, attrsWithoutName));
    }
}
