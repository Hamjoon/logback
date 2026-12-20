package ch.qos.logback.core.html;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPThrowableRenderer}.
 *
 * The class under test implements {@link IThrowableRenderer} but deliberately
 * performs no operation in its {@code render} method.  The tests therefore
 * focus on verifying that:
 *
 * <ul>
 *   <li>The method does not modify the supplied {@link StringBuilder}.</li>
 *   <li>No exception is thrown for any combination of {@code null} arguments.</li>
 *   <li>Repeated invocations behave identically.</li>
 * </ul>
 */
public class NOPThrowableRendererTest {

    /**
     * Helper to create a fresh renderer instance.
     */
    private NOPThrowableRenderer createRenderer() {
        return new NOPThrowableRenderer();
    }

    /**
     * The renderer must leave a non‑null {@link StringBuilder} unchanged
     * regardless of the event object supplied.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        NOPThrowableRenderer renderer = createRenderer();

        StringBuilder sb = new StringBuilder("initial");
        Object dummyEvent = new Object();

        // Capture the state before rendering.
        String before = sb.toString();

        renderer.render(sb, dummyEvent);

        // The StringBuilder must remain exactly the same.
        assertEquals("StringBuilder content should be unchanged after render()", before, sb.toString());
    }

    /**
     * Passing {@code null} as the {@link StringBuilder} must not cause a
     * {@link NullPointerException} because the method body does nothing.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        NOPThrowableRenderer renderer = createRenderer();
        Object dummyEvent = new Object();

        // The call should complete without throwing any exception.
        renderer.render(null, dummyEvent);
        // No assertion needed – the test will fail if an exception propagates.
    }

    /**
     * Passing {@code null} as the event argument must not cause any exception.
     */
    @Test
    public void testRenderWithNullEvent() {
        NOPThrowableRenderer renderer = createRenderer();

        StringBuilder sb = new StringBuilder("content");

        // Capture the state before rendering.
        String before = sb.toString();

        renderer.render(sb, null);

        // The StringBuilder must remain unchanged.
        assertEquals("StringBuilder should remain unchanged when event is null", before, sb.toString());
    }

    /**
     * Both arguments {@code null} must be accepted without throwing.
     */
    @Test
    public void testRenderWithBothArgumentsNull() {
        NOPThrowableRenderer renderer = createRenderer();

        // Should not throw any exception.
        renderer.render(null, null);
    }

    /**
     * Repeated invocations with the same mutable {@link StringBuilder}
     * must leave it unchanged after each call.
     */
    @Test
    public void testRenderMultipleInvocations() {
        NOPThrowableRenderer renderer = createRenderer();

        StringBuilder sb = new StringBuilder("stable");
        Object event = new Object();

        String expected = sb.toString();

        for (int i = 0; i < 5; i++) {
            renderer.render(sb, event);
            assertEquals("StringBuilder should stay unchanged after iteration " + i, expected, sb.toString());
        }
    }
}
