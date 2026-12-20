package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCyclicBufferTracker_24_STest {

    @Test
    public void testSetCyclicBufferTracker() throws Exception {
        // Create a mock of the abstract class that calls real methods
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the initial state of the protected field (should be null)
        Field cbTrackerField = SMTPAppenderBase.class.getDeclaredField("cbTracker");
        cbTrackerField.setAccessible(true);
        assertNull("cbTracker should be null before setting", cbTrackerField.get(appender));

        // Create a mock CyclicBufferTracker and set it
        @SuppressWarnings("unchecked")
        CyclicBufferTracker<Object> mockTracker = Mockito.mock(CyclicBufferTracker.class);
        appender.setCyclicBufferTracker(mockTracker);

        // Verify that the field now holds the supplied tracker instance
        Object storedTracker = cbTrackerField.get(appender);
        assertSame("cbTracker should reference the tracker set via setCyclicBufferTracker",
                mockTracker, storedTracker);
    }
}
