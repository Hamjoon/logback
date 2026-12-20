package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefinePropertyAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // ---- Scenario 1: both required attributes are present (valid) ----
        Mockito.when(attrs.getValue("name")).thenReturn("myProperty");
        // the "class" attribute is optional for DefinePropertyAction, we return null to simulate its absence
        Mockito.when(attrs.getValue("class")).thenReturn(null);

        boolean validResult = action.validPreconditions(ic, "define", attrs);
        assertTrue("validPreconditions should return true when the required 'name' attribute is present", validResult);

        // ---- Scenario 2: required 'name' attribute is missing (invalid) ----
        Mockito.when(attrs.getValue("name")).thenReturn(null);
        // keep the previous stub for "class" (still null) – it does not affect the outcome
        boolean invalidResult = action.validPreconditions(ic, "define", attrs);
        assertFalse("validPreconditions should return false when the required 'name' attribute is missing", invalidResult);
    }
}
