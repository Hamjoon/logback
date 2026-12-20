package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getFacility_7_SBTest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and test the {@code getFacility()} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        @Override
        public int getPort() {
            // Dummy port – not used in this test
            return 514;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // The actual severity is irrelevant for this test; return a default value.
            return 0;
        }
    }

    @Test
    public void testGetFacility() {
        DummySyslogAppender appender = new DummySyslogAppender();

        // By default the facility string should be null
        assertNull("Facility should be null before it is set", appender.getFacility());

        // Set a known facility and verify that the getter returns the same value
        String expectedFacility = "LOCAL0";
        appender.setFacility(expectedFacility);
        assertEquals("Getter should return the facility that was set", expectedFacility, appender.getFacility());
    }
}
