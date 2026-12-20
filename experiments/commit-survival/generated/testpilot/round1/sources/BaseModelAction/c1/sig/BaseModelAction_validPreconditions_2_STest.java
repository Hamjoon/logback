package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_STest {

    /**
     * Tests the protected {@code validPreconditions} method of {@link BaseModelAction}.
     * <p>
     * The method should return {@code true} when a non‑null {@link Model} object is
     * present on the {@link SaxEventInterpretationContext} stack and {@code false}
     * when the stack top is {@code null}. Both cases are exercised in a single test
     * method as required.
     * </p>
     */
    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Helper subclass that makes the protected method accessible for testing
        // --------------------------------------------------------------------
        class TestableBaseModelAction extends BaseModelAction {
            boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                            String name,
                                            Attributes attrs) {
                return super.validPreconditions(ctx, name, attrs);
            }
        }

        TestableBaseModelAction action = new TestableBaseModelAction();

        // -------------------------------------------------
        // Scenario 1: a Model object is on the context stack
        // -------------------------------------------------
        SaxEventInterpretationContext ctxWithModel = Mockito.mock(SaxEventInterpretationContext.class);
        Model mockModel = Mockito.mock(Model.class);
        Mockito.when(ctxWithModel.peekObject()).thenReturn(mockModel);
        Attributes attrs = Mockito.mock(Attributes.class);

        boolean resultWithModel = action.callValidPreconditions(ctxWithModel, "someElement", attrs);
        assertTrue("validPreconditions should return true when a Model is present", resultWithModel);

        // -------------------------------------------------
        // Scenario 2: no Model object on the context stack
        // -------------------------------------------------
        SaxEventInterpretationContext ctxWithoutModel = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxWithoutModel.peekObject()).thenReturn(null);

        boolean resultWithoutModel = action.callValidPreconditions(ctxWithoutModel, "someElement", attrs);
        assertFalse("validPreconditions should return false when no Model is present", resultWithoutModel);
    }
}
