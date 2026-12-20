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
 * The class is a no‑op implementation of {@link IThrowableRenderer},
 * therefore the expectations are:
 * <ul>
 *   <li>Calling {@code render} must never modify the supplied {@link StringBuilder}.</li>
 *   <li>The method must accept {@code null} for both arguments without throwing.</li>
 *   <li>No exceptions are expected under any circumstance.</li>
 * </ul>
 */
public class NOPThrowableRendererTest {

    private final IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

    /**
     * Verify that a normal (non‑null) StringBuilder remains unchanged after rendering.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        StringBuilder sb = new StringBuilder("initial");
        Object dummyEvent = new Object(); // any non‑null event

        renderer.render(sb, dummyEvent);

        assertEquals("StringBuilder content must stay unchanged",
                "initial", sb.toString());
    }

    /**
     * Verify that passing a {@code null} StringBuilder does not cause a NullPointerException.
     * The method is expected to be a true no‑op, therefore it should simply return.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        Object dummyEvent = new Object();

        // No exception should be thrown
        renderer.render(null, dummyEvent);
    }

    /**
     * Verify that passing a {@code null} event does not affect the StringBuilder.
     */
    @Test
    public void testRenderWithNullEvent() {
        StringBuilder sb = new StringBuilder("unchanged");

        renderer.render(sb, null);

        assertEquals("StringBuilder must remain unchanged when event is null",
                "unchanged", sb.toString());
    }

    /**
     * Verify that both arguments being {@code null} is handled gracefully.
     */
    @Test
    public void testRenderWithBothArgumentsNull() {
        // No exception should be thrown
        renderer.render(null, null);
    }

    /**
     * Edge‑case: a very large StringBuilder should still be untouched.
     */
    @Test
    public void testRenderWithLargeStringBuilder() {
        // Build a long string (e.g., 10,000 characters)
        StringBuilder largeSb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            largeSb.append('x');
        }
        String original = largeSb.toString();

        renderer.render(largeSb, new Object());

        assertEquals("Large StringBuilder must stay unchanged after render",
                original, largeSb.toString());
    }
}
