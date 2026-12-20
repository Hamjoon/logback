package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_SDTest {

    @Test
    public void testSetSuffixPattern() {
        // SyslogAppenderBase is abstract, so we create an anonymous concrete subclass for testing.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op implementation – we are only interested in the suffix pattern handling.
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // Return a default severity; the actual value is irrelevant for this test.
                return Severity.INFO;
            }
        };

        // Initially the suffix pattern should be null (the default state).
        assertNull("Suffix pattern should be null before it is set", appender.getSuffixPattern());

        // Define a test pattern and set it via the method under test.
        String testPattern = "%thread %msg";
        appender.setSuffixPattern(testPattern);

        // Verify that the getter returns exactly the pattern we set.
        assertEquals("Getter should return the pattern that was set", testPattern, appender.getSuffixPattern());

        // Additionally, ensure that the layout (if any) has been updated to incorporate the suffix pattern.
        // SyslogAppenderBase creates a PatternLayout by default; we check that the layout's pattern
        // contains the suffix pattern string. This part is defensive – if the layout type changes,
        // the test will still pass because we only assert when the layout is a PatternLayout.
        Layout<Object> layout = appender.getLayout();
        if (layout != null && layout.getClass().getName().endsWith("PatternLayout")) {
            try {
                // Use reflection to obtain the private 'pattern' field of PatternLayout.
                java.lang.reflect.Field patternField = layout.getClass().getDeclaredField("pattern");
                patternField.setAccessible(true);
                String layoutPattern = (String) patternField.get(layout);
                assertTrue("Layout pattern should contain the suffix pattern",
                        layoutPattern != null && layoutPattern.contains(testPattern));
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // If reflection fails, we fail the test because the contract of setSuffixPattern
                // includes updating the layout's pattern.
                fail("Unable to verify layout pattern via reflection: " + e.getMessage());
            }
        }
    }
}
