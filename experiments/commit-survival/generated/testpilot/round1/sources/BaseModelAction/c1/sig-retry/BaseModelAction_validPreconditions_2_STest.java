package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code validPreconditions} method of {@link BaseModelAction}.
 * <p>
 * The method should return {@code true} when a non‑null {@link Model} object is
 * present on the {@link SaxEventInterpretationContext} stack and {@code false}
 * when the stack top is {@code null}. Both cases are exercised in a single test
 * method as required.
 * </p>
 */
public class BaseModelAction_validPreconditions_2_STest {

    /**
     * Helper subclass that makes the protected {@code validPreconditions}
     * method accessible for testing and provides a concrete implementation of
     * the abstract {@code buildCurrentModel} method.
     */
    private static class TestableBaseModelAction extends BaseModelAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        @Override
        protected Model buildCurrentModel(SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) {
            // Not needed for this test
            return null;
        }
    }

    /**
     * Minimal concrete subclass of {@link SaxEventInterpretationContext}
     * that simply forwards to the protected {@code peekObject()} implementation
     * of the superclass.  This allows us to use a real stack implementation
     * without relying on a non‑public method.
     */
    private static class TestInterpretationContext extends SaxEventInterpretationContext {
        TestInterpretationContext() {
            // Both arguments can be {@code null} for the purpose of this test.
            super(null, null);
        }

        /** Exposes the protected {@code peekObject()} for potential debugging. */
        @Override
        public Object peekObject() {
            return super.peekObject();
        }
    }

    @Test
    public void testValidPreconditions() {
        TestableBaseModelAction action = new TestableBaseModelAction();

        // -------------------------------------------------
        // Scenario 1: a Model object is on the context stack
        // -------------------------------------------------
        TestInterpretationContext ctxWithModel = new TestInterpretationContext();
        Model mockModel = Mockito.mock(Model.class);
        ctxWithModel.pushObject(mockModel);               // place Model on the stack
        Attributes attrs = Mockito.mock(Attributes.class);

        boolean resultWithModel = action.callValidPreconditions(
                ctxWithModel, "someElement", attrs);
        assertTrue("validPreconditions should return true when a Model is present",
                resultWithModel);

        // -------------------------------------------------
        // Scenario 2: no Model object on the context stack
        // -------------------------------------------------
        TestInterpretationContext ctxWithoutModel = new TestInterpretationContext();
        // (stack is empty)

        boolean resultWithoutModel = action.callValidPreconditions(
                ctxWithoutModel, "someElement", attrs);
        assertFalse("validPreconditions should return false when no Model is present",
                resultWithoutModel);
    }
}
