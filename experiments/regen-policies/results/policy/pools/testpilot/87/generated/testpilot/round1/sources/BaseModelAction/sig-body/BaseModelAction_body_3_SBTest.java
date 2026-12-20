package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_SBTest {

    @Test
    public void testBody() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete instance of the abstract BaseModelAction
        // --------------------------------------------------------------------
        BaseModelAction action = new BaseModelAction() {
            // The abstract methods of BaseModelAction are not used by body(),
            // but we must provide implementations to make the class concrete.
            @Override
            public void begin(SaxEventInterpretationContext ec, String name,
                              org.xml.sax.Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ec) throws ActionException {
                // no‑op
            }

            @Override
            protected Model buildModel() {
                // not used in this test
                return null;
            }
        };

        // Mock the interpretation context – its behaviour is irrelevant for body()
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // --------------------------------------------------------------------
        // Scenario 1 – currentModel is set: body() should delegate to Model.addText()
        // --------------------------------------------------------------------
        Model mockModel = Mockito.mock(Model.class);

        // Use reflection to inject the mock into the private/protected field
        Field currentModelField = BaseModelAction.class.getDeclaredField("currentModel");
        currentModelField.setAccessible(true);
        currentModelField.set(action, mockModel);

        // Call the method under test
        action.body(ec, "sample text");

        // Verify that the model received the text
        Mockito.verify(mockModel).addText("sample text");

        // --------------------------------------------------------------------
        // Scenario 2 – currentModel is null: body() must throw ActionException
        // --------------------------------------------------------------------
        currentModelField.set(action, null);

        try {
            action.body(ec, "should fail");
            fail("Expected ActionException because currentModel is null");
        } catch (ActionException e) {
            assertEquals("current model is null. Is <configuration> element missing?", e.getMessage());
        }
    }
}
