package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link SiftAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>pre‑condition validation (zero attributes allowed, any attribute rejected)</li>
 *   <li>model creation – the {@code buildCurrentModel} method must return a {@link SiftModel}</li>
 *   <li>the {@code begin} and {@code end} lifecycle methods inherited from {@link BaseModelAction}
 *       (model stack handling)</li>
 * </ul>
 *
 * The test deliberately avoids any external mocking frameworks and uses only the public
 * constructors / methods that are part of the supplied API.
 */
public class SiftActionTest {

    /**
     * Helper creates a minimal {@link SaxEventInterpretationContext}.
     * Both {@code Context} and {@code SaxEventInterpreter} are passed as {@code null}
     * because the behaviour exercised by {@link SiftAction} does not depend on them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // The constructor signature is (Context, SaxEventInterpreter)
        // Passing null is acceptable for the purposes of these unit tests.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Calls the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(SiftAction action,
                                              SaxEventInterpretationContext ctx,
                                              String name,
                                              Attributes attrs) throws Exception {
        Method m = BaseModelAction.class.getDeclaredMethod(
                "validPreconditions", SaxEventInterpretationContext.class, String.class, Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Calls the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(SiftAction action,
                                          SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) throws Exception {
        Method m = BaseModelAction.class.getDeclaredMethod(
                "buildCurrentModel", SaxEventInterpretationContext.class, String.class, Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    @Test
    public void testValidPreconditionsAcceptsZeroAttributes() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean result = invokeValidPreconditions(action, ctx, "sift", emptyAttrs);
        assertTrue("validPreconditions should accept zero attributes", result);
    }

    @Test
    public void testValidPreconditionsRejectsNonZeroAttributes() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create an attribute set with a single attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "dummy", "CDATA", "value");

        boolean result = invokeValidPreconditions(action, ctx, "sift", attrs);
        assertFalse("validPreconditions should reject when attributes are present", result);
    }

    @Test
    public void testBuildCurrentModelReturnsSiftModel() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "sift", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("buildCurrentModel must return an instance of SiftModel",
                model instanceof SiftModel);
    }

    @Test
    public void testBeginPushesSiftModelOntoStack() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // begin should validate preconditions (which are satisfied) and push a SiftModel
        action.begin(ctx, "sift", emptyAttrs);

        // After begin, the top of the model stack should be a SiftModel
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("The model on the stack must be a SiftModel", top instanceof SiftModel);
    }

    @Test
    public void testEndPopsModelFromStack() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // Push a model via begin()
        action.begin(ctx, "sift", emptyAttrs);
        assertFalse("Stack should not be empty after begin()", ctx.isModelStackEmpty());

        // Now call end() – the BaseModelAction implementation is expected to pop the model
        action.end(ctx, "sift");

        assertTrue("Model stack must be empty after end()", ctx.isModelStackEmpty());
    }

    @Test
    public void testBodyDoesNotThrowWhenCalled() throws Exception {
        // The BaseModelAction implementation of body simply forwards to the model (if any).
        // For SiftAction there is no special body handling, but we verify that calling it
        // does not raise an exception.
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No exception should be thrown
        action.body(ctx, "some text");
    }

    @Test
    public void testBeginFailsWhenPreconditionsAreNotMet() throws Exception {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create attributes that violate the zero‑attribute rule
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "illegal", "CDATA", "value");

        try {
            action.begin(ctx, "sift", attrs);
            fail("ActionException expected because preconditions are not satisfied");
        } catch (ActionException e) {
            // Expected path – the exception message is not inspected because it is
            // implementation specific, we only assert that the exception type is correct.
        }
    }
}
