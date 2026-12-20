package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NOPThrowableRenderer_render_1_SBTest {

    @Test
    public void testRender() {
        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial-content");
        // Create the renderer instance
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Call render with a non‑null event; the method should do nothing
        renderer.render(sb, new Object());

        // Verify that the StringBuilder content is unchanged
        assertEquals("initial-content", sb.toString());

        // The method should also tolerate a null StringBuilder without throwing
        // (since the implementation simply returns)
        try {
            renderer.render(null, new Object());
        } catch (Exception e) {
            fail("render(null, ...) should not throw, but threw: " + e);
        }

        // And it should tolerate a null event as well
        try {
            renderer.render(sb, null);
        } catch (Exception e) {
            fail("render(..., null) should not throw, but threw: " + e);
        }

        // After the null‑event call, the StringBuilder must still be unchanged
        assertEquals("initial-content", sb.toString());
    }
}
