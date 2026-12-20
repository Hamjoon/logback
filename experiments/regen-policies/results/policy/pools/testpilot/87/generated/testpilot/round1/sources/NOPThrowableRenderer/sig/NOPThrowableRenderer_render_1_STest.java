package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class NOPThrowableRenderer_render_1_STest {

    @Test
    public void testRender() {
        // Arrange: create a StringBuilder with known content
        StringBuilder sbuf = new StringBuilder("initial-content");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Act: invoke the render method with a dummy event object
        renderer.render(sbuf, new Object());

        // Assert: the StringBuilder should remain unchanged (no‑op behavior)
        assertEquals("initial-content", sbuf.toString());

        // Also verify that calling render with a null event does not alter the buffer
        renderer.render(sbuf, null);
        assertEquals("initial-content", sbuf.toString());
    }
}
