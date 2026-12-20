package ch.qos.logback.core.joran.action;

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
 *
 * The original test failed because {@code EventEvaluatorAction#buildCurrentModel}
 * obtains the evaluator name from the {@code "name"} attribute rather than from the
 * method argument.  The test now supplies that attribute and verifies the additional
 * interaction.
 */
public class EventEvaluatorAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // ------------------------------------------------------------ Arrange
        // The context is not used by the method, but a non‑null instance is required.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the Attributes to return the expected values.
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClass = "ch.qos.logback.core.boolex.EventEvaluatorBase";
        String evaluatorName = "myEvaluator";

        Mockito.when(attrs.getValue("class")).thenReturn(expectedClass);
        // The implementation reads the name from the "name" attribute.
        Mockito.when(attrs.getValue("name")).thenReturn(evaluatorName);

        // -------------------------------------------------------------- Act
        EventEvaluatorAction action = new EventEvaluatorAction();
        Model model = action.buildCurrentModel(ctx, evaluatorName, attrs);

        // ----------------------------------------------------------- Assert
        // The returned model must be an EventEvaluatorModel.
        assertTrue("Returned model should be an instance of EventEvaluatorModel",
                model instanceof EventEvaluatorModel);
        EventEvaluatorModel evModel = (EventEvaluatorModel) model;

        // The name supplied via the "name" attribute must be stored.
        assertEquals("Model name should match the supplied name", evaluatorName, evModel.getName());

        // The class attribute supplied via Attributes must be stored.
        assertEquals("Model class should match the attribute value",
                expectedClass, evModel.getClassName());

        // Verify interactions with the mock.
        Mockito.verify(attrs).getValue("class");
        Mockito.verify(attrs).getValue("name");
        Mockito.verifyNoMoreInteractions(attrs);
        Mockito.verifyNoInteractions(ctx);
    }
}
