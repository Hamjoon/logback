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

    @Test
    public void testSetFacility() throws Exception {
        // -----------------------------------------------------------------
        // Create a minimal concrete implementation of the abstract class.
        // -----------------------------------------------------------------
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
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
        };

        // -----------------------------------------------------------------
        // 1) Valid facility string – the internal 'facility' field must be
        //    set to the correct numeric value (LOCAL0 = 16 according to RFC
        //    3164).
        // -----------------------------------------------------------------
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
        SyslogAppenderBase<Object> spyAppender = Mockito.spy(appender);
        spyAppender.setFacility("NOT_A_FACILITY");

        // verify that addError was called with a message that mentions the problem
        Mockito.verify(spyAppender).addError(Mockito.matches(".*Invalid facility.*"));
    }
}
