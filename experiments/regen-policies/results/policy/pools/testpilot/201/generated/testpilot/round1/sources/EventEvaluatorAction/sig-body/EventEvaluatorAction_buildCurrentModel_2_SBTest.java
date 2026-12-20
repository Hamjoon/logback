package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class EventEvaluatorAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        EventEvaluatorAction action = new EventEvaluatorAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        String expectedClassName = "com.example.MyEvaluator";
        String expectedName = "myEval";

        // The attribute names used by EventEvaluatorAction are "class" and "name"
        Mockito.when(attrs.getValue("class")).thenReturn(expectedClassName);
        Mockito.when(attrs.getValue("name")).thenReturn(expectedName);

        // Act
        Model model = action.buildCurrentModel(ctx, "eventEvaluator", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of EventEvaluatorModel", model instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) model;
        assertEquals("Class name should be set from attribute", expectedClassName, eem.getClassName());
        assertEquals("Name should be set from attribute", expectedName, eem.getName());
    }
}
