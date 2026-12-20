package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import org.xml.sax.Attributes;

/**
 * Tests the {@code body} method of {@link BaseModelAction}.
 */
public class BaseModelAction_body_3_STest {

    @Test
    public void testBody() throws ActionException {
        // Arrange: create a real Model and push it onto a real interpretation context
        Model model = new Model();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext();
        ec.pushObject(model);

        // Use an anonymous concrete subclass of BaseModelAction.
        // The abstract {@code buildCurrentModel} method is not needed for this test,
        // so we provide a trivial implementation.
        BaseModelAction action = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ec,
                                              String name,
                                              Attributes attributes) {
                // Not used in this test
                return null;
            }
        };

        // Act: invoke the method under test
        String bodyText = "sample body text";
        action.body(ec, bodyText);

        // Assert: the model should now contain the supplied body text
        assertEquals("The model's value must be set to the supplied body string",
                     bodyText, model.getValue());
    }
}
