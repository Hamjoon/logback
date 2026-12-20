package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_STest {

    /**
     * Concrete subclass of {@link BaseModelAction} that exposes the protected {@code model}
     * field for verification.
     */
    private static class TestAction extends BaseModelAction {
        @Override
        protected Model buildModel() {
            // The actual model instance is created by the test itself, so we just return null here.
            // The test will assign a concrete Model to the protected {@code model} field directly.
            return null;
        }
    }

    @Test
    public void testBody() throws ActionException {
        // Arrange: create a mock interpretation context and a concrete Model instance.
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        Model model = new Model();

        // Create the concrete action and inject the model.
        TestAction action = new TestAction();
        // The {@code model} field in BaseModelAction is protected, so we can set it directly.
        action.model = model;

        String bodyContent = "sample body text";

        // Act: invoke the method under test.
        action.body(mockEc, bodyContent);

        // Assert: the model should now contain the supplied body text.
        assertEquals("The model's value should be set to the body string passed to #body()", 
                     bodyContent, model.getValue());
    }
}
