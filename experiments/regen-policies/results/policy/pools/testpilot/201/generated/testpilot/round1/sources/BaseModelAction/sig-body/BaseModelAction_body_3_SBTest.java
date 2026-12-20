package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link BaseModelAction#body(SaxEventInterpretationContext, String)}.
 */
public class BaseModelAction_body_3_SBTest {

    @Test
    public void testBody() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that an ActionException is thrown when currentModel is null
        // --------------------------------------------------------------------
        BaseModelAction actionWithNullModel = new BaseModelAction() {
            @Override
            public void begin(SaxEventInterpretationContext ec, String name,
                              Map<String, String> attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ec) throws ActionException {
                // no‑op
            }
        };

        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);

        try {
            actionWithNullModel.body(mockEc, "some text");
            fail("Expected ActionException because currentModel is null");
        } catch (ActionException e) {
            assertThat(e.getMessage(), Matchers.containsString("current model is null"));
        }

        // --------------------------------------------------------------------
        // 2. Verify that the body text is added to the current model when it is set
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Model<Object> mockModel = (Model<Object>) Mockito.mock(Model.class);

        BaseModelAction actionWithModel = new BaseModelAction() {
            {
                // Directly initialise the protected field defined in BaseModelAction
                this.currentModel = mockModel;
            }

            @Override
            public void begin(SaxEventInterpretationContext ec, String name,
                              Map<String, String> attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext ec) throws ActionException {
                // no‑op
            }
        };

        String bodyText = "hello world";
        actionWithModel.body(mockEc, bodyText);

        // Verify that addText was called exactly once with the supplied body string
        Mockito.verify(mockModel, Mockito.times(1)).addText(bodyText);
    }
}
