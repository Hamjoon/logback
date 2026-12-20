package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ShutdownHookAction_buildCurrentModel_2_SBTest {

    @Test
    public void testBuildCurrentModel() {
        // ----- scenario 1: class attribute present -----
        Attributes attrs = Mockito.mock(Attributes.class);
        String expectedClassName = "com.example.MyShutdownHook";
        Mockito.when(attrs.getValue(ShutdownHookAction.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        TestableShutdownHookAction action = new TestableShutdownHookAction();

        Model model = action.callBuildCurrentModel(ctx, "shutdownHook", attrs);
        assertTrue("Model should be a ShutdownHookModel", model instanceof ShutdownHookModel);
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals("Class name should be set from attribute", expectedClassName, shutdownHookModel.getClassName());

        // ----- scenario 2: class attribute missing (null) -----
        Attributes attrsNull = Mockito.mock(Attributes.class);
        Mockito.when(attrsNull.getValue(ShutdownHookAction.CLASS_ATTRIBUTE)).thenReturn(null);

        Model modelNull = action.callBuildCurrentModel(ctx, "shutdownHook", attrsNull);
        assertTrue("Model should still be a ShutdownHookModel when attribute is missing", modelNull instanceof ShutdownHookModel);
        ShutdownHookModel shutdownHookModelNull = (ShutdownHookModel) modelNull;
        assertNull("Class name should be null when attribute is missing", shutdownHookModelNull.getClassName());
    }

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ic,
                                           String name,
                                           Attributes attributes) {
            return super.buildCurrentModel(ic, name, attributes);
        }

        // The abstract methods from ActionBase need concrete implementations for the subclass.
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) {
            // No‑op for this test.
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) {
            // No‑op for this test.
        }
    }
}
