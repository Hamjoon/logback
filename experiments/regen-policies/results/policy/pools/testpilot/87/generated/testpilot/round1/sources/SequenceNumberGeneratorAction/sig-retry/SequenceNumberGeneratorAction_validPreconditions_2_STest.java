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
        // Use a real instance wrapped in a Mockito spy so we can verify interactions
        SaxEventInterpretationContext seic = Mockito.spy(new SaxEventInterpretationContext());
        Attributes attrs = Mockito.mock(Attributes.class);

        // -----------------------------------------------------------------
        // 1) Correct element name and no model set -> should be true
        // -----------------------------------------------------------------
        seic.setModel(null); // no model present
        boolean okWhenNoModel = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertTrue("validPreconditions should return true when name is correct and no model is present",
                okWhenNoModel);
        // No error should have been added
        Mockito.verify(seic, Mockito.never()).addError(Mockito.anyString());

        // -----------------------------------------------------------------
        // 2) Incorrect element name -> should be false and an error reported
        // -----------------------------------------------------------------
        // keep the model state (still null)
        boolean notOkWrongName = action.validPreconditions(seic, "wrongElement", attrs);
        assertFalse("validPreconditions should return false for an unexpected element name",
                notOkWrongName);
        Mockito.verify(seic, Mockito.times(1)).addError(Mockito.anyString());

        // Reset interactions before the next scenario
        Mockito.reset(seic);
        // Re‑spy the same instance to keep the underlying object intact
        seic = Mockito.spy(seic);

        // -----------------------------------------------------------------
        // 3) Correct name but a model is already present -> should be false
        // -----------------------------------------------------------------
        Model existingModel = new SequenceNumberGeneratorModel();
        seic.setModel(existingModel); // a model is already set
        boolean notOkModelExists = action.validPreconditions(seic, "sequenceNumberGenerator", attrs);
        assertFalse("validPreconditions should return false when a model is already set",
                notOkModelExists);
        Mockito.verify(seic, Mockito.times(1)).addError(Mockito.anyString());
    }
}
