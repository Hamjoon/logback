package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SDTest {

    /**
     * Concrete implementation of the abstract {@link SMTPAppenderBase} used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object event) {
            return "subject";
        }

        @Override
        protected String makeBody(Object event) {
            return "body";
        }

        /**
         * The original {@code SMTPAppenderBase} also declares an abstract
         * {@code makeNewToPatternLayout(String)} method.  For the purpose of
         * these tests the concrete implementation can simply return a mock
         * {@link Layout}.  The method is never exercised by {@code checkEntryConditions()},
         * so a stub is sufficient.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            @SuppressWarnings("unchecked")
            Layout<Object> mock = (Layout<Object>) Mockito.mock(Layout.class);
            return mock;
        }
    }

    @Test
    public void testCheckEntryConditions() {
        // --------------------------------------------------------------
        // 1. Both layout and SMTP host are set → should return true.
        // --------------------------------------------------------------
        TestSMTPAppender appenderAllSet = new TestSMTPAppender();
        appenderAllSet.setName("allSet");
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appenderAllSet.setLayout(mockLayout);
        appenderAllSet.setSMTPHost("localhost");
        assertTrue("checkEntryConditions() should be true when layout and host are set",
                appenderAllSet.checkEntryConditions());

        // --------------------------------------------------------------
        // 2. Layout missing → should return false.
        // --------------------------------------------------------------
        TestSMTPAppender appenderNoLayout = new TestSMTPAppender();
        appenderNoLayout.setName("noLayout");
        appenderNoLayout.setSMTPHost("localhost");
        assertFalse("checkEntryConditions() should be false when layout is missing",
                appenderNoLayout.checkEntryConditions());

        // --------------------------------------------------------------
        // 3. SMTP host missing → should return false.
        // --------------------------------------------------------------
        TestSMTPAppender appenderNoHost = new TestSMTPAppender();
        appenderNoHost.setName("noHost");
        appenderNoHost.setLayout(mockLayout);
        assertFalse("checkEntryConditions() should be false when SMTP host is missing",
                appenderNoHost.checkEntryConditions());
    }
}
