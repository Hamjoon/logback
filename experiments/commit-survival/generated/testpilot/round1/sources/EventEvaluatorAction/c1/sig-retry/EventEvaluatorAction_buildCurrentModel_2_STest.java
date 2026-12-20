package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link EventEvaluatorAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}.
 */
public class EventEvaluatorAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Mock the SaxEventInterpretationContext – it is not used by the method under test
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock Attributes to return specific values for "class" and "name"
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyEvaluator";
        String expectedName = "myEvaluator";

        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // In Logback the evaluator name is taken from the "name" attribute, not from the method argument.
        Mockito.when(mockAttributes.getValue("name")).thenReturn(expectedName);

        // Act
        // The second argument (the element name) is ignored for the name – we can pass null.
        Model model = action.buildCurrentModel(mockContext, null, mockAttributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        // Verify that the name was set correctly (taken from the "name" attribute)
        assertEquals("The evaluator name should be set from the Attributes",
                expectedName, evaluatorModel.getName());

        // Verify that the class attribute was transferred to the model
        assertEquals("The evaluator class name should be taken from the Attributes",
                expectedClassName, evaluatorModel.getClassName());
    }
}
