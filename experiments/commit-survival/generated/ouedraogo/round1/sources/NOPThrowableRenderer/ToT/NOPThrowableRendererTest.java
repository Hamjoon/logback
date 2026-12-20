package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import ch.qos.logback.core.html.IThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that a normal (non‑null) StringBuilder is left unchanged after rendering.
     */
    @Test
    public void renderLeavesStringBuilderUnchanged() {
        // Arrange
        StringBuilder sb = new StringBuilder("initial content");
        Object event = new Object(); // any event object
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, event);

        // Assert
        assertThat(sb.toString(), is("initial content"));
    }

    /**
     * Verify that calling render with a null StringBuilder does not throw an exception.
     */
    @Test
    public void renderWithNullStringBuilderDoesNotThrow() {
        // Arrange
        StringBuilder sb = null;
        Object event = new Object();
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act & Assert
        try {
            renderer.render(sb, event);
        } catch (Exception e) {
            fail("render should not throw when StringBuilder is null, but threw: " + e);
        }
    }

    /**
     * Verify that calling render with a null event does not modify the StringBuilder.
     */
    @Test
    public void renderWithNullEventLeavesStringBuilderUnchanged() {
        // Arrange
        StringBuilder sb = new StringBuilder("unchanged");
        Object event = null;
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, event);

        // Assert
        assertThat(sb.toString(), is("unchanged"));
    }

    /**
     * Verify that both parameters being null does not cause an exception.
     */
    @Test
    public void renderWithBothParametersNullDoesNotThrow() {
        // Arrange
        StringBuilder sb = null;
        Object event = null;
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act & Assert
        try {
            renderer.render(sb, event);
        } catch (Exception e) {
            fail("render should not throw when both arguments are null, but threw: " + e);
        }
    }

    /**
     * Verify that multiple consecutive calls do not accumulate any data in the StringBuilder.
     */
    @Test
    public void renderMultipleCallsLeaveStringBuilderUnchanged() {
        // Arrange
        StringBuilder sb = new StringBuilder("stable");
        Object event = new Object();
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();

        // Act
        for (int i = 0; i < 5; i++) {
            renderer.render(sb, event);
        }

        // Assert
        assertThat(sb.toString(), is("stable"));
    }
}
