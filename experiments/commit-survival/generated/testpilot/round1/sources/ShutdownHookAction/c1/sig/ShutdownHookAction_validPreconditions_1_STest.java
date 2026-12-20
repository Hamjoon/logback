package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ShutdownHookAction_validPreconditions_1_STest {

    /**
     * Subclass that exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // Common test fixtures
        // --------------------------------------------------------------------
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Mock the SAX interpretation context hierarchy
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(saxCtx.getModelInterpretationContext()).thenReturn(mic);

        // Mock Attributes – the implementation does not inspect them, so a generic mock is fine
        Attributes attrs = Mockito.mock(Attributes.class);

        // --------------------------------------------------------------------
        // 1. Happy path – model is a ShutdownHookModel and name is null → true
        // --------------------------------------------------------------------
        Model shutdownHookModel = new ShutdownHookModel();
        Mockito.when(mic.getModel()).thenReturn(shutdownHookModel);
        assertTrue("validPreconditions should return true when model is ShutdownHookModel and name is null",
                action.callValidPreconditions(saxCtx, null, attrs));

        // --------------------------------------------------------------------
        // 2. Wrong model type – model is a generic Model → false
        // --------------------------------------------------------------------
        Model genericModel = Mockito.mock(Model.class);
        Mockito.when(mic.getModel()).thenReturn(genericModel);
        assertFalse("validPreconditions should return false when model is not a ShutdownHookModel",
                action.callValidPreconditions(saxCtx, null, attrs));

        // --------------------------------------------------------------------
        // 3. Non‑null name – even with correct model, a name attribute is illegal → false
        // --------------------------------------------------------------------
        Mockito.when(mic.getModel()).thenReturn(new ShutdownHookModel());
        assertFalse("validPreconditions should return false when a non‑null name is supplied",
                action.callValidPreconditions(saxCtx, "illegalName", attrs));
    }
}
