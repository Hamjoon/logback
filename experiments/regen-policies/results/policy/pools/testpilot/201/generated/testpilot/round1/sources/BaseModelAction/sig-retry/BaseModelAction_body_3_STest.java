package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Map;

import static org.junit.Assert.*;

public class BaseModelAction_body_3_STest {

    /**
     * Minimal concrete implementation of {@link BaseModelAction} required for the test.
     * <p>
     * The abstract {@code buildCurrentModel} method is implemented to return a
     * pre‑created {@link Model} instance that the test can inspect.  The {@code begin}
     * and {@code end} methods are no‑ops because they are irrelevant for the
     * {@code body} method under test.
     * </p>
     */
    private static class TestBaseModelAction extends BaseModelAction {

        private final Model model = new Model();

        Model getModel() {
            return model;
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ec,
                                          String name,
                                          Attributes attributes) {
            // For this test we simply return the pre‑created model.
            return model;
        }

        @Override
        public void begin(SaxEventInterpretationContext ec,
                          String name,
                          Map<String, String> attributes) throws ActionException {
            // no‑op for this test
        }

        @Override
        public void end(SaxEventInterpretationContext ec) throws ActionException {
            // no‑op for this test
        }
    }

    @Test
    public void testBody() throws ActionException {
        // Arrange: mock the interpretation context and create the action instance.
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        TestBaseModelAction action = new TestBaseModelAction();

        // Pre‑condition: the model should have no object yet.
        assertNull("Model object should be null before body() is invoked",
                action.getModel().getObject());

        // Act: invoke the method under test with a sample body string.
        String sampleBody = "sample body text";
        action.body(ec, sampleBody);

        // Assert: the model's object must now be the supplied body string.
        assertEquals("Model object should be set to the body string",
                sampleBody, action.getModel().getObject());
    }
}
