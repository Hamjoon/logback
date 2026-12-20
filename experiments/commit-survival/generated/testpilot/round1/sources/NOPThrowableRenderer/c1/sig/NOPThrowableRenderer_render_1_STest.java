package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRenderer_render_1_STest {

    @Test
    public void testRender() {
        // Arrange: create a renderer and a StringBuilder with known content
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial");

        // Act: invoke render with a non‑null event (the event is ignored)
        Object dummyEvent = new Object();
        renderer.render(sb, dummyEvent);

        // Assert: the StringBuilder must remain unchanged
        assertEquals("initial", sb.toString());

        // Act again with a null event – the renderer should still be a no‑op
        renderer.render(sb, null);

        // Assert: still unchanged
        assertEquals("initial", sb.toString());
    }
}
