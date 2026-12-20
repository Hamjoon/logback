package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeader_13_STest {

    /**
     * Verifies the contract of {@link PatternLayoutBase#getPresentationHeader()}:
     * <ul>
     *   <li>When {@code outputPatternAsHeader} is {@code false} (the default), the method returns {@code null}.</li>
     *   <li>When {@code outputPatternAsHeader} is set to {@code true}, the method returns the current pattern string.</li>
     *   <li>The returned header reflects any subsequent changes to the pattern.</li>
     * </ul>
     */
    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of the abstract PatternLayoutBase
        TestPatternLayout layout = new TestPatternLayout();

        // 1. Default behaviour – header should be null
        layout.setPattern("%msg%n");
        assertNull("Header must be null when outputPatternAsHeader is false", layout.getPresentationHeader());

        // 2. Enable header output – header must equal the pattern
        layout.setOutputPatternAsHeader(true);
        assertEquals("Header must match the pattern when outputPatternAsHeader is true",
                "%msg%n", layout.getPresentationHeader());

        // 3. Change the pattern after enabling header – header must reflect the new pattern
        layout.setPattern("%d %-5level %msg%n");
        assertEquals("Header must reflect the updated pattern",
                "%d %-5level %msg%n", layout.getPresentationHeader());
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     * The generic type is {@code Object} because the layout is not used to format any event in this test.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for the header tests
            return null;
        }

        @Override
        public void start() {
            // No‑op – we do not need the full start‑up sequence for this test
        }

        @Override
        public void stop() {
            // No‑op
        }

        @Override
        public boolean isStarted() {
            // Pretend the layout is started so that any internal checks that rely on this flag pass
            return true;
        }

        @Override
        public void setContext(Context context) {
            // No‑op – context is irrelevant for header logic
        }

        /**
         * Provides a (possibly empty) map of default converters. For the purpose of this test
         * an empty map is sufficient because we never invoke the conversion machinery.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }
}
