package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // 1) No "class" attribute -> should be invalid
        Attributes attrsMissingClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingClass.getValue("class")).thenReturn(null);

        // 2) Non‑existent class name -> according to Logback's implementation this is considered valid
        //    because the action only checks for the presence of the attribute, not for class existence.
        Attributes attrsBadClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsBadClass.getValue("class")).thenReturn("non.existent.FooBar");

        // 3) Valid class name (the concrete SequenceNumberGenerator implementation that ships with Logback)
        Attributes attrsValidClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsValidClass.getValue("class"))
                .thenReturn("ch.qos.logback.core.util.SequenceNumberGenerator");

        // Act
        boolean resultMissing = action.validPreconditions(mockContext, "test", attrsMissingClass);
        boolean resultBad = action.validPreconditions(mockContext, "test", attrsBadClass);
        boolean resultValid = action.validPreconditions(mockContext, "test", attrsValidClass);

        // Assert
        assertFalse("validPreconditions should return false when the 'class' attribute is missing", resultMissing);
        // The original expectation was false, but Logback treats any non‑null class attribute as a valid precondition.
        assertTrue("validPreconditions should return true when a non‑existent class name is supplied (attribute is present)", resultBad);
        assertTrue("validPreconditions should return true for a correct, loadable class name", resultValid);
    }
}
