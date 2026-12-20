package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeaderPrefix_10_STest {

    // Simple concrete subclass that exposes the protected method
    private static class TestLayout extends PatternLayoutBase<Object> {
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
                + CoreConstants.HEADER
                + CoreConstants.LINE_SEPARATOR;
        assertEquals("When outputPatternAsHeader is true the prefix should contain line separators and the HEADER token",
                expected, layout.callGetPresentationHeaderPrefix());
    }
}
