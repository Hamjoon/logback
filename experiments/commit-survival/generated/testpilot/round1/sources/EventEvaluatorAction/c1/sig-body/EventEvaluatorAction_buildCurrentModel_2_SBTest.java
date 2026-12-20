package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method as public
     * so that it can be invoked from the test.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyEvaluator";
        String expectedName = "myEvaluator";

        // The EventEvaluatorAction expects attribute names "class" and "name".
        Mockito.when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        Mockito.when(mockAttributes.getValue("name")).thenReturn(expectedName);

        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        // Act
        Model result = action.invokeBuildCurrentModel(mockContext, "ignored", mockAttributes);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertTrue("Resulting model should be an EventEvaluatorModel",
                result instanceof EventEvaluatorModel);

        EventEvaluatorModel eem = (EventEvaluatorModel) result;
        assertThat(eem.getClassName(), is(expectedClassName));
        assertThat(eem.getName(), is(expectedName));
    }
}
