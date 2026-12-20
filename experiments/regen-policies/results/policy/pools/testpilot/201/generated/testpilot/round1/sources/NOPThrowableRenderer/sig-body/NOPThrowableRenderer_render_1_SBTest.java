package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NOPThrowableRenderer_render_1_SBTest {

    @Test
    public void testRender() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial");
        // Call render with a non‑null event
        renderer.render(sb, new Object());
        // The renderer is a no‑op, so the StringBuilder must remain unchanged
        assertEquals("initial", sb.toString());

        // Call render with a null event – still a no‑op
        renderer.render(sb, null);
        assertEquals("initial", sb.toString());

        // Call render with a null StringBuilder – should not throw any exception
        // (the method does nothing, so a null target is acceptable)
        renderer.render(null, new Object());
        // No assertion needed; the test will fail if an exception is thrown
    }
}
