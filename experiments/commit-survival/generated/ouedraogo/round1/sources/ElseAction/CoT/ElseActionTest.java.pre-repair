package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ElseActionTest {

    /**
     * Helper to create a minimal SaxEventInterpretationContext.
     * Both Context and SaxEventInterpreter are allowed to be {@code null}
     * for the purpose of these unit tests because the class under test does
     * not dereference them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * -----------------------------------------------------------------
     * 1. List of public (inherited) methods of ElseAction
     * -----------------------------------------------------------------
     *
     * public void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     * public void body(SaxEventInterpretationContext, String) throws ActionException
     * public void end(SaxEventInterpretationContext, String) throws ActionException
     *
     * (The two overridden methods are protected and therefore accessed via reflection.)
     */

    /* --------------------------------------------------------------
     * 2. Basic tests for the overridden protected methods using reflection
     * -------------------------------------------------------------- */

    @Test
    public void testValidPreconditionsWithNoAttributes_returnsTrue() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // zero attributes

        Method m = ElseAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        Boolean result = (Boolean) m.invoke(action, ctx, "else", emptyAttrs);
        assertTrue("validPreconditions should be true when no attributes are present", result);
    }

    @Test
    public void testValidPreconditionsWithAttributes_returnsFalse() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create an Attributes instance with a single attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "test", "test", "CDATA", "value");

        Method m = ElseAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        Boolean result = (Boolean) m.invoke(action, ctx, "else", attrs);
        assertFalse("validPreconditions should be false when attributes are supplied", result);
    }

    @Test(expected = NullPointerException.class)
    public void testValidPreconditions_NullAttributes_throwsNullPointerException() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method m = ElseAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        // Passing null should lead to NPE inside PreconditionValidator (as per its contract)
        m.invoke(action, ctx, "else", null);
    }

    @Test
    public void testBuildCurrentModel_returnsElseModel() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method m = ElseAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        Model model = (Model) m.invoke(action, ctx, "else", new AttributesImpl());
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ElseModel", model instanceof ElseModel);
    }

    /* --------------------------------------------------------------
     * 3. Tests that exercise the public begin() method which internally
     *    uses the two protected methods above.
     * -------------------------------------------------------------- */

    @Test
    public void testBeginPushesElseModelWhenPreconditionsValid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No attributes → valid preconditions
        Attributes emptyAttrs = new AttributesImpl();

        // invoke the public begin method
        action.begin(ctx, "else", emptyAttrs);

        // After a successful begin, the model stack should contain an ElseModel
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Model on stack should be ElseModel", top instanceof ElseModel);
    }

    @Test
    public void testBeginDoesNotPushWhenPreconditionsInvalid() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Provide a non‑empty attribute set → preconditions become invalid
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");

        // invoke begin – according to BaseModelAction contract, when
        // validPreconditions returns false the model should NOT be pushed.
        action.begin(ctx, "else", attrs);

        // The model stack must remain empty
        assertTrue("Model stack should be empty when preconditions are invalid",
                ctx.isModelStackEmpty());
    }

    /* --------------------------------------------------------------
     * 4. Edge‑case tests for buildCurrentModel with null arguments
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModel_NullInterpretationContext_throwsNullPointerException() throws Exception {
        ElseAction action = new ElseAction();

        Method m = ElseAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        // Passing null for the interpretation context should cause NPE
        m.invoke(action, null, "else", new AttributesImpl());
    }

    @Test
    public void testBuildCurrentModel_IgnoresNameAndAttributes() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Method m = ElseAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);

        // Different name / attributes should still yield an ElseModel
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        Model model = (Model) m.invoke(action, ctx, "someOtherName", attrs);
        assertTrue(model instanceof ElseModel);
    }
}
