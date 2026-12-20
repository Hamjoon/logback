package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_STest {

    /**
     * Verifies that {@code setSuffixPattern} updates the internal suffix pattern
     * and, when a {@link PatternLayoutBase} layout is attached, forwards the new
     * pattern to the layout.
     */
    @Test
    public void testSetSuffixPattern() {
        // Create a concrete SyslogAppenderBase instance (the abstract methods are
        // implemented with no‑op behaviour for testing).
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // return a dummy severity – the actual value is irrelevant for this test
                return 0;
            }
        };

        // Mock a PatternLayoutBase to verify interaction.
        @SuppressWarnings("unchecked")
        PatternLayoutBase<Object> mockLayout = Mockito.mock(PatternLayoutBase.class);
        // Attach the mock layout to the appender.
        appender.setLayout(mockLayout);

        // Define a new suffix pattern.
        String newPattern = "CUSTOM_SUFFIX";

        // Invoke the method under test.
        appender.setSuffixPattern(newPattern);

        // 1. The appender's own suffixPattern field must reflect the new value.
        assertThat(appender.getSuffixPattern(), is(equalTo(newPattern)));

        // 2. The layout (if it is a PatternLayoutBase) must receive the new pattern.
        Mockito.verify(mockLayout, Mockito.times(1)).setPattern(newPattern);
    }
}
