package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class EventEvaluatorAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the required collaborators
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // The attribute names used by EventEvaluatorAction
        final String CLASS_ATTR = "class";
        final String NAME_ATTR = "name";

        // Stub attribute values
        Mockito.when(mockAttributes.getValue(CLASS_ATTR)).thenReturn("com.example.MyEvaluator");
        Mockito.when(mockAttributes.getValue(NAME_ATTR)).thenReturn("myEval");

        // Act: invoke the protected method (accessible because test is in the same package)
        EventEvaluatorAction action = new EventEvaluatorAction();
        Model resultModel = action.buildCurrentModel(mockContext, "eventEvaluator", mockAttributes);

        // Assert: the result should be an EventEvaluatorModel with the expected properties
        assertNotNull("Model should not be null", resultModel);
        assertTrue("Model should be an instance of EventEvaluatorModel",
                resultModel instanceof EventEvaluatorModel);

        EventEvaluatorModel evaluatorModel = (EventEvaluatorModel) resultModel;
        assertThat(evaluatorModel.getClassName(), is("com.example.MyEvaluator"));
        assertThat(evaluatorModel.getName(), is("myEval"));
    }
}
