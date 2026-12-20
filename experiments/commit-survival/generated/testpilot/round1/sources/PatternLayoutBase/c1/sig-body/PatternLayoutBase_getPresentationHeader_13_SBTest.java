package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeader_13_SBTest {

    // Minimal concrete subclass of the abstract PatternLayoutBase
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetPresentationHeader() {
        TestPatternLayout layout = new TestPatternLayout();

        // ----- Branch 1: outputPatternAsHeader == true -----
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        // Expected: prefix (line separator) + pattern
        String expectedHeader = CoreConstants.LINE_SEPARATOR + "myPattern";
        assertEquals("When outputPatternAsHeader is true, header should be prefix + pattern",
                expectedHeader, layout.getPresentationHeader());

        // ----- Branch 2: outputPatternAsHeader == false -----
        layout.setOutputPatternAsHeader(false);
        layout.setHeader("myHeader");
        assertEquals("When outputPatternAsHeader is false, header should be the super header",
                "myHeader", layout.getPresentationHeader());
    }
}
