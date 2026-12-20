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
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Mock the interpretation context – the method does not use it, but we need a non‑null instance.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        // Attributes are not used by the current implementation, but we provide a mock for completeness.
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        String expectedName = "mySequenceGenerator";

        // Act
        Model model = action.buildCurrentModel(mockContext, expectedName, mockAttributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel seqModel = (SequenceNumberGeneratorModel) model;
        assertEquals("The model's name should match the supplied name", expectedName, seqModel.getName());
    }
}
