package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that the renderer does not alter a non‑empty StringBuilder.
     */
    @Test
    public void renderLeavesStringBuilderUnchanged() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial content");
        String expected = sb.toString();

        // Act
        renderer.render(sb, new Object());

        // Assert
        assertThat("StringBuilder content must stay the same after render",
                sb.toString(), is(expected));
        assertThat("StringBuilder length must stay the same after render",
                sb.length(), is(expected.length()));
    }

    /**
     * Verify that the renderer can be called with a null StringBuilder
     * without throwing any exception.
     */
    @Test
    public void renderAcceptsNullStringBuilder() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Act & Assert
        try {
            renderer.render(null, new Object());
        } catch (Exception e) {
            fail("render should not throw when StringBuilder is null, but threw: " + e);
        }
    }

    /**
     * Verify that the renderer can be called with a null event
     * without throwing any exception.
     */
    @Test
    public void renderAcceptsNullEvent() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("some text");

        // Act & Assert
        try {
            renderer.render(sb, null);
        } catch (Exception e) {
            fail("render should not throw when event is null, but threw: " + e);
        }

        // Ensure the StringBuilder is still unchanged
        assertThat(sb.toString(), is("some text"));
    }

    /**
     * Verify that calling render repeatedly does not accumulate any side effects.
     */
    @Test
    public void multipleInvocationsAreIdempotent() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("base");
        String expected = sb.toString();
        Object event = new Object();

        // Act
        for (int i = 0; i < 10; i++) {
            renderer.render(sb, event);
        }

        // Assert
        assertThat(sb.toString(), is(expected));
    }

    /**
     * Verify that the renderer works with a very large StringBuilder.
     * This checks that no hidden buffer manipulation occurs.
     */
    @Test
    public void renderDoesNotTouchLargeStringBuilder() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("x");
        }
        String before = sb.toString();

        // Act
        renderer.render(sb, new Object());

        // Assert
        assertThat(sb.toString(), is(before));
        assertThat(sb.length(), is(10_000));
    }

    /**
     * Verify that the renderer instance is stateless – two different instances
     * behave identically.
     */
    @Test
    public void differentInstancesBehaveTheSame() {
        // Arrange
        NOPThrowableRenderer renderer1 = new NOPThrowableRenderer();
        NOPThrowableRenderer renderer2 = new NOPThrowableRenderer();

        StringBuilder sb1 = new StringBuilder("data1");
        StringBuilder sb2 = new StringBuilder("data2");

        // Act
        renderer1.render(sb1, new Object());
        renderer2.render(sb2, new Object());

        // Assert
        assertThat(sb1.toString(), is("data1"));
        assertThat(sb2.toString(), is("data2"));
    }
}
