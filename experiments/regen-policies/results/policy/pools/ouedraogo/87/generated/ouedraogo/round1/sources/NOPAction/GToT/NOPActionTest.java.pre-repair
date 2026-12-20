package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.xml.sax.Attributes;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAction}.
 *
 * The tests cover:
 *   1. Presence of the public API (begin, end).
 *   2. Normal usage with typical (non‑null) arguments.
 *   3. Edge‑case handling – null arguments, empty strings, etc.
 *   4. Verification that no exceptions are thrown because NOPAction is a no‑op.
 *
 * No external library functionality is required – the tests rely only on the
 * classes and methods listed in the problem statement.  Mockito is used only
 * for creating a dummy {@link Attributes} instance; all other objects are real
 * instances (or {@code null} where the implementation safely tolerates it).
 */
public class NOPActionTest {

    /** Helper that creates a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createContext() {
        // Both Context and SaxEventInterpreter are allowed to be {@code null}
        // because NOPAction does not touch them.
        return new SaxEventInterpretationContext(null, null);
    }

    /* --------------------------------------------------------------------- *
     *  1.  Basic “happy‑path” tests
     * --------------------------------------------------------------------- */

    @Test
    public void begin_WithValidParameters_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes attrs = Mockito.mock(Attributes.class); // simple mock – not a library class

        // The method should simply return without throwing.
        action.begin(ctx, "someElement", attrs);
    }

    @Test
    public void end_WithValidParameters_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        action.end(ctx, "someElement");
    }

    /* --------------------------------------------------------------------- *
     *  2.  Edge‑case tests – null arguments
     * --------------------------------------------------------------------- */

    @Test
    public void begin_WithNullContext_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        Attributes attrs = Mockito.mock(Attributes.class);

        // NOPAction deliberately ignores the context, so null is acceptable.
        action.begin(null, "element", attrs);
    }

    @Test
    public void begin_WithNullAttributes_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        // Attributes are not used; passing null must not cause a NPE.
        action.begin(ctx, "element", null);
    }

    @Test
    public void begin_WithNullName_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes attrs = Mockito.mock(Attributes.class);

        // Name is only a diagnostic string – null is tolerated.
        action.begin(ctx, null, attrs);
    }

    @Test
    public void end_WithNullContext_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();

        // End also ignores the context.
        action.end(null, "element");
    }

    @Test
    public void end_WithNullName_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        // Null name should be harmless.
        action.end(ctx, null);
    }

    /* --------------------------------------------------------------------- *
     *  3.  Edge‑case tests – empty strings
     * --------------------------------------------------------------------- */

    @Test
    public void begin_WithEmptyName_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes attrs = Mockito.mock(Attributes.class);

        action.begin(ctx, "", attrs);
    }

    @Test
    public void end_WithEmptyName_DoesNotThrow() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createContext();

        action.end(ctx, "");
    }

    /* --------------------------------------------------------------------- *
     *  4.  Inherited behaviour sanity checks
     * --------------------------------------------------------------------- */

    @Test
    public void toString_ReturnsNonNullString() {
        NOPAction action = new NOPAction();
        String s = action.toString();
        assertNotNull("toString() must never return null", s);
    }

    @Test
    public void getLineNumber_StaticMethodHandlesNullContextGracefully() {
        // The static helper should not throw even when passed null.
        int line = Action.getLineNumber(null);
        // There's no contract on the exact value; we only verify that the call succeeds.
        assertThat(line, anyOf(is(-1), greaterThanOrEqualTo(-1)));
    }
}
