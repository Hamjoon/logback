package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class ElseActionTest {

    /**
     * Public methods of {@link ElseAction} (including inherited ones)
     *
     * <pre>
     * public void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *                   String name,
     *                   Attributes attributes) throws ActionException
     *
     * public void body(SaxEventInterpretationContext ec,
     *                  String body) throws ActionException
     *
     * public void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *                 String name) throws ActionException
     * </pre>
     *
     * The class also overrides two {@code protected} methods:
     *
     * <pre>
     * protected boolean validPreconditions(SaxEventInterpretationContext interpcont,
     *                                      String name,
     *                                      Attributes attributes)
     *
     * protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                                   String name,
     *                                   Attributes attributes)
     * </pre>
     *
     * The tests below focus on the overridden methods because they contain the
     * only logic specific to {@code ElseAction}.
     */

    /**
     * Helper that creates an {@link ElseAction} instance.
     */
    private ElseAction createAction() {
        return new ElseAction();
    }

    /**
     * Verify that {@code validPreconditions} returns {@code true}
     * when the XML element has **no** attributes (the expected case for an
     * {@code <else>} element).
     */
    @Test
    public void testValidPreconditionsWithNoAttributes() {
        ElseAction action = createAction();

        // an empty attribute list
        Attributes emptyAttrs = new AttributesImpl();

        // name may be any non‑null string – it is not used by the validator
        boolean result = action.validPreconditions(null, "else", emptyAttrs);

        assertTrue("validPreconditions should be true when there are no attributes", result);
    }

    /**
     * Verify that {@code validPreconditions} returns {@code false}
     * when the element contains at least one attribute (the {@code else}
     * element must not have attributes).
     */
    @Test
    public void testValidPreconditionsWithUnexpectedAttribute() {
        ElseAction action = createAction();

        // create an attribute list containing a single bogus attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "foo", "foo", "CDATA", "bar");

        boolean result = action.validPreconditions(null, "else", attrs);

        assertFalse("validPreconditions should be false when an unexpected attribute is present", result);
    }

    /**
     * Edge‑case test: passing {@code null} for the {@link Attributes}
     * argument.  The {@code PreconditionValidator} constructor expects a
     * non‑null {@code Attributes} instance, therefore a {@code NullPointerException}
     * is the documented behaviour.  The test asserts that the exception is
     * indeed thrown.
     */
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributes() {
        ElseAction action = createAction();

        // This should throw NPE because the validator tries to query the
        // attribute list.
        action.validPreconditions(null, "else", null);
    }

    /**
     * Ensure that {@code buildCurrentModel} creates an instance of
     * {@link ElseModel} and that the returned object is not {@code null}.
     */
    @Test
    public void testBuildCurrentModelReturnsElseModel() {
        ElseAction action = createAction();

        // The arguments are not used by the implementation, therefore we can
        // safely pass {@code null} or dummy values.
        Model model = action.buildCurrentModel(null, "else", null);

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of ElseModel",
                model instanceof ElseModel);
    }

    /**
     * Verify that the public {@code begin} method of {@link BaseModelAction}
     * (inherited by {@code ElseAction}) does **not** throw an exception when
     * the preconditions are valid.  The method internally calls the protected
     * {@code validPreconditions} and {@code buildCurrentModel}.  We provide a
     * minimal {@link SaxEventInterpretationContext} (using {@code null} for its
     * dependencies) because the concrete implementation of {@code begin}
     * does not dereference the context when preconditions succeed.
     *
     * The test simply asserts that no exception propagates.
     */
    @Test
    public void testBeginDoesNotThrowWhenPreconditionsValid() throws Exception {
        ElseAction action = createAction();

        // Create an empty attribute list – preconditions are valid.
        Attributes emptyAttrs = new AttributesImpl();

        // The SaxEventInterpretationContext constructor requires a Context and
        // a SaxEventInterpreter.  Both can be {@code null} for this test because
        // {@code begin} does not interact with them when the element is valid.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // The call should complete without throwing any exception.
        action.begin(ctx, "else", emptyAttrs);
    }

    /**
     * Verify that the public {@code begin} method throws an {@link ActionException}
     * when the preconditions are **not** satisfied (i.e., when the element has
     * attributes).  The underlying implementation of {@code BaseModelAction.begin}
     * checks the return value of {@code validPreconditions} and, on failure,
     * records an error and throws {@code ActionException}.  We assert that the
     * exception type is indeed {@code ActionException}.
     */
    @Test(expected = ActionException.class)
    public void testBeginThrowsWhenPreconditionsInvalid() throws Exception {
        ElseAction action = createAction();

        // Add an unexpected attribute to make preconditions fail.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "unexpected", "unexpected", "CDATA", "value");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // This call is expected to throw ActionException because the preconditions are invalid.
        action.begin(ctx, "else", attrs);
    }

    /**
     * Simple sanity check for the inherited {@code body} method – it should be a
     * no‑op for {@code ElseAction}.  The method is declared in {@code Action}
     * and does not throw an exception.  We invoke it with a non‑null body and
     * verify that no exception propagates.
     */
    @Test
    public void testBodyDoesNotThrow() throws Exception {
        ElseAction action = createAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        action.body(ctx, "some body text");
        // No assertions – the lack of exception is the success condition.
    }

    /**
     * Simple sanity check for the inherited {@code end} method – it should be a
     * no‑op for {@code ElseAction}.  We verify that invoking it does not throw.
     */
    @Test
    public void testEndDoesNotThrow() throws Exception {
        ElseAction action = createAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        action.end(ctx, "else");
        // No assertions – the lack of exception is the success condition.
    }
}
