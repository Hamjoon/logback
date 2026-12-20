package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Test suite for {@link NOPAction}.
 *
 * The class under test contains two public methods:
 *
 * <ul>
 *   <li>{@code void begin(SaxEventInterpretationContext ec, String name, Attributes attributes)}</li>
 *   <li>{@code void end(SaxEventInterpretationContext ec, String name)}</li>
 * </ul>
 *
 * Both methods are deliberately empty – they perform no operation and never
 * throw a checked exception.  The tests therefore concentrate on
 * <ul>
 *   <li>ensuring that normal invocations complete without exception,</li>
 *   <li>verifying that passing {@code null} arguments is tolerated (the
 *       implementation does not dereference them),</li>
 *   <li>checking that the supplied {@link SaxEventInterpretationContext}
 *       remains unchanged after the call.</li>
 * </ul>
 *
 * Because the implementation does not interact with any other Logback classes,
 * we can safely construct a {@link SaxEventInterpretationContext} with {@code null}
 * for its {@link Context} and {@link SaxEventInterpreter} dependencies – the
 * action never touches those objects.
 */
public class NOPActionTest {

    /** Helper that creates a minimal, functional {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createContext() {
        // Both arguments are allowed to be null because NOPAction does not use them.
        return new SaxEventInterpretationContext(null, null);
    }

    /** Helper that creates an {@link Attributes} instance containing a single attribute. */
    private Attributes createAttributes() {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr", "attr", "CDATA", "value");
        return attrs;
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testBeginDoesNotThrowAndLeavesContextUntouched() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        // Capture the state of the context before the call.
        int beforeStackSize = ctx.getCopyOfModelStack().size();
        boolean beforeEmpty = ctx.isModelStackEmpty();

        // The method should complete without throwing any exception.
        action.begin(ctx, "testElement", createAttributes());

        // Verify that the context has not been altered.
        assertEquals("Model stack size must stay unchanged after begin()", beforeStackSize,
                ctx.getCopyOfModelStack().size());
        assertEquals("Model stack emptiness must stay unchanged after begin()", beforeEmpty,
                ctx.isModelStackEmpty());
    }

    @Test
    public void testEndDoesNotThrowAndLeavesContextUntouched() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        // Capture the state of the context before the call.
        int beforeStackSize = ctx.getCopyOfModelStack().size();
        boolean beforeEmpty = ctx.isModelStackEmpty();

        // The method should complete without throwing any exception.
        action.end(ctx, "testElement");

        // Verify that the context has not been altered.
        assertEquals("Model stack size must stay unchanged after end()", beforeStackSize,
                ctx.getCopyOfModelStack().size());
        assertEquals("Model stack emptiness must stay unchanged after end()", beforeEmpty,
                ctx.isModelStackEmpty());
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests (null arguments)
    // ----------------------------------------------------------------------

    @Test
    public void testBeginWithNullContextDoesNotThrow() {
        NOPAction action = new NOPAction();
        // Null context is acceptable because the method does not dereference it.
        action.begin(null, "elem", createAttributes());
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void testBeginWithNullNameDoesNotThrow() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        action.begin(ctx, null, createAttributes());
        // No exception expected.
    }

    @Test
    public void testBeginWithNullAttributesDoesNotThrow() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        action.begin(ctx, "elem", null);
        // No exception expected.
    }

    @Test
    public void testEndWithNullContextDoesNotThrow() {
        NOPAction action = new NOPAction();
        action.end(null, "elem");
        // No exception expected.
    }

    @Test
    public void testEndWithNullNameDoesNotThrow() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        action.end(ctx, null);
        // No exception expected.
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks
    // ----------------------------------------------------------------------

    @Test
    public void testMultipleInvocationsDoNotAccumulateState() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        // Call begin/end repeatedly with different parameters.
        for (int i = 0; i < 10; i++) {
            action.begin(ctx, "elem" + i, createAttributes());
            action.end(ctx, "elem" + i);
        }

        // The context must still be untouched.
        assertTrue("Model stack should remain empty after many calls", ctx.isModelStackEmpty());
        assertEquals("Model stack size should be zero after many calls", 0,
                ctx.getCopyOfModelStack().size());
    }
}
