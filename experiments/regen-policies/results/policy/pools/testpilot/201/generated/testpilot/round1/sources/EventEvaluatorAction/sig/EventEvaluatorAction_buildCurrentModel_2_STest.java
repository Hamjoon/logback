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
 * Tests the protected {@code buildCurrentModel} method of {@link EventEvaluatorAction}.
 * The method is package‑protected (protected) so it can be invoked directly from this test
 * class because the test resides in the same package.
 */
public class EventEvaluatorAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange ------------------------------------------------------------
        // Mock the SaxEventInterpretationContext – the method does not use it,
        // but a non‑null instance is required by the signature.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes object to return a specific class name when queried.
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("class")).thenReturn("ch.qos.logback.core.boolex.EventEvaluatorBase");

        // The name that will be passed to the method.
        String evaluatorName = "myEvaluator";

        // Create the action under test.
        EventEvaluatorAction action = new EventEvaluatorAction();

        // Act ----------------------------------------------------------------
        Model model = action.buildCurrentModel(ctx, evaluatorName, attrs);

        // Assert -------------------------------------------------------------
        // The returned model must be an EventEvaluatorModel.
        assertTrue("Returned model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);
        EventEvaluatorModel evModel = (EventEvaluatorModel) model;

        // The name supplied to the method must be stored in the model.
        assertEquals("Model name should match the supplied name", evaluatorName, evModel.getName());

        // The class attribute supplied via Attributes must be stored.
        assertEquals("Model class should match the attribute value",
                "ch.qos.logback.core.boolex.EventEvaluatorBase", evModel.getClassName());

        // Additionally, verify that no other unexpected interactions occurred.
        Mockito.verify(attrs).getValue("class");
        Mockito.verifyNoMoreInteractions(attrs);
        Mockito.verifyNoInteractions(ctx);
    }
}
