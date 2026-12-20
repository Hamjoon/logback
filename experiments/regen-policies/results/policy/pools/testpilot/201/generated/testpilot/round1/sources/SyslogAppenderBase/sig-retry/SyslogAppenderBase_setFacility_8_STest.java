package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_setFacility_8_STest {

    /**
     * Concrete subclass of {@link SyslogAppenderBase} that provides a minimal
     * implementation of the abstract {@code getSeverityForEvent} method.
     * The {@code append} method is irrelevant for this test, so it is left empty.
     */
    private static class TestAppender extends SyslogAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The actual severity is not relevant for the facility tests.
            return 0;
        }
    }

    @Test
    public void testSetFacility() {
        TestAppender appender = new TestAppender();

        // 1. Verify the default facility (should be "USER")
        String defaultFacility = appender.getFacility();
        assertEquals("USER", defaultFacility);

        // 2. Set a valid facility name and verify the internal value changes accordingly
        appender.setFacility("LOCAL0");
        assertEquals("LOCAL0", appender.getFacility());

        // 3. Attempt to set an invalid facility name – the value must stay unchanged
        appender.setFacility("THIS_IS_NOT_A_FACILITY");
        assertEquals("Facility should remain unchanged after an invalid value",
                "LOCAL0", appender.getFacility());

        // 4. Attempt to set a null facility – the value must also stay unchanged
        appender.setFacility(null);
        assertEquals("Facility should remain unchanged after a null value",
                "LOCAL0", appender.getFacility());
    }
}
