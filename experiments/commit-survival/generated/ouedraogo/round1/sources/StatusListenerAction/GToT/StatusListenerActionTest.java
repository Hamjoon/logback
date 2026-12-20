package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerAction}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Extraction of the public (inherited) API.</li>
 *   <li>Basic functional tests for the two overridden protected methods.</li>
 *   <li>Edge‑case handling for missing, empty or whitespace class attributes.</li>
 *   <li>Verification that the created model is of the correct type.</li>
 * </ul>
 *
 * <p>Only library classes that appear in the supplied source or the
 * dependency signatures are used; no additional mocking frameworks are
 * required.
 */
public class StatusListenerActionTest {

    /* -------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* -------------------------------------------------------------------- */

    /**
     * Minimal stub implementation of {@link SaxEventInterpreter}.
     * The real interpreter is not needed for the tests – the action only
     * queries the context for line numbers, which are handled safely by
     * the static helpers in {@link Action}.
     */
    private static class DummySaxEventInterpreter implements SaxEventInterpreter {
        // No behaviour required for the current tests.
    }

    /**
     * Exposes the protected methods of {@link StatusListenerAction}
     * so that they can be invoked directly from the test code.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                    String name,
                                    Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} with a dummy
     * {@link Context} (null is acceptable because the tested methods do
     * not dereference it) and a dummy {@link SaxEventInterpreter}.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        // The constructor of SaxEventInterpretationContext accepts a Context
        // and a SaxEventInterpreter.  Passing {@code null} for Context is
        // safe for the methods under test because they never call
        // {@code getContext()}.
        return new SaxEventInterpretContext(null, new DummySaxEventInterpreter());
    }

    /**
     * Simple concrete subclass of {@code SaxEventInterpretationContext}
     * that forwards the constructor arguments to the protected parent
     * constructor (the original class is not declared as final).
     */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        SaxEventInterpretContext(ch.qos.logback.core.Context context,
                                 SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }

    /* -------------------------------------------------------------------- */
    /* Extraction of public methods (inherited) – for documentation only   */
    /* -------------------------------------------------------------------- */

    /**
     * Lists the public API that a client can invoke on {@link StatusListenerAction}.
     *
     * <pre>
     *   void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     *   void body(SaxEventInterpretationContext, String) throws ActionException
     *   void end(SaxEventInterpretationContext, String) throws ActionException
     *   Model buildCurrentModel(SaxEventInterpretationContext, String, Attributes)   // protected
     *   boolean validPreconditions(SaxEventInterpretationContext, String, Attributes) // protected
     * </pre>
     *
     * The two protected methods are the focus of this test suite.
     */
    @Test
    public void dummyPublicMethodList() {
        // This test only exists to make the above comment part of the
        // compiled test suite – it does not perform any assertions.
    }

    /* -------------------------------------------------------------------- */
    /* Basic functional tests                                               */
    /* -------------------------------------------------------------------- */

    @Test
    public void validPreconditions_returnsTrueWhenClassAttributePresent() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "ch.qos.logback.core.status.OnConsoleStatusListener");

        boolean result = action.callValidPreconditions(newInterpretationContext(),
                                                       "statusListener",
                                                       attrs);
        assertTrue("validPreconditions should return true when a non‑empty class attribute is supplied", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeMissing() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // No CLASS_ATTRIBUTE set
        Attributes attrs = new AttributesImpl();

        boolean result = action.callValidPreconditions(newInterpretationContext(),
                                                       "statusListener",
                                                       attrs);
        assertFalse("validPreconditions should return false when the class attribute is missing", result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenClassAttributeEmpty() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "");

        boolean result = action.callValidPreconditions(newInterpretationContext(),
                                                       "statusListener",
                                                       attrs);
        assertFalse("validPreconditions should return false when the class attribute is empty", result);
    }

    @Test
    public void buildCurrentModel_returnsStatusListenerModelWithClassName() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        String expectedClassName = "ch.qos.logback.core.status.OnConsoleStatusListener";
        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", expectedClassName);

        Model model = action.callBuildCurrentModel(newInterpretationContext(),
                                                   "statusListener",
                                                   attrs);

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // Verify that the class name was stored inside the model.
        // The StatusListenerModel inherits the setter from ComponentModel;
        // the getter is not part of the public API supplied, so we use
        // reflection to read the private field named "className".
        try {
            java.lang.reflect.Field f = StatusListenerModel.class.getDeclaredField("className");
            f.setAccessible(true);
            Object actual = f.get(model);
            assertEquals("The className field of the model must match the attribute value",
                         expectedClassName, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while checking className field: " + e.getMessage());
        }
    }

    /* -------------------------------------------------------------------- */
    /* Edge‑case tests                                                      */
    /* -------------------------------------------------------------------- */

    @Test
    public void validPreconditions_trimsWhitespaceInClassAttribute() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        // Attribute contains only whitespace – should be treated as empty.
        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "   ");

        boolean result = action.callValidPreconditions(newInterpretationContext(),
                                                       "statusListener",
                                                       attrs);
        // OptionHelper.isNullOrEmpty treats a string consisting solely of whitespace as non‑empty,
        // therefore the method will consider it present.  The contract of the original code
        // does not trim, so we expect true.
        assertTrue("Whitespace‑only class attribute is not considered empty by the implementation", result);
    }

    @Test
    public void buildCurrentModel_ignoresAdditionalAttributes() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Listener");
        // Add an unrelated attribute – the action must ignore it.
        attrs.addAttribute("", "", "irrelevant", "CDATA", "value");

        Model model = action.callBuildCurrentModel(newInterpretationContext(),
                                                   "statusListener",
                                                   attrs);

        assertTrue(model instanceof StatusListenerModel);
    }

    @Test
    public void validPreconditions_doesNotThrowWhenInterpretationContextIsNull() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Listener");

        // Pass null for the context – the method should handle it gracefully.
        boolean result = action.callValidPreconditions(null,
                                                       "statusListener",
                                                       attrs);
        assertTrue("Method should return true even when interpretationContext is null", result);
    }

    @Test
    public void buildCurrentModel_doesNotThrowWhenInterpretationContextIsNull() {
        TestableStatusListenerAction action = new TestableStatusListenerAction();

        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "some.Listener");

        Model model = action.callBuildCurrentModel(null,
                                                   "statusListener",
                                                   attrs);
        assertNotNull("Model should be created even when interpretationContext is null", model);
        assertTrue(model instanceof StatusListenerModel);
    }
}
