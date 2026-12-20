package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.ConverterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_STest {

    /**
     * Verifies that the supplied {@link Context} is propagated to every
     * {@link Converter} in the linked list and that the method safely handles a
     * {@code null} head.
     */
    @Test
    public void testSetContextForConverters() {
        // --------------------------------------------------------------------
        // Arrange – create a mock Context and a small chain of concrete
        // Converter instances that record the Context they receive.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        TestConverter head = new TestConverter();
        TestConverter middle = new TestConverter();
        TestConverter tail = new TestConverter();

        // Build the linked list: head -> middle -> tail -> null
        head.setNext(middle);
        middle.setNext(tail);
        tail.setNext(null);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        ConverterUtil.setContextForConverters(mockContext, head);

        // --------------------------------------------------------------------
        // Assert – each converter must have received the same Context instance.
        // --------------------------------------------------------------------
        assertSame("Head converter should receive the supplied context",
                mockContext, head.getReceivedContext());
        assertSame("Middle converter should receive the supplied context",
                mockContext, middle.getReceivedContext());
        assertSame("Tail converter should receive the supplied context",
                mockContext, tail.getReceivedContext());

        // --------------------------------------------------------------------
        // Additional check: calling the method with a null head must not throw.
        // --------------------------------------------------------------------
        try {
            ConverterUtil.setContextForConverters(mockContext, null);
        } catch (Exception e) {
            fail("Method should gracefully handle a null head, but threw: " + e);
        }
    }

    /**
     * Minimal concrete implementation of {@link Converter} that records the
     * Context passed to {@link #setContext(Context)}.
     */
    private static class TestConverter extends Converter<Object> {
        private Context receivedContext;

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        @Override
        public String convert(Object event) {
            return null; // Not used in this test
        }

        // NOTE: No @Override annotation to stay compatible with all Logback versions.
        public void setContext(Context context) {
            this.receivedContext = context;
            // Intentionally not calling super.setContext(context) to avoid
            // compilation issues on older Logback releases where the method
            // might not be present or have a different visibility.
        }

        Context getReceivedContext() {
            return receivedContext;
        }
    }
}
