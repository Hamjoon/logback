package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that the {@code render} method does not modify the supplied
     * {@link StringBuilder} when both arguments are non‑null.
     */
    @Test
    public void render_WithNonNullArguments_DoesNotChangeStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial");
        Object event = new Object();

        renderer.render(sb, event);

        assertThat(sb.toString(), is("initial"));
    }

    /**
     * The implementation is a no‑op, therefore passing a {@code null}
     * {@link StringBuilder} must not cause a {@link NullPointerException}
     * or any other exception.
     */
    @Test
    public void render_WithNullStringBuilder_DoesNotThrow() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = null;
        Object event = new Object();

        // No exception should be thrown
        renderer.render(sb, event);
    }

    /**
     * Passing a {@code null} event object must also be safe because the
     * method does not dereference the event.
     */
    @Test
    public void render_WithNullEvent_DoesNotThrow() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("unchanged");
        Object event = null;

        renderer.render(sb, event);

        assertThat(sb.toString(), is("unchanged"));
    }

    /**
     * Both arguments {@code null} should be accepted without error.
     */
    @Test
    public void render_WithBothArgumentsNull_DoesNotThrow() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Neither argument is used – the call must succeed
        renderer.render(null, null);
    }

    /**
     * Re‑invoking {@code render} multiple times must keep the {@link StringBuilder}
     * unchanged after each call.
     */
    @Test
    public void render_MultipleInvocations_LeavesStringBuilderUnchanged() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("stable");
        Object event = new Object();

        for (int i = 0; i < 5; i++) {
            renderer.render(sb, event);
            assertThat(sb.toString(), is("stable"));
        }
    }
}
