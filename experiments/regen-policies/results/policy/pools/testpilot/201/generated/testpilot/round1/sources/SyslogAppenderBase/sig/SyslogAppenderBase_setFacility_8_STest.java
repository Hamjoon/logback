package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_STest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} that exposes the protected
     * {@code facility} field via a public getter. The {@code append} method is
     * irrelevant for this test, so it is left empty.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        public int getFacility() {
            return facility;
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // 1. Verify the default facility (should be USER = 1)
        int defaultFacility = appender.getFacility();
        assertEquals(SyslogAppenderBase.Facility.USER.getFacility(), defaultFacility);

        // 2. Set a valid facility name and verify the internal value changes accordingly
        appender.setFacility("LOCAL0");
        int expectedLocal0 = SyslogAppenderBase.Facility.LOCAL0.getFacility();
        assertEquals(expectedLocal0, appender.getFacility());

        // 3. Attempt to set an invalid facility name – the value must stay unchanged
        appender.setFacility("THIS_IS_NOT_A_FACILITY");
        assertEquals("Facility should remain unchanged after an invalid value",
                expectedLocal0, appender.getFacility());

        // 4. Attempt to set a null facility – the value must also stay unchanged
        appender.setFacility(null);
        assertEquals("Facility should remain unchanged after a null value",
                expectedLocal0, appender.getFacility());
    }
}
