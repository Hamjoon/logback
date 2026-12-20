package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRenderer_render_1_SBTest {

    @Test
    public void testRender() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial");
        Object event = new Object();

        // Act
        renderer.render(sb, event);

        // Assert – the StringBuilder must remain unchanged
        assertEquals("initial", sb.toString());

        // Additional check: NOPThrowableRenderer.render should safely handle a null StringBuilder
        // It must not throw any exception.
        try {
            renderer.render(null, event);
        } catch (Exception e) {
            fail("NOPThrowableRenderer.render should not throw an exception when sb is null, but threw: " + e);
        }
    }
}
