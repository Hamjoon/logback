package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_STest {

    @Test
    public void testBuildCurrentModel() {
        // Mock the SaxEventInterpretationContext – it is not used by the method under test
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to supply expected attribute values
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myGenerator");
        Mockito.when(attrs.getValue("resetOnStart")).thenReturn("true");

        // Create the action instance
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Invoke the protected method (accessible because the test class is in the same package)
        Model model = action.buildCurrentModel(ctx, "sequenceNumberGenerator", attrs);

        // Verify that the returned model is of the correct type
        assertTrue("Model should be a SequenceNumberGeneratorModel", model instanceof SequenceNumberGeneratorModel);
        SequenceNumberGeneratorModel seqModel = (SequenceNumberGeneratorModel) model;

        // Verify that the attributes have been transferred correctly to the model
        assertEquals("myGenerator", seqModel.getName());
        assertTrue("resetOnStart should be true when attribute value is \"true\"", seqModel.isResetOnStart());
    }
}
