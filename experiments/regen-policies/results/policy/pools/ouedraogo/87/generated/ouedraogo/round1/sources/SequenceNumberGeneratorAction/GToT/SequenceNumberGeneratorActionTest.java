package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SequenceNumberGeneratorAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API inherited from {@link BaseModelAction} (begin, body, end).</li>
 *   <li>Protected overridden methods {@code buildCurrentModel} and {@code validPreconditions}
 *       exercised via a test‑specific subclass that exposes them.</li>
 *   <li>Typical usage, edge‑cases (missing required attributes) and error handling
 *       (exceptions thrown by {@code begin} when pre‑conditions are not satisfied).</li>
 * </ul>
 */
public class SequenceNumberGeneratorActionTest {

    private SequenceNumberGeneratorAction action;
    private SaxEventInterpretationContext ic; // interpretation context used in tests
    private AttributesImpl attrsWithClass;    // attributes containing a CLASS attribute
    private AttributesImpl attrsWithoutClass; // attributes missing the CLASS attribute

    /**
     * Helper subclass that makes the protected methods {@code buildCurrentModel}
     * and {@code validPreconditions} publicly accessible for unit testing.
     */
    private static class TestableSequenceNumberGeneratorAction extends SequenceNumberGeneratorAction {
        @Override
        public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attributes) {
            return super.buildCurrentModel(ctx, name, attributes);
        }

        @Override
        public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                                String name,
                                                Attributes attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }
    }

    @Before
    public void setUp() {
        // ----------------------------------------------------------------------
        // 1. Initialise the action under test
        // ----------------------------------------------------------------------
        action = new TestableSequenceNumberGeneratorAction();

        // ----------------------------------------------------------------------
        // 2. Create a mock Context and a dummy SaxEventInterpreter – they are
        //    required only to construct the SaxEventInterpretationContext.
        // ----------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // ----------------------------------------------------------------------
        // 3. Prepare attribute sets for the different test scenarios.
        // ----------------------------------------------------------------------
        attrsWithClass = new AttributesImpl();
        attrsWithClass.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyGenerator");

        attrsWithoutClass = new AttributesImpl(); // deliberately empty – triggers pre‑condition failure
    }

    // -------------------------------------------------------------------------
    // 1. Tests for the protected method buildCurrentModel (exposed via subclass)
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModelCreatesCorrectModelInstance() {
        Model model = ((TestableSequenceNumberGeneratorAction) action)
                .exposeBuildCurrentModel(ic, "sequenceNumberGenerator", attrsWithClass);

        // The returned model must be a SequenceNumberGeneratorModel
        assertThat(model, instanceOf(SequenceNumberGeneratorModel.class));

        // The class name stored in the model must equal the attribute value.
        // SequenceNumberGeneratorModel inherits from ComponentModel which provides
        // a getClassName() method (not shown in the trimmed API). We use reflection
        // to avoid compile‑time dependency on that method.
        try {
            java.lang.reflect.Method getClassName = model.getClass().getMethod("getClassName");
            String className = (String) getClassName.invoke(model);
            assertEquals("com.example.MyGenerator", className);
        } catch (Exception e) {
            fail("Reflection failed while checking class name: " + e);
        }
    }

    @Test
    public void buildCurrentModelHandlesMissingClassAttributeGracefully() {
        Model model = ((TestableSequenceNumberGeneratorAction) action)
                .exposeBuildCurrentModel(ic, "sequenceNumberGenerator", attrsWithoutClass);

        assertThat(model, instanceOf(SequenceNumberGeneratorModel.class));

        // When the attribute is missing the model's className should be null.
        try {
            java.lang.reflect.Method getClassName = model.getClass().getMethod("getClassName");
            Object className = getClassName.invoke(model);
            assertNull(className);
        } catch (Exception e) {
            fail("Reflection failed while checking missing class name: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 2. Tests for the protected method validPreconditions (exposed via subclass)
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditionsSucceedsWhenClassAttributePresent() {
        boolean ok = ((TestableSequenceNumberGeneratorAction) action)
                .exposeValidPreconditions(ic, "sequenceNumberGenerator", attrsWithClass);
        assertTrue("Pre‑conditions should be satisfied when CLASS attribute is present", ok);
    }

    @Test
    public void validPreconditionsFailsWhenClassAttributeMissing() {
        boolean ok = ((TestableSequenceNumberGeneratorAction) action)
                .exposeValidPreconditions(ic, "sequenceNumberGenerator", attrsWithoutClass);
        assertFalse("Pre‑conditions should fail when CLASS attribute is missing", ok);
    }

    // -------------------------------------------------------------------------
    // 3. Public API – begin / end – normal workflow
    // -------------------------------------------------------------------------

    @Test
    public void beginPushesCorrectModelOntoInterpretationContext() throws ActionException {
        // Preconditions are satisfied – begin should not throw.
        action.begin(ic, "sequenceNumberGenerator", attrsWithClass);

        // After begin the top of the model stack must be a SequenceNumberGeneratorModel.
        Model top = ic.peekModel();
        assertNotNull("Model stack must contain a model after begin()", top);
        assertThat(top, instanceOf(SequenceNumberGeneratorModel.class));

        // Verify that the class name stored in the model matches the attribute.
        try {
            java.lang.reflect.Method getClassName = top.getClass().getMethod("getClassName");
            String className = (String) getClassName.invoke(top);
            assertEquals("com.example.MyGenerator", className);
        } catch (Exception e) {
            fail("Reflection failed while verifying class name after begin: " + e);
        }
    }

    @Test
    public void endPopsModelAndLeavesStackEmpty() throws ActionException {
        // First call begin to push a model.
        action.begin(ic, "sequenceNumberGenerator", attrsWithClass);
        assertFalse("Stack should not be empty after begin()", ic.isModelStackEmpty());

        // Now call end – it should pop the model.
        action.end(ic, "sequenceNumberGenerator");
        assertTrue("Model stack must be empty after end()", ic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    // 4. Edge case – begin should refuse to start when pre‑conditions fail
    // -------------------------------------------------------------------------

    @Test(expected = ActionException.class)
    public void beginThrowsWhenPreconditionsFail() throws ActionException {
        // No CLASS attribute → validPreconditions returns false → begin must throw.
        action.begin(ic, "sequenceNumberGenerator", attrsWithoutClass);
    }

    // -------------------------------------------------------------------------
    // 5. body method – SequenceNumberGeneratorAction does not override body,
    //    but BaseModelAction implements a no‑op that may still be called.
    // -------------------------------------------------------------------------

    @Test
    public void bodyDoesNotAlterModelStack() throws ActionException {
        // Push a model first so that the context is not empty.
        action.begin(ic, "sequenceNumberGenerator", attrsWithClass);
        Model before = ic.peekModel();

        // Call body with arbitrary text – it should be a no‑op.
        action.body(ic, "some body text");

        // The model on the stack must be unchanged.
        Model after = ic.peekModel();
        assertSame("Model on stack must be unchanged after body()", before, after);
    }
}
