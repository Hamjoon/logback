package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class BaseModelAction_body_3_STest {

    /**
     * A minimal concrete implementation of {@link BaseModelAction} that
     * creates a fresh {@link Model} instance in its constructor.  The
     * {@code begin} and {@code end} methods are no‑ops because they are not
     * relevant for the {@code body} method under test.
     */
    private static class TestBaseModelAction extends BaseModelAction {
        TestBaseModelAction() {
            this.model = new Model();
        }

        Model getModel() {
            return this.model;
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

        // Pre‑condition: the model should have no value yet.
        assertNull("Model value should be null before body() is invoked", action.getModel().getValue());

        // Act: invoke the method under test with a sample body string.
        String sampleBody = "sample body text";
        action.body(ec, sampleBody);

        // Assert: the model's value must now be the supplied body string.
        assertEquals("Model value should be set to the body string", sampleBody, action.getModel().getValue());
    }
}
