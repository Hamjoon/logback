package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class EventEvaluatorAction_buildCurrentModel_2_STest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel} method
     * accessible for the test.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String elementName,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, elementName, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // ----- arrange -------------------------------------------------------
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // attribute "name" is mandatory for an EventEvaluatorModel
        Mockito.when(attrs.getValue("name")).thenReturn("myEvaluator");
        // optional "class" attribute
        Mockito.when(attrs.getValue("class")).thenReturn("com.example.MyEvaluator");

        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        // ----- act -----------------------------------------------------------
        Model model = action.invokeBuildCurrentModel(ctx, "evaluator", attrs);

        // ----- assert ---------------------------------------------------------
        assertTrue("Returned model should be an EventEvaluatorModel", model instanceof EventEvaluatorModel);
        EventEvaluatorModel evModel = (EventEvaluatorModel) model;

        // the name attribute must be transferred to the model
        assertEquals("myEvaluator", evModel.getName());

        // the optional class attribute must be transferred as well
        assertEquals("com.example.MyEvaluator", evModel.getClassName());

        // verify that no other interactions are required
        Mockito.verify(attrs).getValue("name");
        Mockito.verify(attrs).getValue("class");
        Mockito.verifyNoMoreInteractions(attrs);
    }
}
