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
 * The {@code NOPThrowableRenderer} is a no‑op implementation of {@link IThrowableRenderer}
 * that is expected to leave the supplied {@link StringBuilder} untouched regardless of the
 * event object passed.  These tests verify that contract under a variety of conditions.
 */
public class NOPThrowableRendererTest {

    /**
     * Verify that calling {@code render} does not modify the content of a non‑empty StringBuilder.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial content");
        Object dummyEvent = new Object();

        renderer.render(sb, dummyEvent);

        assertEquals("StringBuilder content must remain unchanged after render",
                "initial content", sb.toString());
    }

    /**
     * Verify that calling {@code render} with a {@code null} event does not affect the StringBuilder.
     */
    @Test
    public void testRenderWithNullEvent() {
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("unchanged");
        renderer.render(sb, null);
        assertEquals("StringBuilder should stay unchanged when event is null",
                "unchanged", sb.toString());
    }

    /**
     * Verify that passing a {@code null} StringBuilder does not throw an exception.
     * The method contract does not require a non‑null buffer, so a null buffer should be tolerated.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        // The call should simply return without throwing any exception.
        try {
            renderer.render(null, new Object());
        } catch (Exception e) {
            fail("render(null, event) should not throw, but threw: " + e);
        }
    }

    /**
     * Verify that multiple consecutive calls leave the StringBuilder unchanged each time.
     */
    @Test
    public void testRenderMultipleCalls() {
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("base");
        Object event = new Object();

        for (int i = 0; i < 5; i++) {
            renderer.render(sb, event);
            assertEquals("StringBuilder must remain unchanged after call #" + (i + 1),
                    "base", sb.toString());
        }
    }

    /**
     * Verify that each new instance of {@code NOPThrowableRenderer} behaves identically,
     * confirming the implementation is stateless.
     */
    @Test
    public void testRendererIsStateless() {
        StringBuilder sb1 = new StringBuilder("first");
        StringBuilder sb2 = new StringBuilder("second");

        IThrowableRenderer<Object> renderer1 = new NOPThrowableRenderer();
        IThrowableRenderer<Object> renderer2 = new NOPThrowableRenderer();

        renderer1.render(sb1, new Object());
        renderer2.render(sb2, new Object());

        assertThat(sb1.toString(), Matchers.equalTo("first"));
        assertThat(sb2.toString(), Matchers.equalTo("second"));
    }
}
