package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImportAction}. The tests focus on the two
 * protected methods that ImportAction overrides as well as the public
 * {@code begin} method inherited from {@link BaseModelAction}.
 *
 * <p>All tests are written with JUnit 4 and do not use any external
 * mocking frameworks – real objects are created via the public constructors
 * that are part of the supplied API.</p>
 */
public class ImportActionTest {

    /** Helper to create a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        // The constructor allows {@code null} for both arguments – the tests
        // never use the context or interpreter, they only need an instance.
        return new SaxEventInterpretationContext(null, null);
    }

    /** Helper to obtain the protected {@code validPreconditions} method. */
    private Method getValidPreconditionsMethod() throws Exception {
        Method m = ImportAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return m;
    }

    /** Helper to obtain the protected {@code buildCurrentModel} method. */
    private Method getBuildCurrentModelMethod() throws Exception {
        Method m = ImportAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                org.xml.sax.Attributes.class);
        m.setAccessible(true);
        return m;
    }

    /* --------------------------------------------------------------
     *  Tests for the protected method validPreconditions(...)
     *  -------------------------------------------------------------- */

    @Test
    public void validPreconditions_WithClassAttribute_ReturnsTrue() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        Method method = getValidPreconditionsMethod();
        boolean result = (Boolean) method.invoke(action, ctx, "import", attrs);
        assertTrue("Preconditions should be valid when CLASS attribute is present", result);
    }

    @Test
    public void validPreconditions_WithoutClassAttribute_ReturnsFalse() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no CLASS attribute

        Method method = getValidPreconditionsMethod();
        boolean result = (Boolean) method.invoke(action, ctx, "import", attrs);
        assertFalse("Preconditions should be invalid when CLASS attribute is missing", result);
    }

    /* --------------------------------------------------------------
     *  Tests for the protected method buildCurrentModel(...)
     *  -------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_SetsClassName() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "org.sample.TestClass");

        Method method = getBuildCurrentModelMethod();
        Model model = (Model) method.invoke(action, ctx, "import", attrs);
        assertTrue("Returned model should be an ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name must be taken from the CLASS attribute",
                "org.sample.TestClass", importModel.getClassName());
    }

    @Test
    public void buildCurrentModel_NullClassNameWhenAttributeMissing() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        AttributesImpl attrs = new AttributesImpl(); // no CLASS attribute

        Method method = getBuildCurrentModelMethod();
        Model model = (Model) method.invoke(action, ctx, "import", attrs);
        assertTrue("Returned model should be an ImportModel", model instanceof ImportModel);

        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when CLASS attribute is absent",
                importModel.getClassName());
    }

    /* --------------------------------------------------------------
     *  Tests for the public begin(...) method (inherited from BaseModelAction)
     *  -------------------------------------------------------------- */

    @Test
    public void begin_WithValidPreconditions_PushesImportModelOntoStack() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Prepare attributes with a valid CLASS attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "my.pkg.SomeClass");

        // Call begin – it should validate preconditions, build the model and push it
        action.begin(ctx, "import", attrs);

        // Verify that the model stack now contains exactly one model
        Stack<Model> stackCopy = ctx.getCopyOfModelStack();
        assertEquals("One model should have been pushed onto the stack", 1, stackCopy.size());

        Model top = stackCopy.peek();
        assertTrue("The pushed model must be an ImportModel", top instanceof ImportModel);
        ImportModel importModel = (ImportModel) top;
        assertEquals("The ImportModel must contain the class name from the attribute",
                "my.pkg.SomeClass", importModel.getClassName());
    }

    @Test
    public void begin_WithInvalidPreconditions_DoesNotPushModel() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes without CLASS attribute – preconditions are expected to fail
        AttributesImpl attrs = new AttributesImpl();

        // The begin method may throw an ActionException if it decides to abort.
        // In the current implementation it just returns silently, so we just call it.
        try {
            action.begin(ctx, "import", attrs);
        } catch (ActionException e) {
            fail("begin should not throw ActionException for missing CLASS attribute");
        }

        // Stack must remain empty
        assertTrue("Model stack should stay empty when preconditions are not met",
                ctx.isModelStackEmpty());
    }

    @Test
    public void body_IsNoOp_ForImportAction() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The body method in BaseModelAction does nothing for ImportAction.
        // We simply ensure that calling it does not throw and does not modify the stack.
        action.body(ctx, "some text");

        // No model should have been pushed because body does not create models.
        assertTrue("Model stack should still be empty after calling body()", ctx.isModelStackEmpty());
    }

    @Test
    public void end_PopsModelFromStackWhenPresent() throws Exception {
        ImportAction action = new ImportAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // First, push a model onto the stack by calling begin with valid attributes.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Foo");
        action.begin(ctx, "import", attrs);

        // Verify the stack is not empty before calling end.
        assertFalse("Stack must contain a model before end()", ctx.isModelStackEmpty());

        // Call end – BaseModelAction's implementation should pop the model.
        action.end(ctx, "import");

        // After end, the stack must be empty again.
        assertTrue("Stack must be empty after end()", ctx.isModelStackEmpty());
    }
}
