package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that {@code render} does not modify the supplied {@link StringBuilder}
     * when it contains some initial text.
     */
    @Test
    public void renderDoesNotChangeStringBuilderContents() {
        StringBuilder sb = new StringBuilder("initial");
        Object dummyEvent = new Object();

        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        renderer.render(sb, dummyEvent);

        assertEquals("initial", sb.toString());
    }

    /**
     * Verify that an empty {@link StringBuilder} stays empty after rendering.
     */
    @Test
    public void renderOnEmptyStringBuilderLeavesItEmpty() {
        StringBuilder sb = new StringBuilder();
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        renderer.render(sb, "any event");

        assertEquals(0, sb.length());
    }

    /**
     * The implementation does not touch the {@code StringBuilder}, therefore it
     * must tolerate a {@code null} reference without throwing an exception.
     */
    @Test
    public void renderAcceptsNullStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        // No exception should be thrown
        renderer.render(null, "event");
    }

    /**
     * The implementation also tolerates a {@code null} event argument.
     */
    @Test
    public void renderAcceptsNullEvent() {
        StringBuilder sb = new StringBuilder("unchanged");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        renderer.render(sb, null);

        assertEquals("unchanged", sb.toString());
    }

    /**
     * Multiple successive calls must leave the {@link StringBuilder} unchanged.
     */
    @Test
    public void renderMultipleInvocationsLeaveBuilderUnchanged() {
        StringBuilder sb = new StringBuilder("constant");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        for (int i = 0; i < 5; i++) {
            renderer.render(sb, new Object());
        }

        assertEquals("constant", sb.toString());
    }

    /**
     * The renderer can be used through its {@link IThrowableRenderer} interface
     * without altering behaviour.
     */
    @Test
    public void rendererWorksThroughInterfaceReference() {
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("via interface");

        renderer.render(sb, "event");

        assertEquals("via interface", sb.toString());
    }

    /**
     * Verify that the method really returns {@code void} – i.e. there is no
     * observable side‑effect whatsoever.  The test simply ensures the call
     * completes without throwing.
     */
    @Test
    public void renderHasNoSideEffect() {
        StringBuilder sb = new StringBuilder("side‑effect test");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // The call should complete normally
        renderer.render(sb, null);
        renderer.render(sb, sb);
        renderer.render(sb, new Exception());

        // The builder must still contain the original text
        assertThat(sb.toString(), is("side‑effect test"));
    }
}
