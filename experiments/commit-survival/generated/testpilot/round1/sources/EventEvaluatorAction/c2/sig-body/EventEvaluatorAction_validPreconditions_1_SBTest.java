package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Mock the interpretation context – its behaviour is not exercised by validPreconditions
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // --------------------------------------------------------------------
        // 1) No "name" attribute → the pre‑condition should be reported as invalid
        // --------------------------------------------------------------------
        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null);

        // EventEvaluatorAction is concrete; if it ever becomes abstract we can use an anonymous subclass.
        EventEvaluatorAction action = new EventEvaluatorAction() {};

        boolean resultMissingName = action.validPreconditions(ctx, "eventEvaluator", attrsMissingName);
        assertFalse("validPreconditions should return false when the 'name' attribute is missing",
                resultMissingName);

        // --------------------------------------------------------------------
        // 2) Valid "name" attribute → the pre‑condition should be reported as valid
        // --------------------------------------------------------------------
        Attributes attrsWithName = Mockito.mock(Attributes.class);
        Mockito.when(attrsWithName.getValue("name")).thenReturn("myEvaluator");

        boolean resultWithName = action.validPreconditions(ctx, "eventEvaluator", attrsWithName);
        assertTrue("validPreconditions should return true when a non‑empty 'name' attribute is supplied",
                resultWithName);
    }
}
