package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_STest {

    /**
     * Verifies that {@code setContextForConverters} walks the linked list of converters
     * and invokes {@code setContext} on each element. The test also checks that a
     * {@code null} head does not cause a NPE.
     */
    @Test
    public void testSetContextForConverters() {
        // Arrange --------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // three concrete converters that record the context they receive
        TestConverter c1 = new TestConverter();
        TestConverter c2 = new TestConverter();
        TestConverter c3 = new TestConverter();

        // link them: c1 -> c2 -> c3
        c1.setNext(c2);
        c2.setNext(c3);
        // c3.next stays null

        // Act ------------------------------------------------------------------
        // normal case: non‑null head
        ConverterUtil.setContextForConverters(mockContext, c1);

        // Assert ---------------------------------------------------------------
        assertThat("c1 should have received the context", c1.receivedContext, Matchers.sameInstance(mockContext));
        assertThat("c2 should have received the context", c2.receivedContext, Matchers.sameInstance(mockContext));
        assertThat("c3 should have received the context", c3.receivedContext, Matchers.sameInstance(mockContext));

        // Also verify that a null head is tolerated (no exception thrown)
        try {
            ConverterUtil.setContextForConverters(mockContext, null);
        } catch (Exception e) {
            fail("Calling setContextForConverters with a null head should not throw, but got: " + e);
        }
    }

    /**
     * Simple concrete implementation of {@link Converter} that records the
     * {@link Context} passed to {@code setContext}.
     */
    private static class TestConverter extends Converter<Object> implements ContextAware {
        Context receivedContext;

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public String convert(Object event) {
            return "";
        }

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            // delegate to the base implementation so internal state stays consistent
            super.setContext(context);
        }
    }
}
