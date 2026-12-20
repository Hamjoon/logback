package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that the {@code render} method does not modify the supplied {@link StringBuilder}
     * regardless of the content already present.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        // Arrange
        StringBuilder sb = new StringBuilder("initial-content");
        Object dummyEvent = new Object(); // any non‑null event
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, dummyEvent);

        // Assert
        assertThat("StringBuilder content must remain unchanged after render",
                sb.toString(), is("initial-content"));
    }

    /**
     * The implementation should be a no‑op even when both arguments are {@code null}.
     * This test ensures no {@link NullPointerException} (or any other exception) is thrown.
     */
    @Test
    public void testRenderAcceptsNullParameters() {
        // Arrange
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act & Assert
        try {
            renderer.render(null, null);
        } catch (Exception e) {
            fail("render(null, null) should not throw, but threw: " + e);
        }
    }

    /**
     * Repeated invocations must leave the {@link StringBuilder} untouched each time.
     */
    @Test
    public void testRenderIsIdempotent() {
        // Arrange
        StringBuilder sb = new StringBuilder("stable");
        Object event = "some event";
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, event);
        renderer.render(sb, event);
        renderer.render(sb, event);

        // Assert
        assertThat(sb.toString(), is("stable"));
    }
}
