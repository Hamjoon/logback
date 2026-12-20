package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setContextForConverters_4_SBDTest {

    /**
     * Simple concrete {@link Converter} implementation that allows us to inspect the
     * {@link Context} that was set on it.
     */
    private static class TestConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null; // not needed for this test
        }

        // start/stop are abstract in the parent hierarchy; provide no‑op implementations
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }
    }

    @Test
    public void testSetContextForConverters() {
        // Mock a Context that will be supplied to the layout
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract PatternLayoutBase
        PatternLayoutBase<String> layout = new PatternLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return null; // not needed for this test
            }

            // The abstract method that must be supplied – an empty map is sufficient for the test
            @Override
            protected Map<String, String> getDefaultConverterMap() {
                return Collections.emptyMap();
            }
        };
        // Attach the mocked context to the layout
        layout.setContext(mockContext);

        // Create two concrete converters and wire them together (head -> next -> null)
        TestConverter head = new TestConverter();
        TestConverter next = new TestConverter();

        head.setNext(next);
        next.setNext(null);

        // Invoke the protected method under test
        layout.setContextForConverters(head);

        // Verify that each converter received the same Context instance
        assertSame("Head converter should receive the layout's context",
                mockContext, head.getContext());
        assertSame("Next converter should receive the layout's context",
                mockContext, next.getContext());
    }
}
