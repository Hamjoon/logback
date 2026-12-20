package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPAction}.
 *
 * The {@code NOPAction} is deliberately a no‑op implementation: its {@code begin}
 * and {@code end} methods are expected to do nothing and never throw an exception,
 * regardless of the arguments supplied.  The tests therefore focus on
 *
 * <ul>
 *   <li>ensuring that the methods can be invoked with {@code null} arguments</li>
 *   <li>ensuring that normal (non‑null) arguments do not affect the object state</li>
 *   <li>checking that inherited behaviour such as {@code toString()} works</li>
 * </ul>
 *
 * No external state (logging context, status manager, etc.) is required for these
 * tests because the implementation does not interact with them.
 */
public class NOPActionTest {

    /**
     * Verify that {@code begin} does not throw when both the
     * {@link SaxEventInterpretationContext} and {@link org.xml.sax.Attributes}
     * are {@code null}.
     */
    @Test
    public void beginShouldAcceptNullArgumentsWithoutException() {
        NOPAction action = new NOPAction();
        // The method signature declares no checked exceptions, so a simple call is enough.
        action.begin(null, null, null);
        // No assertions needed – the test will fail if an exception propagates.
    }

    /**
     * Verify that {@code end} does not throw when the
     * {@link SaxEventInterpretationContext} argument is {@code null}.
     */
    @Test
    public void endShouldAcceptNullArgumentWithoutException() {
        NOPAction action = new NOPAction();
        action.end(null, null);
        // As above, the absence of an exception indicates success.
    }

    /**
     * Invoke {@code begin} with a real (non‑null) {@link Attributes} instance
     * and a {@code null} interpretation context.  The method should still be a
     * no‑op.
     */
    @Test
    public void beginWithNonNullAttributesShouldDoNothing() {
        NOPAction action = new NOPAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");

        // No exception must be thrown.
        action.begin(null, "elementName", attrs);
    }

    /**
     * Invoke {@code end} with a non‑null element name while keeping the
     * interpretation context {@code null}.  The method should complete silently.
     */
    @Test
    public void endWithNonNullNameShouldDoNothing() {
        NOPAction action = new NOPAction();
        action.end(null, "someElement");
        // Success is defined by the lack of an exception.
    }

    /**
     * Verify that the {@code toString()} implementation inherited from {@link Action}
     * returns a non‑null, non‑empty string that contains the class name.
     */
    @Test
    public void toStringShouldContainClassName() {
        NOPAction action = new NOPAction();
        String description = action.toString();
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not be empty", description.trim().isEmpty());
        assertTrue("toString() should contain the simple class name",
                description.contains(NOPAction.class.getSimpleName()));
    }

    /**
     * Re‑invoke {@code begin} and {@code end} multiple times to ensure that repeated
     * calls do not alter any observable behaviour.  Because the action is a no‑op,
     * the only observable effect we can verify is that no exception is thrown.
     */
    @Test
    public void repeatedCallsShouldRemainNoOp() {
        NOPAction action = new NOPAction();
        for (int i = 0; i < 5; i++) {
            action.begin(null, "elem" + i, null);
            action.end(null, "elem" + i);
        }
        // If we reach this point without an exception, the test passes.
    }
}
