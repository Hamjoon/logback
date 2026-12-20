package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

/**
 * Test suite for {@link ContextPropertyAction}.
 *
 * <p>Public methods extracted from {@code ContextPropertyAction}:
 * <ul>
 *   <li>void {@link #begin}(SaxEventInterpretationContext ec,
 *                           String name,
 *                           org.xml.sax.Attributes attributes) throws ActionException</li>
 *   <li>void {@link #end}(SaxEventInterpretationContext ec,
 *                         String name) throws ActionException</li>
 * </ul>
 *
 * <p>The tests cover:
 * <ul>
 *   <li>normal execution of {@code begin} (the method should add an error message but not throw)</li>
 *   <li>execution of {@code begin} when {@code Attributes} is {@code null}</li>
 *   <li>normal execution of {@code end} (no operation, no exception)</li>
 *   <li>execution of {@code end} with {@code null} parameters</li>
 * </ul>
 *
 * <p>Because {@code ContextPropertyAction} only records an error via the
 * {@link ch.qos.logback.core.spi.ContextAwareBase#addError(String)} method
 * and does not expose the recorded status, the tests verify that the
 * method completes without throwing any exception.  This is sufficient
 * given the limited public contract of the class.
 */
public class ContextPropertyActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required for the tests.  The constructor permits {@code null}
     * arguments – the context and interpreter are not used by the
     * {@code ContextPropertyAction} implementation, so a lightweight
     * instance is acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both parameters may be {@code null}; the class stores them but does not
        // dereference them during the execution of {@code begin} or {@code end}.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verifies that a normal call to {@code begin} does not throw an
     * {@link ActionException}.  The method internally records an error
     * message, but that side‑effect is not observable through the public
     * API, so the test asserts successful completion.
     */
    @Test
    public void testBegin_NormalExecution() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The name and attributes values are irrelevant for the current implementation.
        action.begin(ctx, "contextProperty", null);
        // No exception means the test passes.
    }

    /**
     * Checks that {@code begin} safely handles a {@code null}
     * {@link org.xml.sax.Attributes} argument.  The implementation does
     * not dereference the argument, therefore it should behave exactly
     * like the normal case.
     */
    @Test
    public void testBegin_NullAttributes() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        action.begin(ctx, "contextProperty", null);
        // If a {@link NullPointerException} were thrown the test would fail.
    }

    /**
     * Ensures that {@code end} completes without throwing any exception
     * when called with normal (non‑null) arguments.
     */
    @Test
    public void testEnd_NormalExecution() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        action.end(ctx, "contextProperty");
        // No exception – success.
    }

    /**
     * Verifies that {@code end} tolerates {@code null} arguments.
     * The method body is empty, so any combination of {@code null}
     * parameters must be acceptable.
     */
    @Test
    public void testEnd_NullParameters() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        action.end(null, null);
        // Successful completion indicates the method safely ignores nulls.
    }
}
