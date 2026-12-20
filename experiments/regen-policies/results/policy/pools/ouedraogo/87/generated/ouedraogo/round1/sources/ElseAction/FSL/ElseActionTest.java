package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.joran.action.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ElseActionTest {

    /**
     * Helper to create a minimal {@link SaxEventInterpretationContext}.
     * Both {@code Context} and {@code SaxEventInterpreter} are optional for the
     * behaviour we are testing, therefore we pass {@code null}.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Accesses the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(ElseAction action,
                                               SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) throws Exception {
        Method m = ElseAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Accesses the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(ElseAction action,
                                           SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) throws Exception {
        Method m = ElseAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    @Test
    public void validPreconditionsShouldAcceptZeroAttributes() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl(); // no attributes

        boolean ok = invokeValidPreconditions(action, ctx, "else", emptyAttrs);
        assertTrue("ElseAction should accept zero attributes", ok);
    }

    @Test
    public void validPreconditionsShouldRejectNonZeroAttributes() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // create an attribute list containing a single dummy attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "dummy");

        boolean ok = invokeValidPreconditions(action, ctx, "else", attrs);
        assertFalse("ElseAction should reject when attributes are present", ok);
    }

    @Test
    public void buildCurrentModelShouldReturnElseModelInstance() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        Model model = invokeBuildCurrentModel(action, ctx, "else", emptyAttrs);
        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model must be an instance of ElseModel",
                model instanceof ElseModel);
    }

    @Test
    public void beginShouldPushElseModelWhenPreconditionsAreMet() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new AttributesImpl();

        // The begin method is public in BaseModelAction, we can call it directly.
        // It should validate preconditions (which are satisfied) and then push the model.
        action.begin(ctx, "else", emptyAttrs);

        // After a successful begin, the model stack must contain an ElseModel at the top.
        Model top = ctx.peekModel();
        assertNotNull("Model stack must contain a model after begin()", top);
        assertTrue("Top model must be an ElseModel", top instanceof ElseModel);
    }

    @Test(expected = ActionException.class)
    public void beginShouldThrowActionExceptionWhenPreconditionsFail() throws Exception {
        ElseAction action = new ElseAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Create attributes that violate the zero‑attribute rule.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        // According to BaseModelAction contract, an invalid precondition results in
        // an ActionException. If the concrete implementation does not throw, the test
        // will fail because the expected exception is not raised.
        action.begin(ctx, "else", attrs);
    }
}
