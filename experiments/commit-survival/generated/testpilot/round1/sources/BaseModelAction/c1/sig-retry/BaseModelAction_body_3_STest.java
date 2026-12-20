package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_STest {

    /**
     * Concrete subclass of {@link BaseModelAction} that supplies a concrete {@link Model}
     * instance and implements the abstract {@code buildCurrentModel} method.
     */
    private static class TestAction extends BaseModelAction {

        private final Model testModel;

        TestAction(Model testModel) {
            this.testModel = testModel;
        }

        /**
         * Returns the {@link Model} instance that the test created.
         */
        @Override
        protected Model buildModel() {
            return testModel;
        }

        /**
         * The {@code BaseModelAction} class declares this method as abstract.
         * For the purpose of this test we simply return the same {@link Model}
         * instance that was supplied via the constructor.
         */
        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ec,
                                          String name,
                                          Attributes attributes) throws ActionException {
            // No special handling required for this test.
            return testModel;
        }
    }

    @Test
    public void testBody() throws ActionException {
        // Arrange: create a mock interpretation context and a concrete Model instance.
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        Model model = new Model();

        // Create the concrete action that will use the model we created.
        TestAction action = new TestAction(model);

        String bodyContent = "sample body text";

        // Act: invoke the method under test.
        action.body(mockEc, bodyContent);

        // Assert: the model should now contain the supplied body text.
        assertEquals("The model's value should be set to the body string passed to #body()",
                     bodyContent, model.getValue());
    }
}
