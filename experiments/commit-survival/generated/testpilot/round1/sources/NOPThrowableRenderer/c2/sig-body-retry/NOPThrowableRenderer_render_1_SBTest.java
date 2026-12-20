package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRenderer_render_1_SBTest {

    @Test
    public void testRender() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Normal usage – the StringBuilder must stay unchanged
        StringBuilder sb = new StringBuilder("initial");
        Object event = new Object();
        renderer.render(sb, event);
        assertEquals("initial", sb.toString());

        // Null event – still must not modify the buffer
        StringBuilder sb2 = new StringBuilder("data");
        renderer.render(sb2, null);
        assertEquals("data", sb2.toString());

        // Null StringBuilder – the implementation is a no‑op and must not throw
        // any exception. The call is simply exercised to ensure it does not fail.
        renderer.render(null, event);
    }
}
