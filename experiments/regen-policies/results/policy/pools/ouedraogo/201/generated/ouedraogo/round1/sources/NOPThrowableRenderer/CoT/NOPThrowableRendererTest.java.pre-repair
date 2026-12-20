package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link NOPThrowableRenderer}.
 *
 * Public methods of NOPThrowableRenderer:
 * <ul>
 *   <li>void render(StringBuilder sbuf, Object event)</li>
 * </ul>
 *
 * The renderer is a no‑operation implementation; it must not modify the supplied
 * {@link StringBuilder} and must not throw any exception regardless of the
 * arguments (including {@code null} values).
 */
public class NOPThrowableRendererTest {

    /**
     * Verify that a normal (non‑null) StringBuilder remains unchanged after rendering.
     */
    @Test
    public void testRenderDoesNotAlterStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial");
        renderer.render(sb, new Object());
        assertEquals("initial", sb.toString());
    }

    /**
     * Verify that an empty StringBuilder stays empty.
     */
    @Test
    public void testRenderWithEmptyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        renderer.render(sb, new Object());
        assertEquals("", sb.toString());
    }

    /**
     * Verify that a {@code null} event does not affect the StringBuilder.
     */
    @Test
    public void testRenderWithNullEvent() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("data");
        renderer.render(sb, null);
        assertEquals("data", sb.toString());
    }

    /**
     * Verify that a {@code null} StringBuilder does not cause a NullPointerException.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        // The method should simply return without throwing.
        renderer.render(null, new Object());
        // No state to assert; test passes if no exception is thrown.
    }

    /**
     * Verify that passing both arguments as {@code null} is safe.
     */
    @Test
    public void testRenderWithBothNull() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        renderer.render(null, null);
        // No exception expected.
    }

    /**
     * Verify that repeated calls are idempotent and never modify the StringBuilder.
     */
    @Test
    public void testRenderMultipleCallsIdempotent() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("base");
        for (int i = 0; i < 5; i++) {
            renderer.render(sb, new Object());
        }
        assertEquals("base", sb.toString());
    }

    /**
     * Verify that a large StringBuilder content remains unchanged.
     */
    @Test
    public void testRenderWithLargeStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("x");
        }
        String before = sb.toString();
        renderer.render(sb, new Object());
        assertEquals(before, sb.toString());
    }
}
