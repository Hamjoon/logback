package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SyslogAppenderBase#setFacility(String)}.
 */
public class SyslogAppenderBase_setFacility_8_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} required for the test.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a dummy severity; the actual value is irrelevant for this test.
            return 0;
        }
    }

    @Test
    public void testSetFacility() throws Exception {
        // -----------------------------------------------------------------
        // 1) Valid facility string – the internal 'facility' field must be
        //    set to the correct numeric value (LOCAL0 = 16 according to RFC
        //    3164).
        // -----------------------------------------------------------------
        TestAppender appender = new TestAppender();
        appender.setFacility("LOCAL0");

        Field facilityField = SyslogAppenderBase.class.getDeclaredField("facility");
        facilityField.setAccessible(true);
        int facilityValue = (int) facilityField.get(appender);
        assertEquals("Facility should be set to the numeric value for LOCAL0 (16)",
                16, facilityValue);

        // -----------------------------------------------------------------
        // 2) Invalid facility string – an error must be reported via
        //    AppenderBase#addError.  We use a Mockito spy to verify that the
        //    method is invoked with a message containing “Invalid facility”.
        // -----------------------------------------------------------------
        TestAppender spyAppender = Mockito.spy(new TestAppender());
        spyAppender.setFacility("NOT_A_FACILITY");

        // verify that addError was called with a message that mentions the problem
        Mockito.verify(spyAppender).addError(Mockito.matches(".*Invalid facility.*"));
    }
}
