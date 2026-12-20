package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * Concrete subclass of {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        @Override
        protected Converter<String> getConverter(String name) {
            // Not needed for this test
            return null;
        }

        /**
         * {@link PatternLayoutBase} requires an implementation of
         * {@code getDefaultConverterMap}. For the purpose of this test an empty
         * map is sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /** expose the protected method */
        void applyContext(Converter<String> head) {
            setContextForConverters(head);
        }
    }

    /**
     * Minimal concrete {@link Converter} implementation that records the
     * {@link Context} it receives via {@code setContext}.
     */
    private static class TestConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            // conversion not required for this test
            return null;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // ------------------------------------------------------------
        // Arrange – create a layout with a mocked Context and a chain
        // of three converters whose context is initially null.
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        TestConverter conv1 = new TestConverter();
        TestConverter conv2 = new TestConverter();
        TestConverter conv3 = new TestConverter();

        // link the converters: conv1 -> conv2 -> conv3
        conv1.setNext(conv2);
        conv2.setNext(conv3);

        // sanity check – before invoking the method the converters have no context
        assertNull(conv1.getContext());
        assertNull(conv2.getContext());
        assertNull(conv3.getContext());

        // ------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper.
        // ------------------------------------------------------------
        layout.applyContext(conv1);

        // ------------------------------------------------------------
        // Assert – each converter in the chain should now hold the layout's context.
        // ------------------------------------------------------------
        assertSame("First converter should receive layout's context", mockContext, conv1.getContext());
        assertSame("Second converter should receive layout's context", mockContext, conv2.getContext());
        assertSame("Third converter should receive layout's context", mockContext, conv3.getContext());

        // ------------------------------------------------------------
        // Additional check – passing a null head must be a no‑op and must not
        // throw any exception.
        // ------------------------------------------------------------
        layout.applyContext(null); // should simply return without error
    }
}
