package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class DefinePropertyAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        DefinePropertyAction action = new DefinePropertyAction();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);

        // --------- Scenario 1: both class and name are valid ----------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("class")).thenReturn("java.lang.String");
        Mockito.when(attrsValid.getValue("name")).thenReturn("myProp");

        // Act
        boolean resultValid = action.validPreconditions(ic, "define", attrsValid);

        // Assert
        assertTrue("validPreconditions should return true when class and name are present", resultValid);

        // --------- Scenario 2: class attribute refers to a non‑existent class ----------
        // Note: DefinePropertyAction only checks that the attribute is present,
        // it does **not** attempt to load the class at this stage, so the result
        // is expected to be true.
        Attributes attrsBadClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsBadClass.getValue("class")).thenReturn("non.existent.Class");
        Mockito.when(attrsBadClass.getValue("name")).thenReturn("myProp");

        // Act
        boolean resultBadClass = action.validPreconditions(ic, "define", attrsBadClass);

        // Assert
        assertTrue("validPreconditions should return true when class attribute is present, even if the class cannot be loaded", resultBadClass);

        // --------- Scenario 3: missing name attribute ----------
        Attributes attrsMissingName = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingName.getValue("class")).thenReturn("java.lang.String");
        Mockito.when(attrsMissingName.getValue("name")).thenReturn(null);

        // Act
        boolean resultMissingName = action.validPreconditions(ic, "define", attrsMissingName);

        // Assert
        assertFalse("validPreconditions should return false when name attribute is missing", resultMissingName);
    }
}
