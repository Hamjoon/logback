package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.filter.Evaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_checkEntryConditions_3_SDTest {

    @Test
    public void testCheckEntryConditions() {
        // Create a mock that calls real methods (so the actual checkEntryConditions logic runs)
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Neither layout nor SMTP host is set → should be false
        assertFalse("checkEntryConditions() must return false when no layout and no host are configured",
                appender.checkEntryConditions());

        // 2. Only layout is set → still false because host is missing
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);
        appender.setLayout(dummyLayout);
        assertFalse("checkEntryConditions() must return false when SMTP host is missing",
                appender.checkEntryConditions());

        // 3. Reset mock, set only SMTP host → still false because layout is missing
        appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);
        appender.setSMTPHost("localhost");
        assertFalse("checkEntryConditions() must return false when layout is missing",
                appender.checkEntryConditions());

        // 4. Set both required properties plus the other mandatory fields → should be true
        appender.setLayout(dummyLayout);
        appender.setFrom("sender@example.com");
        appender.setTo(new String[]{"recipient@example.com"});
        @SuppressWarnings("unchecked")
        Evaluator<Object> dummyEvaluator = Mockito.mock(Evaluator.class);
        appender.setEvaluator(dummyEvaluator);
        assertTrue("checkEntryConditions() must return true when all required properties are configured",
                appender.checkEntryConditions());
    }
}
