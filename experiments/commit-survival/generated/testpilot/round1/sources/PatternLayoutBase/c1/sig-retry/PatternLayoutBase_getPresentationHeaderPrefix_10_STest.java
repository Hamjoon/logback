package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

public class PatternLayoutBase_getPresentationHeaderPrefix_10_STest {

    // Concrete subclass that provides the required abstract method
    private static class TestLayout extends PatternLayoutBase<Object> {

        @Override
        public Map<String, String> getDefaultConverterMap() {
            // No converters needed for this test
            return Collections.emptyMap();
        }

        String callGetPresentationHeaderPrefix() {
            return getPresentationHeaderPrefix();
        }
    }

    @Test
    public void testGetPresentationHeaderPrefix() {
        TestLayout layout = new TestLayout();
        layout.setContext(new ContextBase());

        // Default: outputPatternAsHeader is false → empty prefix
        assertEquals("When outputPatternAsHeader is false the prefix should be empty",
                "", layout.callGetPresentationHeaderPrefix());

        // Enable header output and verify the expected prefix
        layout.setOutputPatternAsHeader(true);
        String expected = CoreConstants.LINE_SEPARATOR
                + "HEADER"
                + CoreConstants.LINE_SEPARATOR;
        assertEquals("When outputPatternAsHeader is true the prefix should contain line separators and the HEADER token",
                expected, layout.callGetPresentationHeaderPrefix());
    }
}
