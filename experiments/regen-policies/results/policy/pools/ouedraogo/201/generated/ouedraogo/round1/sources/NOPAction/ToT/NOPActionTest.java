package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.fail;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAction}.
 *
 * <p>The {@code NOPAction} class deliberately performs no operation in its
 * {@code begin} and {@code end} callbacks.  The purpose of the tests below is to
 * verify that:
 *
 * <ul>
 *   <li>Calling {@code begin} or {@code end} never throws an exception,
 *       even when passed {@code null} arguments or empty {@link org.xml.sax.Attributes}.</li>
 *   <li>Repeated invocations are safe (idempotent).</li>
 *   <li>The method signatures are honoured – the methods return {@code void}
 *       and do not alter the supplied {@link SaxEventInterpretationContext}.</li>
 * </ul>
 *
 * <p>Because the action is a pure no‑op, we intentionally avoid any kind of
 * mocking or subclassing of Logback‑specific interfaces (as required by the
 * exercise).  All objects are created via their public constructors.</p>
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * using {@code null} for both {@link ch.qos.logback.core.Context}
     * and {@link SaxEventInterpreter}.  The constructor of
     * {@code SaxEventInterpretationContext} accepts {@code null} values, and
     * the NOPAction never dereferences them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be null for the purpose of a no‑op test.
        return new SaxEventInterpretationContext(null, null);
    }

    /*** 1. begin() – normal usage ***/
    @Test
    public void testBeginWithValidArgumentsDoesNothing() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // empty attribute set

        try {
            action.begin(ctx, "sampleElement", attrs);
            // No exception expected – success is the lack of failure.
        } catch (Exception e) {
            fail("NOPAction.begin threw an unexpected exception: " + e);
        }
    }

    /*** 2. begin() – edge case: null name and null attributes ***/
    @Test
    public void testBeginWithNullNameAndAttributesIsSafe() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            action.begin(ctx, null, null);
        } catch (Exception e) {
            fail("NOPAction.begin should tolerate null name and attributes, but threw: " + e);
        }
    }

    /*** 3. begin() – repeated invocations (idempotence) ***/
    @Test
    public void testBeginMultipleCallsAreIdempotent() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl();

        try {
            for (int i = 0; i < 5; i++) {
                action.begin(ctx, "elem" + i, attrs);
            }
        } catch (Exception e) {
            fail("Repeated calls to NOPAction.begin threw an exception: " + e);
        }
    }

    /*** 4. end() – normal usage ***/
    @Test
    public void testEndWithValidArgumentsDoesNothing() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            action.end(ctx, "sampleElement");
        } catch (Exception e) {
            fail("NOPAction.end threw an unexpected exception: " + e);
        }
    }

    /*** 5. end() – edge case: null name ***/
    @Test
    public void testEndWithNullNameIsSafe() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            action.end(ctx, null);
        } catch (Exception e) {
            fail("NOPAction.end should tolerate a null element name, but threw: " + e);
        }
    }

    /*** 6. end() – repeated invocations (idempotence) ***/
    @Test
    public void testEndMultipleCallsAreIdempotent() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            for (int i = 0; i < 5; i++) {
                action.end(ctx, "elem" + i);
            }
        } catch (Exception e) {
            fail("Repeated calls to NOPAction.end threw an exception: " + e);
        }
    }

    /*** 7. verify that the supplied SaxEventInterpretationContext remains unchanged ***/
    @Test
    public void testContextIsUnmodifiedAfterBeginAndEnd() {
        // The context we create is empty; we only check that invoking the action
        // does not cause a NullPointerException or any side‑effect that would
        // alter its observable state (e.g., the property map).
        SaxEventInterpretationContext ctx = createInterpretationContext();
        NOPAction action = new NOPAction();

        // Capture the property map before the calls.
        // getCopyOfPropertyMap() returns a snapshot, safe even if the underlying
        // map is null (the implementation returns an empty map in that case).
        java.util.Map<String, String> before = ctx.getCopyOfPropertyMap();

        // Invoke both callbacks.
        action.begin(ctx, "elem", new AttributesImpl());
        action.end(ctx, "elem");

        // Capture after the calls.
        java.util.Map<String, String> after = ctx.getCopyOfPropertyMap();

        // The maps must be equal – no properties have been added or removed.
        if (!before.equals(after)) {
            fail("NOPAction altered the SaxEventInterpretationContext's property map.");
        }
    }
}
