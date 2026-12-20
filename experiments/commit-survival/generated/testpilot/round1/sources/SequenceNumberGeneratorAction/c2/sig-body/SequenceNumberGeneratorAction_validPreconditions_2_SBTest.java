package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Case 1: a valid 'class' attribute (a loadable class name)
        Mockito.when(attrs.getValue("class")).thenReturn("java.lang.String");
        boolean resultValid = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertTrue("validPreconditions should return true when a loadable class attribute is supplied", resultValid);

        // Case 2: missing 'class' attribute – validator should mark the pre‑condition as invalid
        Mockito.when(attrs.getValue("class")).thenReturn(null);
        boolean resultInvalid = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertFalse("validPreconditions should return false when the required class attribute is missing", resultInvalid);
    }
}
