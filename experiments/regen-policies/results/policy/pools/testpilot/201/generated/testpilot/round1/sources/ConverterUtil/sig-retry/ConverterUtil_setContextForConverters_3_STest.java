package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConverterUtil#setContextForConverters(Context, Converter)}.
 */
public class ConverterUtil_setContextForConverters_3_STest {

    /**
     * Verifies that {@code setContextForConverters} walks the linked list of converters
     * and invokes {@code setContext} on each element. Also checks that a {@code null}
     * head does not cause any exception.
     */
    @Test
    public void testSetContextForConverters() {
        // Arrange: create a mock Context and a chain of three converters.
        Context mockContext = Mockito.mock(Context.class);

        TestConverter c1 = new TestConverter();
        TestConverter c2 = new TestConverter();
        TestConverter c3 = new TestConverter();

        // Build the linked list: c1 -> c2 -> c3
        c1.setNext(c2);
        c2.setNext(c3);

        // Act: apply the utility method.
        ConverterUtil.setContextForConverters(mockContext, c1);

        // Assert: each converter should have received the context.
        assertTrue("c1 should have its context set", c1.contextSet);
        assertTrue("c2 should have its context set", c2.contextSet);
        assertTrue("c3 should have its context set", c3.contextSet);

        // The stored context inside each converter must be the mock we passed.
        assertSame("c1 should hold the supplied context", mockContext, c1.getContext());
        assertSame("c2 should hold the supplied context", mockContext, c2.getContext());
        assertSame("c3 should hold the supplied context", mockContext, c3.getContext());

        // Also verify that a null head does not throw an exception.
        // (No assertion needed – the call must simply complete.)
        ConverterUtil.setContextForConverters(mockContext, null);
    }

    /**
     * Simple concrete Converter that records whether {@code setContext} was invoked.
     */
    private static class TestConverter extends Converter<Object> {
        boolean contextSet = false;
        private Context storedContext = null;

        @Override
        public void setContext(Context context) {
            // Record the context and flag that the method was called.
            this.storedContext = context;
            this.contextSet = true;
        }

        /**
         * Expose the context that was set for verification in the test.
         */
        public Context getContext() {
            return storedContext;
        }

        @Override
        protected String convert(Object event) {
            // No conversion needed for this test.
            return null;
        }
    }
}
