package ch.qos.logback.core.html;

import ch.qos.logback.core.html.NOPThrowableRenderer;
import ch.qos.logback.core.html.IThrowableRenderer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link NOPThrowableRenderer}.
 *
 * The class under test implements {@link IThrowableRenderer} and its {@code render}
 * method is a no‑operation. The tests therefore verify that invoking {@code render}
 * does not mutate the supplied {@link StringBuilder}, does not throw for null
 * arguments, and behaves consistently across multiple invocations.
 */
public class NOPThrowableRendererTest {

    /**
     * Verify that {@code render} leaves a non‑empty {@link StringBuilder} unchanged.
     */
    @Test
    public void renderDoesNotModifyNonEmptyStringBuilder() {
        // Arrange
        StringBuilder sb = new StringBuilder("initial content");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        Object dummyEvent = new Object();

        // Act
        renderer.render(sb, dummyEvent);

        // Assert
        assertEquals("initial content", sb.toString());
    }

    /**
     * Verify that {@code render} leaves an empty {@link StringBuilder} unchanged.
     */
    @Test
    public void renderDoesNotModifyEmptyStringBuilder() {
        // Arrange
        StringBuilder sb = new StringBuilder();
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        Object dummyEvent = new Object();

        // Act
        renderer.render(sb, dummyEvent);

        // Assert
        assertEquals(0, sb.length());
    }

    /**
     * Verify that calling {@code render} with a {@code null} {@link StringBuilder}
     * does not throw an exception (the method does not dereference the buffer).
     */
    @Test
    public void renderAcceptsNullStringBuilder() {
        // Arrange
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        Object dummyEvent = new Object();

        // Act & Assert – no exception should be thrown
        try {
            renderer.render(null, dummyEvent);
        } catch (Exception e) {
            fail("render(null, event) should not throw, but threw: " + e);
        }
    }

    /**
     * Verify that calling {@code render} with a {@code null} event does not throw
     * and does not affect the {@link StringBuilder}.
     */
    @Test
    public void renderAcceptsNullEvent() {
        // Arrange
        StringBuilder sb = new StringBuilder("unchanged");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, null);

        // Assert
        assertEquals("unchanged", sb.toString());
    }

    /**
     * Verify that repeated invocations of {@code render} are idempotent and
     * leave the {@link StringBuilder} unchanged each time.
     */
    @Test
    public void renderIsIdempotentAcrossMultipleCalls() {
        // Arrange
        StringBuilder sb = new StringBuilder("stable");
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();
        Object event1 = "event1";
        Object event2 = 12345;

        // Act
        renderer.render(sb, event1);
        renderer.render(sb, event2);
        renderer.render(sb, null);
        renderer.render(sb, new Object());

        // Assert
        assertEquals("stable", sb.toString());
    }

    /**
     * Verify that the renderer can be used via its interface type without
     * altering behaviour.
     */
    @Test
    public void renderThroughInterfaceReferenceHasNoEffect() {
        // Arrange
        IThrowableRenderer<Object> renderer = new NOPThrowableRenderer();
        StringBuilder sb = new StringBuilder("interface test");
        Object event = new Object();

        // Act
        renderer.render(sb, event);

        // Assert
        assertEquals("interface test", sb.toString());
    }

    /**
     * Verify that the renderer does not modify the event object passed to it.
     * Since the method is a no‑op, the event should remain equal to the original reference.
     */
    @Test
    public void renderDoesNotAlterEventObject() {
        // Arrange
        class Dummy {
            int value = 42;
        }
        Dummy event = new Dummy();
        StringBuilder sb = new StringBuilder();
        NOPThrowableRenderer renderer = new NOPThrowableRenderer();

        // Act
        renderer.render(sb, event);

        // Assert
        assertEquals(42, event.value);
        // also ensure the reference is unchanged
        assertSame(event, event);
    }
}
