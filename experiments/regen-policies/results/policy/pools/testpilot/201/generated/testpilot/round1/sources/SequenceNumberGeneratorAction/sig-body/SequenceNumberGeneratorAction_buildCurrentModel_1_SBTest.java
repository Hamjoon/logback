package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_buildCurrentModel_1_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();

        // Mock the Attributes to return a specific class name for the "class" attribute
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MySequenceGenerator";
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);

        // The interpretation context is not used by the method, so a mock (or null) is fine
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Act
        Model model = action.buildCurrentModel(ctx, "someName", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a SequenceNumberGeneratorModel",
                model instanceof SequenceNumberGeneratorModel);

        SequenceNumberGeneratorModel sngModel = (SequenceNumberGeneratorModel) model;
        assertEquals("Class name should be set from the attribute",
                expectedClassName, sngModel.getClassName());
    }
}
