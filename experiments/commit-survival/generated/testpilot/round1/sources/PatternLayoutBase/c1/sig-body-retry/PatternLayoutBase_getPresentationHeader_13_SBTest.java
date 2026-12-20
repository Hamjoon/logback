package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeader_13_SBTest {

    /**
     * Minimal concrete subclass of the abstract {@link PatternLayoutBase}.
     * It provides the required {@code getDefaultConverterMap()} implementation.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No custom converters needed for the test – return an empty map.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetPresentationHeader() throws Exception {
        TestPatternLayout layout = new TestPatternLayout();

        // ----- Branch 1: outputPatternAsHeader == true -----
        layout.setPattern("myPattern");
        layout.setOutputPatternAsHeader(true);
        // Expected: line‑separator prefix + the pattern string
        String expectedHeader = CoreConstants.LINE_SEPARATOR + "myPattern";
        assertEquals("When outputPatternAsHeader is true, header should be prefix + pattern",
                expectedHeader, layout.getPresentationHeader());

        // ----- Branch 2: outputPatternAsHeader == false -----
        layout.setOutputPatternAsHeader(false);

        // The super class (LayoutBase) stores the header in a private field named "header".
        // Some Logback versions expose a public setHeader(..) method, others do not.
        // To keep the test version‑independent we set the field via reflection.
        Field headerField = LayoutBase.class.getDeclaredField("header");
        headerField.setAccessible(true);
        headerField.set(layout, "myHeader");

        assertEquals("When outputPatternAsHeader is false, header should be the super header",
                "myHeader", layout.getPresentationHeader());
    }
}
