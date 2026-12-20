package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class BaseModelAction_body_3_SBTest {

    @Test
    public void testBody() throws Exception {
        // Create a concrete instance of the abstract BaseModelAction
        BaseModelAction action = new BaseModelAction() {
            // Provide a minimal implementation of the abstract method.
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext ec,
                                              String elementName,
                                              Attributes attributes) {
                // This test does not rely on the returned model, so we can return null.
                return null;
            }
        };

        // Mock the interpretation context – it is not used by the method under test
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);

        /* -------------------------------------------------
         * 1. Verify that an ActionException is thrown when
         *    currentModel is null.
         * ------------------------------------------------- */
        try {
            action.body(mockEc, "some text");
            fail("Expected ActionException because currentModel is null");
        } catch (ActionException e) {
            assertEquals("current model is null. Is <configuration> element missing?", e.getMessage());
        }

        /* -------------------------------------------------
         * 2. Verify that the body text is added to the model
         *    when currentModel is present.
         * ------------------------------------------------- */
        Model mockModel = Mockito.mock(Model.class);

        // Inject the mock model into the private/protected field `currentModel`
        Field currentModelField = BaseModelAction.class.getDeclaredField("currentModel");
        currentModelField.setAccessible(true);
        currentModelField.set(action, mockModel);

        // Call body with a sample string
        String sampleBody = "sample body text";
        action.body(mockEc, sampleBody);

        // Verify that addText was called exactly once with the supplied body
        Mockito.verify(mockModel, Mockito.times(1)).addText(sampleBody);
    }
}
