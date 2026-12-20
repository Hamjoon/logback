package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal usage of {@code begin} and {@code end} (no‑op behaviour).</li>
 *   <li>Edge‑case arguments such as {@code null} values and empty strings.</li>
 *   <li>Verification that no {@link Exception} (including {@link AssertionError}) is thrown.</li>
 * </ul>
 *
 * Because {@code NOPAction} deliberately does *nothing*, the only observable
 * contract is that the method calls complete without throwing.
 *
 * No external mocking frameworks are used – all objects are created via
 * public constructors that appear in the supplied API.
 */
public class NOPActionTest {

    /**
     * Helper that creates a {@link NOPAction} ready for testing.
     */
    private NOPAction createAction() {
        return new NOPAction();
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The context and interpreter are passed as {@code null} because
     * {@code NOPAction} never dereferences them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* ----------------------------------------------------- *
     *                      begin() tests                    *
     * ----------------------------------------------------- */

    @Test
    public void begin_WithValidArguments_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // empty attribute list

        // The method should complete without throwing any exception.
        action.begin(ctx, "someElement", attrs);
    }

    @Test
    public void begin_WithNullInterpretationContext_DoesNothing() {
        NOPAction action = createAction();
        AttributesImpl attrs = new AttributesImpl();

        // Passing a null context must not cause a NullPointerException.
        action.begin(null, "element", attrs);
    }

    @Test
    public void begin_WithNullAttributes_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Attributes may be null – the implementation simply ignores it.
        action.begin(ctx, "element", null);
    }

    @Test
    public void begin_WithNullName_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // A null element name is allowed because the method does not use it.
        action.begin(ctx, null, attrs);
    }

    @Test
    public void begin_WithEmptyName_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        // Empty string for the element name – still a no‑op.
        action.begin(ctx, "", attrs);
    }

    /* ----------------------------------------------------- *
     *                       end() tests                     *
     * ----------------------------------------------------- */

    @Test
    public void end_WithValidArguments_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The method should complete without throwing any exception.
        action.end(ctx, "someElement");
    }

    @Test
    public void end_WithNullInterpretationContext_DoesNothing() {
        NOPAction action = createAction();

        // Null context must be tolerated.
        action.end(null, "element");
    }

    @Test
    public void end_WithNullName_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Null element name – the method simply returns.
        action.end(ctx, null);
    }

    @Test
    public void end_WithEmptyName_DoesNothing() {
        NOPAction action = createAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Empty string for the element name – still a no‑op.
        action.end(ctx, "");
    }

    /* ----------------------------------------------------- *
     *               Miscellaneous sanity checks            *
     * ----------------------------------------------------- */

    @Test
    public void toString_ReturnsNonNullString() {
        NOPAction action = createAction();
        String s = action.toString();
        assertNotNull("toString() must never return null", s);
    }
}
