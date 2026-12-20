package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setSuffixPattern_17_STest {

    @Test
    public void testSetSuffixPattern() throws Exception {
        // Create a real‑method mock of the abstract SyslogAppenderBase
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Attach a PatternLayout so we can verify that the pattern is propagated
        PatternLayout layout = new PatternLayout();
        layout.setContext(new ContextBase());
        layout.start();
        appender.setLayout(layout);

        // The suffix pattern we want to set
        String expectedPattern = "mySuffixPattern";

        // Invoke the method under test
        appender.setSuffixPattern(expectedPattern);

        // Verify that the private field 'suffixPattern' was updated
        Field suffixField = SyslogAppenderBase.class.getDeclaredField("suffixPattern");
        suffixField.setAccessible(true);
        String actualFieldValue = (String) suffixField.get(appender);
        assertEquals("The private suffixPattern field should contain the new value",
                expectedPattern, actualFieldValue);

        // Verify that the attached PatternLayout received the new pattern
        assertEquals("PatternLayout should be updated with the new suffix pattern",
                expectedPattern, layout.getPattern());
    }
}
