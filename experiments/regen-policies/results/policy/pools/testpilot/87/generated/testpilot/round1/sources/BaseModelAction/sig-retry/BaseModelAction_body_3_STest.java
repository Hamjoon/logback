package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_STest {

    /**
     * A minimal concrete implementation of {@link BaseModelAction} that allows us to
     * inject a mock {@link Model} instance.
     */
    private static class TestAction extends BaseModelAction {
        private final Model injectedModel;

        TestAction(Model model) {
            this.injectedModel = model;
        }

        @Override
        protected Model buildModel() {
            // Not used in this test, but must be provided.
            return injectedModel;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ec,
                                          String name,
                                          Attributes attributes) {
            // Return the injected mock model for the current element.
            return injectedModel;
        }

        @Override
        public void begin(SaxEventInterpretationContext ec,
                          String name,
                          Attributes attributes) throws ActionException {
            // Initialise the protected 'model' field using the superclass logic.
            super.begin(ec, name, attributes);
        }
    }

    @Test
    public void testBody() throws Exception {
        // Arrange
        Model mockModel = Mockito.mock(Model.class);
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        TestAction action = new TestAction(mockModel);

        // Simulate the normal lifecycle: begin() must be called so that the protected
        // 'model' field is populated before body() is invoked.
        action.begin(mockEc, "test", null);

        String bodyContent = "sample body text";

        // Act
        action.body(mockEc, bodyContent);

        // Assert
        // Verify that the model received the body text via setValue().
        Mockito.verify(mockModel, Mockito.times(1)).setValue(bodyContent);
    }
}
