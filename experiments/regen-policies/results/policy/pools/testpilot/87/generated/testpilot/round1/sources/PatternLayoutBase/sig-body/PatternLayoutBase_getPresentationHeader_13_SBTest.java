package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeader_13_SBTest {

    /**
     * Tests the {@link PatternLayoutBase#getPresentationHeader()} method.
     * <p>
     * The method has two distinct behaviours:
     * <ul>
     *   <li>If {@code outputPatternAsHeader} is {@code true}, the header should be
     *       {@code getPresentationHeaderPrefix() + pattern}.</li>
     *   <li>If {@code outputPatternAsHeader} is {@code false}, the method should
     *       delegate to {@link LayoutBase#getPresentationHeader()}, which returns {@code null}
     *       in the base implementation.</li>
     * </ul>
     * This single test method verifies both branches.
     */
    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        TestPatternLayout layout = new TestPatternLayout();

        // ---- Branch 1: outputPatternAsHeader == true ----
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);

        String header = layout.getPresentationHeader();
        // The expected header is the prefix defined in CoreConstants plus the pattern
        String expectedHeader = CoreConstants.PRESENTATION_HEADER_PREFIX + "myPattern";
        assertEquals("Header should be prefix + pattern when outputPatternAsHeader is true",
                     expectedHeader, header);

        // ---- Branch 2: outputPatternAsHeader == false ----
        layout.setOutputPatternAsHeader(false);
        String headerWhenFalse = layout.getPresentationHeader();
        // LayoutBase#getPresentationHeader() returns null by default
        assertNull("Header should be null when outputPatternAsHeader is false", headerWhenFalse);
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     * All abstract methods are stubbed out because they are irrelevant for the
     * {@code getPresentationHeader()} behaviour.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        protected ch.qos.logback.core.pattern.Converter<Object> getConverter(String name) {
            // Not needed for this test
            return null;
        }
    }
}
