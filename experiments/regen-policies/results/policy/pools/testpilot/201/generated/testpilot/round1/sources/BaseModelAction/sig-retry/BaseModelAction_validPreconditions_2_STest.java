package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_STest {

    /**
     * Tests {@link BaseModelAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * The method should return {@code false} when the {@code model} field is {@code null}
     * and {@code true} when a non‑null model is present.
     */
    @Test
    public void testValidPreconditions() {
        // Mock the context and attributes – they are not used by the implementation
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // --------------------------------------------------------------------
        // Scenario 1: model is null → validPreconditions must return false
        // --------------------------------------------------------------------
        TestAction actionWithNullModel = new TestAction(null);
        boolean resultWhenModelIsNull = actionWithNullModel.callValidPreconditions(ctx, "anyElement", attrs);
        assertFalse("validPreconditions should return false when model is null", resultWhenModelIsNull);

        // --------------------------------------------------------------------
        // Scenario 2: model is non‑null → validPreconditions must return true
        // --------------------------------------------------------------------
        Model mockModel = Mockito.mock(Model.class);
        TestAction actionWithModel = new TestAction(mockModel);
        boolean resultWhenModelIsPresent = actionWithModel.callValidPreconditions(ctx, "anyElement", attrs);
        assertTrue("validPreconditions should return true when model is present", resultWhenModelIsPresent);
    }

    /**
     * Simple concrete subclass that exposes the protected {@code validPreconditions}
     * method for testing and provides a no‑op implementation of the abstract
     * {@code buildCurrentModel} method required by {@link BaseModelAction}.
     */
    private static class TestAction extends BaseModelAction {
        TestAction(Model model) {
            this.model = model; // 'model' is protected in BaseModelAction
        }

        @Override
        protected void buildCurrentModel(SaxEventInterpretationContext context,
                                         String name,
                                         Attributes attributes) {
            // No‑op: the test does not need to build a model.
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }
}
