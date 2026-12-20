package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Mock the interpretation context – it is not used inside the method,
        // but the signature requires it.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return expected values for class and name.
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClass = "com.example.MyEvaluator";
        String expectedName = "myEval";

        Mockito.when(attrs.getValue(EventEvaluatorAction.CLASS_ATTRIBUTE)).thenReturn(expectedClass);
        Mockito.when(attrs.getValue(EventEvaluatorAction.NAME_ATTRIBUTE)).thenReturn(expectedName);

        // Act
        Model model = action.buildCurrentModel(ctx, "ignoredElementName", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel", model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertThat(eem.getClassName(), is(expectedClass));
        assertThat(eem.getName(), is(expectedName));
    }
}
