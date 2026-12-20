package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class DefinePropertyAction_validPreconditions_1_SBTest {

    /**
     * Helper subclass that exposes the protected {@code validPreconditions} method.
     */
    private static class TestableDefinePropertyAction extends DefinePropertyAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Mocks required by the action
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        TestableDefinePropertyAction action = new TestableDefinePropertyAction();

        // -------------------------------------------------
        // 1. All required attributes present and class is loadable -> should be valid
        // -------------------------------------------------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("name")).thenReturn("myProperty");
        Mockito.when(attrsValid.getValue("class")).thenReturn("java.lang.String");

        boolean resultValid = action.callValidPreconditions(ic, "define", attrsValid);
        assertTrue("validPreconditions should return true when name is present and class can be loaded", resultValid);

        // -------------------------------------------------
        // 2. Missing required 'name' attribute -> should be invalid
        // -------------------------------------------------
        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null);
        Mockito.when(attrsMissingName.getValue("class")).thenReturn(null);

        boolean resultMissingName = action.callValidPreconditions(ic, "define", attrsMissingName);
        assertFalse("validPreconditions should return false when the 'name' attribute is missing", resultMissingName);

        // -------------------------------------------------
        // 3. Invalid class name supplied -> should still be considered valid by validPreconditions
        // -------------------------------------------------
        // The {@code validPreconditions} method only checks for the presence of the required
        // 'name' attribute.  The existence (or loadability) of the class is verified later
        // during the execution of the action, not during the pre‑condition check.
        Attributes attrsInvalidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsInvalidClass.getValue("name")).thenReturn("myProperty");
        Mockito.when(attrsInvalidClass.getValue("class")).thenReturn("non.existent.ClassName");

        boolean resultInvalidClass = action.callValidPreconditions(ic, "define", attrsInvalidClass);
        assertTrue("validPreconditions should return true when the 'name' attribute is present, even if the 'class' attribute cannot be loaded", resultInvalidClass);
    }
}
