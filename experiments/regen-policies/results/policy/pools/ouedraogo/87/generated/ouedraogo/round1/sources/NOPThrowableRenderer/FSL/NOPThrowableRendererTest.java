package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class NOPThrowableRendererTest {

    @Test
    public void renderDoesNotModifyStringBuilderWhenBothArgumentsNonNull() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("original");
        Object event = new Object();

        renderer.render(sb, event);

        assertEquals("original", sb.toString());
    }

    @Test
    public void renderLeavesEmptyStringBuilderUnchanged() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        renderer.render(sb, new Object());
        assertEquals("", sb.toString());
    }

    @Test
    public void renderAcceptsNullStringBuilderWithoutException() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        // Should not throw NullPointerException
        renderer.render(null, new Object());
        // No assertion needed; test passes if no exception is thrown.
    }

    @Test
    public void renderAcceptsNullEventWithoutException() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("data");
        renderer.render(sb, null);
        assertEquals("data", sb.toString());
    }

    @Test
    public void renderAcceptsBothArgumentsNullWithoutException() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        // Neither argument is required; should complete silently.
        renderer.render(null, null);
    }

    @Test
    public void renderDoesNotChangeStringBuilderReference() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("content");
        StringBuilder before = sb;
        renderer.render(sb, "any");
        assertSame(before, sb);
    }
}
