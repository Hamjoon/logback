package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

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

        /**
         * {@link PatternLayoutBase} requires subclasses to provide a map of default
         * converters. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }

        /**
         * Expose a way to set the header pattern – the protected field
         * {@code headerPattern} exists in {@link PatternLayoutBase} but there is no
         * public setter in the base class.  The concrete {@code PatternLayout}
         * implementation adds such a method; we provide a simple delegating version
         * here so the test can configure the header.
         */
        public void setHeaderPattern(String headerPattern) {
            this.headerPattern = headerPattern;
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
