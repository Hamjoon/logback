package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_SBTest {

    @Test
    public void testBody() {
        // --------------------------------------------------------------------
        // 1. Verify that an ActionException is thrown when currentModel is null.
        // --------------------------------------------------------------------
        BaseModelAction actionWithNullModel = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
                // Not needed for this test – return null.
                return null;
            }
        };
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        try {
            actionWithNullModel.body(ec, "any text");
            fail("Expected ActionException because currentModel is null");
        } catch (ActionException e) {
            assertEquals("current model is null. Is <configuration> element missing?", e.getMessage());
        }

        // --------------------------------------------------------------------
        // 2. Verify that body adds the supplied text to the current model.
        // --------------------------------------------------------------------
        BaseModelAction actionWithModel = new BaseModelAction() {
            @Override
            protected Model buildCurrentModel(SaxEventInterpretationContext context,
                                              String name,
                                              Attributes attributes) {
                // Not needed for this test – return null.
                return null;
            }
        };
        Model mockModel = Mockito.mock(Model.class);

        // Inject the mock model into the private field `currentModel` via reflection.
        try {
            Field currentModelField = BaseModelAction.class.getDeclaredField("currentModel");
            currentModelField.setAccessible(true);
            currentModelField.set(actionWithModel, mockModel);
        } catch (ReflectiveOperationException roe) {
            throw new RuntimeException("Failed to inject mock model", roe);
        }

        // Call body – it should delegate to Model.addText(...)
        try {
            actionWithModel.body(ec, "hello world");
        } catch (ActionException e) {
            fail("Did not expect ActionException when currentModel is set");
        }

        // Verify that the model received the correct text.
        Mockito.verify(mockModel).addText("hello world");
    }
}
