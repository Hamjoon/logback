package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext seic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1) Correct element name and no model set -> should be true
        // -----------------------------------------------------------------
        Mockito.when(seic.getModel()).thenReturn(null);
        boolean okWhenNoModel = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertTrue("validPreconditions should return true when name is correct and no model is present", okWhenNoModel);

        // -----------------------------------------------------------------
        // 2) Incorrect element name -> should be false and an error reported
        // -----------------------------------------------------------------
        boolean notOkWrongName = action.validPreconditions(seic, "wrongElement", attrs);
        assertFalse("validPreconditions should return false for an unexpected element name", notOkWrongName);
        Mockito.verify(seic).addError(Mockito.anyString());

        // Reset mock to clear previous interactions
        Mockito.reset(seic);
        Mockito.when(seic.getModel()).thenReturn(null); // keep name correct for next check

        // -----------------------------------------------------------------
        // 3) Correct name but a model is already present -> should be false
        // -----------------------------------------------------------------
        Model existingModel = new SequenceNumberGeneratorModel();
        Mockito.when(seic.getModel()).thenReturn(existingModel);
        boolean notOkModelExists = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertFalse("validPreconditions should return false when a model is already set", notOkModelExists);
        Mockito.verify(seic).addError(Mockito.anyString());
    }
}
