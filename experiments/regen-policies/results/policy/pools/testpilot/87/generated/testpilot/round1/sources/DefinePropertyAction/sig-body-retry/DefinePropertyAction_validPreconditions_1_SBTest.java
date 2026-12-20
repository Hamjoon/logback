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
        // The "name" attribute is mandatory for <define>
        Mockito.when(attrs.getValue("name")).thenReturn("myProperty");
        // The "value" attribute (or an equivalent source) is also required for a successful definition
        Mockito.when(attrs.getValue("value")).thenReturn("someValue");
        // The "class" attribute is optional for DefinePropertyAction; we leave it undefined (null)
        Mockito.when(attrs.getValue("class")).thenReturn(null);

        boolean validResult = action.validPreconditions(ic, "define", attrs);
        assertTrue("validPreconditions should return true when the required 'name' and 'value' attributes are present", validResult);

        // ---- Scenario 2: required 'name' attribute is missing (invalid) ----
        // Remove the 'name' attribute while keeping the 'value' attribute (which is irrelevant when name is missing)
        Mockito.when(attrs.getValue("name")).thenReturn(null);
        // 'value' can stay the same; it does not affect the outcome when 'name' is absent
        boolean invalidResult = action.validPreconditions(ic, "define", attrs);
        assertFalse("validPreconditions should return false when the required 'name' attribute is missing", invalidResult);
    }
}
