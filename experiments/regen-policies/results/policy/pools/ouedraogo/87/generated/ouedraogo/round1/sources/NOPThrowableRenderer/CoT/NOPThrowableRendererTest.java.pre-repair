package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import ch.qos.logback.core.html.IThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test suite for {@link NOPThrowableRenderer}.
 *
 * The class implements {@link IThrowableRenderer} with a no‑op {@code render}
 * method. The tests verify that:
 * <ul>
 *   <li>The method does not modify the supplied {@link StringBuilder}.</li>
 *   <li>No exception is thrown for any combination of {@code null} arguments.</li>
 *   <li>Repeated invocations are idempotent.</li>
 * </ul>
 */
public class NOPThrowableRendererTest {

    /** The instance under test. */
    private final NOPThrowableRenderer renderer = new NOPThrowableRenderer();

    /** 
     * Verify that a non‑empty {@link StringBuilder} remains unchanged after rendering.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        StringBuilder sb = new StringBuilder("initial content");
        Object dummyEvent = new Object();

        renderer.render(sb, dummyEvent);

        assertEquals("StringBuilder content should remain unchanged",
                     "initial content", sb.toString());
    }

    /**
     * Verify that an empty {@link StringBuilder} stays empty after rendering.
     */
    @Test
    public void testRenderWithEmptyStringBuilder() {
        StringBuilder sb = new StringBuilder();
        Object dummyEvent = new Object();

        renderer.render(sb, dummyEvent);

        assertEquals("Empty StringBuilder should stay empty", "", sb.toString());
    }

    /**
     * Verify that passing {@code null} as the {@link StringBuilder} does not
     * cause a {@link NullPointerException}.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        Object dummyEvent = new Object();

        // The method is a no‑op; it should simply return without throwing.
        try {
            renderer.render(null, dummyEvent);
        } catch (Exception e) {
            fail("render(null, event) should not throw, but threw: " + e);
        }
    }

    /**
     * Verify that passing {@code null} as the event does not cause any exception.
     */
    @Test
    public void testRenderWithNullEvent() {
        StringBuilder sb = new StringBuilder("content");

        try {
            renderer.render(sb, null);
        } catch (Exception e) {
            fail("render(sbuf, null) should not throw, but threw: " + e);
        }

        // Ensure the StringBuilder is still unchanged.
        assertEquals("StringBuilder content should remain unchanged when event is null",
                     "content", sb.toString());
    }

    /**
     * Verify that both arguments being {@code null} is safely handled.
     */
    @Test
    public void testRenderWithBothNull() {
        try {
            renderer.render(null, null);
        } catch (Exception e) {
            fail("render(null, null) should not throw, but threw: " + e);
        }
    }

    /**
     * Verify idempotency: multiple consecutive calls do not alter the StringBuilder.
     */
    @Test
    public void testRenderMultipleInvocationsIdempotent() {
        StringBuilder sb = new StringBuilder("stable");
        Object dummyEvent = new Object();

        for (int i = 0; i < 5; i++) {
            renderer.render(sb, dummyEvent);
        }

        assertEquals("StringBuilder should remain unchanged after multiple render calls",
                     "stable", sb.toString());
    }
}
