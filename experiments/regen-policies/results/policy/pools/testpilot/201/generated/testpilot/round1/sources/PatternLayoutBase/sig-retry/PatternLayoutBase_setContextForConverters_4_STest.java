package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_STest {

    /**
     * A concrete {@link PatternLayoutBase} that exposes the protected
     * {@code setContextForConverters} method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return null; // not needed for this test
        }

        /** expose the protected method */
        void exposeSetContextForConverters(Converter<String> head) {
            super.setContextForConverters(head);
        }

        /** required abstract method – we do not need any default converters for this test */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    /** Simple converter that records the {@link Context} it receives. */
    private static class RecordingConverter extends Converter<String> {
        private Context receivedContext;

        @Override
        public void setContext(Context context) {
            this.receivedContext = context;
            // call the super implementation to keep the internal state consistent
            super.setContext(context);
        }

        Context getReceivedContext() {
            return receivedContext;
        }

        @Override
        public String convert(String event) {
            // conversion is irrelevant for this test
            return event;
        }
    }

    /** Composite converter that forwards the context to its child converter. */
    private static class RecordingCompositeConverter extends CompositeConverter<String> {
        private final RecordingConverter child = new RecordingConverter();

        @Override
        protected String transform(String event, String in) {
            return in; // not used in this test
        }

        @Override
        public void start() {
            // ensure the child is linked before start
            setChildConverter(child);
            super.start();
        }

        RecordingConverter getChild() {
            return child;
        }

        @Override
        public String convert(String event) {
            // conversion is irrelevant for this test
            return event;
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Build a chain: head -> composite -> (child)
        RecordingConverter head = new RecordingConverter();
        RecordingCompositeConverter composite = new RecordingCompositeConverter();
        head.setNext(composite); // link head to composite

        // Prepare layout and assign the mock context
        TestPatternLayout layout = new TestPatternLayout();
        layout.setContext(mockContext);

        // Invoke the method under test
        layout.exposeSetContextForConverters(head);

        // Verify that the head received the context
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getReceivedContext());

        // Verify that the composite itself received the context (via super.setContext)
        assertSame("Composite converter should receive the layout's context",
                mockContext, composite.getContext());

        // Verify that the child of the composite also received the context
        assertSame("Child of composite should receive the layout's context",
                mockContext, composite.getChild().getReceivedContext());
    }
}
