package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

        // Mock Attributes to return a specific class name when queried for "class"
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyEvaluator";
        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);

        String expectedName = "myEvaluator";

        // Act
        Model model = action.buildCurrentModel(mockContext, expectedName, mockAttributes);

        // Assert
        assertNotNull("The returned model should not be null", model);
        assertTrue("The model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) model;

        // Verify that the name was set correctly
        assertEquals("The evaluator name should be set from the method argument",
                expectedName, evaluatorModel.getName());

        // Verify that the class attribute was transferred to the model
        assertEquals("The evaluator class name should be taken from the Attributes",
                expectedClassName, evaluatorModel.getClassName());
    }
}
