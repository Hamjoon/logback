package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRenderer_render_1_STest {

    @Test
    public void testRender() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial");

        // Call render with a non‑null event object
        renderer.render(sb, new Object());
        // The NOP renderer must not modify the StringBuilder
        assertEquals("initial", sb.toString());

        // Call render with a null event object
        renderer.render(sb, null);
        // The StringBuilder should still be unchanged
        assertEquals("initial", sb.toString());
    }
}
