package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.HashMap;

public class PatternLayoutBase_getPresentationHeader_13_SBTest {

    @Test
    public void testGetPresentationHeader() {
        // concrete instance of the abstract class
        TestPatternLayout layout = new TestPatternLayout();

        // set a known pattern
        layout.setPattern("myPattern");

        // -------------------------------------------------
        // When outputPatternAsHeader is true we expect the
        // header to be the prefix concatenated with the pattern.
        // -------------------------------------------------
        layout.setOutputPatternAsHeader(true);
        String header = layout.getPresentationHeader();

        assertNotNull("Header should not be null when outputPatternAsHeader is true", header);
        // the header must start with the prefix defined by the base class
        assertTrue("Header should start with the presentation header prefix",
                header.startsWith(layout.getPresentationHeaderPrefix()));
        // and it must contain the pattern we set
        assertThat(header, Matchers.containsString("myPattern"));

        // -------------------------------------------------
        // When outputPatternAsHeader is false the method should
        // delegate to the super implementation which returns null.
        // -------------------------------------------------
        layout.setOutputPatternAsHeader(false);
        String headerWhenFalse = layout.getPresentationHeader();

        assertNull("Header should be null when outputPatternAsHeader is false", headerWhenFalse);
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     * The generic type is {@code String} and the {@code doLayout} method simply
     * returns an empty string because the layout logic itself is irrelevant for
     * the {@code getPresentationHeader} test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No custom converters needed for this test
            return new HashMap<>();
        }
    }
}
