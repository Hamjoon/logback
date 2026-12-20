package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import ch.qos.logback.core.html.IThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link NOPThrowableRenderer}.
 *
 * The class under test implements {@link IThrowableRenderer} but its {@code render}
 * method is a no‑op. The tests therefore focus on verifying that:
 *
 * <ul>
 *   <li>No modification is made to the supplied {@link StringBuilder}.</li>
 *   <li>The method tolerates {@code null} arguments without throwing.</li>
 *   <li>The implementation truly implements {@link IThrowableRenderer}.</li>
 *   <li>Different event objects (including {@code null}) do not affect the outcome.</li>
 * </ul>
 */
public class NOPThrowableRendererTest {

    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial content");
        renderer.render(sb, new Object()); // event is irrelevant
        assertEquals("StringBuilder content must remain unchanged after render",
                     "initial content", sb.toString());
    }

    @Test
    public void testRenderWithEmptyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder(); // empty
        renderer.render(sb, "any event");
        assertEquals("Empty StringBuilder should stay empty", "", sb.toString());
    }

    @Test
    public void testRenderWithNullStringBuilderDoesNotThrow() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        // The contract does not forbid a null StringBuilder; the implementation simply returns.
        // Therefore the call must not raise any exception.
        try {
            renderer.render(null, new Object());
        } catch (Exception e) {
            fail("Calling render with a null StringBuilder should not throw, but got: " + e);
        }
    }

    @Test
    public void testRenderWithNullEventDoesNotAlterStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("unchanged");
        renderer.render(sb, null);
        assertEquals("StringBuilder must stay unchanged when event is null",
                     "unchanged", sb.toString());
    }

    @Test
    public void testRenderWithVariousEventTypesLeavesStringBuilderIntact() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("baseline");

        Object[] diverseEvents = {
            "a simple string",
            42,
            3.14,
            new Exception("dummy"),
            new Thread(),
            new int[]{1, 2, 3},
            null
        };

        for (Object event : diverseEvents) {
            // Reset the StringBuilder before each invocation
            sb.setLength(0);
            sb.append("baseline");
            renderer.render(sb, event);
            assertEquals("StringBuilder should remain unchanged for event: " + event,
                         "baseline", sb.toString());
        }
    }

    @Test
    public void testImplementsIThrowableRendererInterface() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        assertTrue("NOPThrowableRenderer must implement IThrowableRenderer",
                   renderer instanceof IThrowableRenderer);
    }

    @Test
    public void testRenderIsIdempotent() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("state");
        // Call render multiple times; state must stay the same.
        for (int i = 0; i < 5; i++) {
            renderer.render(sb, new Object());
        }
        assertEquals("Repeated calls to render must not alter the StringBuilder",
                     "state", sb.toString());
    }
}
