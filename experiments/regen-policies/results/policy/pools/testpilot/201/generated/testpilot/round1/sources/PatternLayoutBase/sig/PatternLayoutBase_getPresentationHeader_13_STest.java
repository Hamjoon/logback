package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeader_13_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} so that we can
     * instantiate it and exercise {@code getPresentationHeader()}.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // No real formatting needed for this test.
            return event;
        }
    }

    @Test
    public void testGetPresentationHeader() {
        // Arrange: create a layout instance and give it a context.
        DummyPatternLayout layout = new DummyPatternLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);

        // By default no header pattern has been set, so the presentation header must be null.
        assertNull("Presentation header should be null before any header pattern is set",
                layout.getPresentationHeader());

        // Act: set a header pattern and start the layout (which triggers internal compilation).
        String headerPattern = "HEADER-%msg";
        layout.setHeaderPattern(headerPattern);
        layout.start();

        // Assert: after starting, the presentation header should be exactly the pattern we set.
        assertEquals("Presentation header should match the pattern supplied via setHeaderPattern",
                headerPattern, layout.getPresentationHeader());

        // Clean‑up.
        layout.stop();
    }
}
