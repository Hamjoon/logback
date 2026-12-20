package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
public class SyslogAppenderBase_setSuffixPattern_17_SDTest {

    /**
     * Verifies that {@code setSuffixPattern} stores the supplied pattern
     * and propagates it to a previously attached {@link Layout}.
     */
    @Test
    public void testSetSuffixPattern() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create a concrete SyslogAppenderBase instance and a mock Layout
        // -----------------------------------------------------------------
        class ConcreteSyslogAppender extends SyslogAppenderBase<Object> {
            @Override
            protected String buildHeader(Object eventObject) {
                return "header";
            }

            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // For the purpose of this test any severity is fine.
                return Severity.INFO;
            }
        }

        ConcreteSyslogAppender appender = new ConcreteSyslogAppender();

        // Use a mock of PatternLayout because it defines setPattern(String)
        @SuppressWarnings("unchecked")
        PatternLayout mockLayout = mock(PatternLayout.class);
        // The layout must be attached before calling setSuffixPattern so that the
        // method can forward the pattern to it.
        appender.setLayout(mockLayout);

        // -----------------------------------------------------------------
        // Act: set a custom suffix pattern
        // -----------------------------------------------------------------
        String customPattern = "%msg%nopex";
        appender.setSuffixPattern(customPattern);

        // -----------------------------------------------------------------
        // Assert 1: the layout received the new pattern via setPattern(...)
        // -----------------------------------------------------------------
        verify(mockLayout, times(1)).setPattern(customPattern);

        // -----------------------------------------------------------------
        // Assert 2: the private field 'suffixPattern' now holds the custom value
        // -----------------------------------------------------------------
        Field suffixPatternField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixPatternField.setAccessible(true);
        Object fieldValue = suffixPatternField.get(appender);
        assertEquals("The suffixPattern field should be updated", customPattern, fieldValue);
    }
}
