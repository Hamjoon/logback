package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRenderer_render_1_STest {

    @Test
    public void testRender() {
        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial-content");
        // Create the renderer under test
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Invoke render with a non‑null event object
        renderer.render(sb, new Object());
        // The renderer is a no‑op, so the StringBuilder must remain unchanged
        assertEquals("initial-content", sb.toString());

        // Invoke render with a null event object – still a no‑op
        renderer.render(sb, null);
        // Verify that the content is still untouched
        assertEquals("initial-content", sb.toString());
    }
}
