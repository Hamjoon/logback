package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import ch.qos.logback.core.html.IThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that the renderer implements the IThrowableRenderer interface for Object.
     */
    @Test
    public void testImplementsInterface() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        assertTrue("Renderer should be an instance of IThrowableRenderer",
                renderer instanceof IThrowableRenderer);
        // The generic type is erased at runtime, but the compile‑time assignment must be possible.
        IThrowableRenderer<Object> typedRenderer = renderer;
        assertNotNull(typedRenderer);
    }

    /**
     * The render method must leave the supplied StringBuilder untouched
     * when both parameters are non‑null.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilderWithNonNullArgs() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial");
        Object event = new Object();

        String before = sb.toString();
        renderer.render(sb, event);
        String after = sb.toString();

        assertEquals("StringBuilder content must remain unchanged after render", before, after);
        assertEquals("StringBuilder length must remain unchanged after render", before.length(), sb.length());
    }

    /**
     * The render method must leave the supplied StringBuilder untouched
     * when the event argument is null.
     */
    @Test
    public void testRenderWithNullEventLeavesStringBuilderUnchanged() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("some text");
        Object event = null;

        String before = sb.toString();
        renderer.render(sb, event);
        String after = sb.toString();

        assertEquals("StringBuilder content must remain unchanged when event is null", before, after);
    }

    /**
     * The render method must leave an empty StringBuilder untouched,
     * regardless of the event argument.
     */
    @Test
    public void testRenderWithEmptyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        Object event = new Object();

        renderer.render(sb, event);
        assertEquals("Empty StringBuilder should stay empty after render", 0, sb.length());
    }

    /**
     * The render method must not throw any exception when the StringBuilder
     * argument itself is null. This is a special contract of the NOP implementation.
     */
    @Test
    public void testRenderAcceptsNullStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = null;
        Object event = new Object();

        try {
            renderer.render(sb, event);
        } catch (Exception e) {
            fail("render should not throw when StringBuilder is null, but threw: " + e);
        }
    }

    /**
     * Both arguments null – the method should still complete silently.
     */
    @Test
    public void testRenderWithBothArgumentsNull() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        try {
            renderer.render(null, null);
        } catch (Exception e) {
            fail("render should not throw when both arguments are null, but threw: " + e);
        }
    }

    /**
     * Verify that repeated invocations do not accumulate any side effects.
     */
    @Test
    public void testRepeatedInvocationsDoNotAccumulateState() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("stable");
        Object event = new Object();

        for (int i = 0; i < 10; i++) {
            renderer.render(sb, event);
        }

        assertEquals("StringBuilder must remain unchanged after multiple renders",
                "stable", sb.toString());
    }
}
