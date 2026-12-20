package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookAction}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public contract inherited from {@link BaseModelAction} (begin, end).</li>
 *   <li>Protected overrides {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Typical usage, edge cases (missing attributes, null arguments) and
 *       expected exception handling.</li>
 * </ul>
 *
 * No external Logback classes are mocked – only pure test doubles for
 * {@link org.xml.sax.Attributes} and {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}
 * (the latter is a concrete class, therefore allowed to be mocked with Mockito).
 */
public class ShutdownHookActionTest {

    /** --------------------------------------------------------------------
     *  Helper subclass that exposes the protected methods of ShutdownHookAction
     *  for direct testing.
     * -------------------------------------------------------------------- */
    private static class ExposedShutdownHookAction extends ShutdownHookAction {
        public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /** --------------------------------------------------------------------
     *  Utility method – creates a minimal {@link SaxEventInterpretationContext}
     *  that can be used for the tests.  The {@code Context} argument is not
     *  needed for the behaviour under test, therefore {@code null} is passed.
     * -------------------------------------------------------------------- */
    private SaxEventInterpretationContext createInterpretationContext() {
        // SaxEventInterpreter is a concrete class; a Mockito mock is sufficient.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /** --------------------------------------------------------------------
     *  Test that {@code validPreconditions} always returns {@code true},
     *  irrespective of the supplied arguments (including {@code null}s).
     * -------------------------------------------------------------------- */
    @Test
    public void validPreconditions_alwaysTrue() {
        ExposedShutdownHookAction action = new ExposedShutdownHookAction();

        // Normal (non‑null) arguments
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Class");

        assertTrue(action.exposeValidPreconditions(ctx, "shutdownHook", attrs));

        // Edge case – null context, null name, empty attributes
        assertTrue(action.exposeValidPreconditions(null, null, new AttributesImpl()));
    }

    /** --------------------------------------------------------------------
     *  Verify that {@code buildCurrentModel} creates a {@link ShutdownHookModel}
     *  and stores the value of the {@code class} attribute (if present).
     * -------------------------------------------------------------------- */
    @Test
    public void buildCurrentModel_createsModelWithClassName() throws Exception {
        ExposedShutdownHookAction action = new ExposedShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes containing the CLASS_ATTRIBUTE
        String expectedClass = "com.example.MyShutdownHook";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClass);

        Model model = action.exposeBuildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull(model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        // The class name is stored in the underlying ComponentModel.
        // Use reflection because the getter is not part of the public API supplied.
        java.lang.reflect.Field classNameField = model.getClass().getSuperclass()
                .getDeclaredField("className");   // ComponentModel → private String className
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertEquals(expectedClass, actual);
    }

    /** --------------------------------------------------------------------
     *  When the {@code class} attribute is missing, the created model must have
     *  a {@code null} class name.
     * -------------------------------------------------------------------- */
    @Test
    public void buildCurrentModel_missingClassAttribute_resultsInNullClassName() throws Exception {
        ExposedShutdownHookAction action = new ExposedShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty attribute list – no CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();

        Model model = action.exposeBuildCurrentModel(ctx, "shutdownHook", attrs);
        assertNotNull(model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        java.lang.reflect.Field classNameField = model.getClass().getSuperclass()
                .getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);
        assertNull(actual);
    }

    /** --------------------------------------------------------------------
     *  Integration test for the public {@code begin} method inherited from
     *  {@link BaseModelAction}.  The contract (as defined by Logback) is that
     *  {@code begin} builds the model and pushes it onto the interpretation
     *  context stack.
     * -------------------------------------------------------------------- */
    @Test
    public void begin_pushesShutdownHookModelOntoStack() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare attributes with a class name
        String className = "org.example.HookImpl";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);

        // Call the public API
        action.begin(ctx, "shutdownHook", attrs);

        // The top of the model stack must be a ShutdownHookModel with the same class name
        Model top = ctx.peekModel();
        assertNotNull(top);
        assertThat(top, instanceOf(ShutdownHookModel.class));

        // Verify stored class name via reflection (same technique as above)
        try {
            java.lang.reflect.Field classNameField = top.getClass().getSuperclass()
                    .getDeclaredField("className");
            classNameField.setAccessible(true);
            Object actual = classNameField.get(top);
            assertEquals(className, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to reflect className field: " + e.getMessage());
        }
    }

    /** --------------------------------------------------------------------
     *  The {@code end} method must remove the model that was pushed by
     *  {@code begin}.  After a matching {@code begin}/{@code end} pair the
     *  model stack should be empty.
     * -------------------------------------------------------------------- */
    @Test
    public void end_popsModelFromStack() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Push a model via begin()
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.Class");
        action.begin(ctx, "shutdownHook", attrs);
        assertFalse("Stack must not be empty after begin()", ctx.isModelStackEmpty());

        // Now call end() – it should pop the model
        action.end(ctx, "shutdownHook");
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  Edge case – passing {@code null} as the interpretation context to
     *  {@code begin} must result in a {@link NullPointerException}.  This
     *  behaviour is defined by the parent class (it dereferences the context
     *  to push the model).
     * -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void begin_nullInterpretationContext_throwsNPE() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "any.Class");

        // Expect NPE because the context argument is null
        action.begin(null, "shutdownHook", attrs);
    }

    /** --------------------------------------------------------------------
     *  Edge case – {@code end} called without a preceding {@code begin}
     *  should throw an {@link ActionException} (the parent implementation
     *  validates the model stack before popping).
     * -------------------------------------------------------------------- */
    @Test(expected = ActionException.class)
    public void end_withoutBegin_throwsActionException() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Stack is empty – end() must complain
        action.end(ctx, "shutdownHook");
    }

    /** --------------------------------------------------------------------
     *  Verify that the {@code body} method (inherited from {@link Action})
     *  does not interfere with the model building – calling it with any
     *  text should be a no‑op and must not throw.
     * -------------------------------------------------------------------- */
    @Test
    public void body_isNoOpAndDoesNotThrow() throws ActionException {
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Any arbitrary body text – the default implementation simply returns.
        action.body(ctx, "some irrelevant body");
        // No exception means the test passes.
    }
}
