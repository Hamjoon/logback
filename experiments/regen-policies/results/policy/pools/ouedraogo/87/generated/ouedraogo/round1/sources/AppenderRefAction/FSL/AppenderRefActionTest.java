package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link AppenderRefAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>pre‑condition validation (presence / absence of the {@code ref} attribute)</li>
 *   <li>model creation (the {@link AppenderRefModel} receives the correct ref value)</li>
 *   <li>the interaction of {@code begin(..)} with the {@link SaxEventInterpretationContext}
 *       model stack for both valid and invalid pre‑conditions.</li>
 * </ul>
 *
 * A small concrete subclass is used to expose the protected methods of
 * {@link AppenderRefAction} so that they can be called directly from the test
 * code.
 */
public class AppenderRefActionTest {

    /**
     * Concrete subclass that simply delegates to the protected methods of
     * {@link AppenderRefAction}.  This allows the test code to invoke those
     * methods without using reflection.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext intercon,
                                          String name,
                                          Attributes attributes) {
            return super.validPreconditions(intercon, name, attributes);
        }

        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String name,
                                       Attributes attributes) {
            return super.buildCurrentModel(interpretationContext, name, attributes);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The constructor allows {@code null} for both the {@link ch.qos.logback.core.Context}
     * and the {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
     * because the code under test does not touch those collaborators.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Creates a mock {@link Attributes} that returns the supplied {@code refValue}
     * for the {@code ref} attribute defined in {@link JoranConstants#REF_ATTRIBUTE}.
     */
    private Attributes mockAttributes(String refValue) {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(JoranConstants.REF_ATTRIBUTE)).thenReturn(refValue);
        return attrs;
    }

    // ----------------------------------------------------------------------
    //  Tests for validPreconditions(...)
    // ----------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsTrueWhenRefAttributeIsPresent() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = mockAttributes("myAppender");

        boolean result = action.validPreconditions(ctx, "appender-ref", attrs);
        assertTrue("Pre‑conditions should be valid when a non‑null ref attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefAttributeIsMissing() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // mockAttributes(null) simulates a missing or empty ref attribute
        Attributes attrs = mockAttributes(null);

        boolean result = action.validPreconditions(ctx, "appender-ref", attrs);
        assertFalse("Pre‑conditions should be invalid when the ref attribute is missing", result);
    }

    // ----------------------------------------------------------------------
    //  Tests for buildCurrentModel(...)
    // ----------------------------------------------------------------------

    @Test
    public void buildCurrentModel_createsAppenderRefModelWithCorrectRef() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = mockAttributes("fileAppender");

        Model model = action.buildCurrentModel(ctx, "appender-ref", attrs);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of AppenderRefModel", model instanceof AppenderRefModel);

        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("AppenderRefModel must contain the ref supplied via the attribute",
                     "fileAppender", arm.getRef());
    }

    @Test
    public void buildCurrentModel_handlesNullRefGracefully() {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = mockAttributes(null);

        Model model = action.buildCurrentModel(ctx, "appender-ref", attrs);
        assertNotNull("Model should still be created even when ref is null", model);
        assertTrue(model instanceof AppenderRefModel);

        AppenderRefModel arm = (AppenderRefModel) model;
        assertNull("When the ref attribute is missing, getRef() should return null", arm.getRef());
    }

    // ----------------------------------------------------------------------
    //  Integration style tests exercising begin(...)
    // ----------------------------------------------------------------------

    @Test
    public void begin_pushesModelOntoStackWhenPreconditionsAreSatisfied() throws Exception {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = mockAttributes("consoleAppender");

        // Pre‑condition must be true, otherwise BaseModelAction.begin would abort.
        assertTrue(action.validPreconditions(ctx, "appender-ref", attrs));

        // Execute the action's begin method – this should push a model onto the stack.
        action.begin(ctx, "appender-ref", attrs);

        // Verify that a model is now on the stack.
        assertFalse("Model stack must not be empty after a successful begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top of the stack must be a model", top);
        assertTrue("Top of the stack must be an AppenderRefModel", top instanceof AppenderRefModel);
        assertEquals("The ref stored in the model must match the attribute value",
                     "consoleAppender", ((AppenderRefModel) top).getRef());
    }

    @Test
    public void begin_doesNotPushModelWhenPreconditionsFail() throws Exception {
        TestableAppenderRefAction action = new TestableAppenderRefAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = mockAttributes(null); // missing ref attribute -> invalid

        // Ensure the pre‑condition is indeed false.
        assertFalse(action.validPreconditions(ctx, "appender-ref", attrs));

        // Invoke begin – the implementation in BaseModelAction should skip model creation.
        action.begin(ctx, "appender-ref", attrs);

        // The model stack must remain empty.
        assertTrue("Model stack must stay empty when pre‑conditions are not satisfied", ctx.isModelStackEmpty());
    }
}
