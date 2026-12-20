package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 */
public class PatternLayoutEncoderBase_setLayout_7_STest {

    // Concrete encoder needed because PatternLayoutEncoderBase is abstract.
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }
    }

    // Minimal concrete PatternLayoutBase implementation to capture the pattern set.
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        private String patternSet;

        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        @Override
        public void setPattern(String pattern) {
            super.setPattern(pattern);
            this.patternSet = pattern;
        }

        public String getPatternSet() {
            return patternSet;
        }

        // Required abstract method from PatternLayoutBase.
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // For the purpose of this test an empty map is sufficient.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetLayout() {
        // 1. Verify that a plain Layout is stored correctly.
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        TestEncoder encoder = new TestEncoder();

        encoder.setLayout(mockLayout);
        // LayoutWrappingEncoder provides getLayout()
        Layout<Object> retrieved = ((LayoutWrappingEncoder<Object>) encoder).getLayout();
        assertSame("The layout set should be the same instance returned by getLayout()", mockLayout, retrieved);

        // 2. Verify that when the layout is a PatternLayoutBase, the pattern is propagated.
        DummyPatternLayout patternLayout = new DummyPatternLayout();
        String expectedPattern = "myPattern-%msg%n";
        encoder.setPattern(expectedPattern);
        encoder.setLayout(patternLayout);

        // The encoder should now hold the DummyPatternLayout instance.
        Layout<Object> retrievedPatternLayout = ((LayoutWrappingEncoder<Object>) encoder).getLayout();
        assertSame("Encoder should hold the DummyPatternLayout instance", patternLayout, retrievedPatternLayout);

        // The DummyPatternLayout should have received the pattern via setLayout().
        assertEquals("Pattern should be propagated to the PatternLayoutBase implementation",
                expectedPattern, patternLayout.getPatternSet());
    }
}
