package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange: create the action and the collaborators
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The real SequenceNumberGeneratorAction expects a "class" attribute.
        // Provide a minimal, valid attribute set.
        Mockito.when(mockAttributes.getLength()).thenReturn(1);
        Mockito.when(mockAttributes.getValue("class"))
               .thenReturn("ch.qos.logback.core.util.SequenceNumberGenerator");

        // Act & Assert: correct element name should satisfy pre‑conditions
        boolean resultOk = action.validPreconditions(mockContext, "sequenceNumberGenerator", mockAttributes);
        assertTrue("validPreconditions should return true for the correct element name", resultOk);

        // Act & Assert: any other element name must fail the pre‑conditions
        boolean resultBad = action.validPreconditions(mockContext, "invalidElement", mockAttributes);
        assertFalse("validPreconditions should return false for an incorrect element name", resultBad);
    }
}
