package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NOPThrowableRendererTest {

    /**
     * Verify that the public API of NOPThrowableRenderer consists of a single
     * method with the expected signature.
     */
    @Test
    public void testPublicMethodSignature() throws NoSuchMethodException {
        // The class should implement IThrowableRenderer<Object>
        assertTrue(IThrowableRenderer.class.isAssignableFrom(NOPThrowableRenderer.class));

        // The only public method should be: void render(StringBuilder, Object)
        java.lang.reflect.Method method = NOPThrowableRenderer.class.getMethod("render", StringBuilder.class, Object.class);
        assertEquals(void.class, method.getReturnType());
        assertEquals(2, method.getParameterCount());
        assertEquals(StringBuilder.class, method.getParameterTypes()[0]);
        assertEquals(Object.class, method.getParameterTypes()[1]);
    }

    /**
     * Basic functionality test: render must NOT modify the supplied StringBuilder.
     */
    @Test
    public void testRenderDoesNotModifyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("initial content");
        Object event = new Object(); // any non‑null event

        renderer.render(sb, event);

        assertEquals("initial content", sb.toString());
    }

    /**
     * Ensure that calling render with an empty StringBuilder leaves it unchanged.
     */
    @Test
    public void testRenderWithEmptyStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder();
        Object event = new Object();

        renderer.render(sb, event);

        assertEquals("", sb.toString());
    }

    /**
     * Edge case: the StringBuilder argument is null.
     * The method does nothing, so it must not throw a NullPointerException.
     */
    @Test
    public void testRenderWithNullStringBuilder() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = null;
        Object event = new Object();

        // Should not throw any exception
        renderer.render(sb, event);
    }

    /**
     * Edge case: the event argument is null.
     * The method should ignore it and not throw any exception.
     */
    @Test
    public void testRenderWithNullEvent() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("unchanged");
        Object event = null;

        renderer.render(sb, event);

        assertEquals("unchanged", sb.toString());
    }

    /**
     * Edge case: both arguments are null.
     * The method must still complete without throwing.
     */
    @Test
    public void testRenderWithBothArgumentsNull() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Neither argument is used, so no exception should be raised.
        renderer.render(null, null);
    }

    /**
     * Repeated invocations should consistently leave the StringBuilder untouched.
     */
    @Test
    public void testMultipleRenderCalls() {
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("stable");
        Object event = new Object();

        for (int i = 0; i < 10; i++) {
            renderer.render(sb, event);
            assertEquals("stable", sb.toString());
        }
    }
}
