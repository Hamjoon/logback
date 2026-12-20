package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SiftingAppenderBase_setMaxAppenderCount_6_SBTest {

    @Test
    public void testSetMaxAppenderCount() throws Exception {
        // Create a real‑method mock of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = Mockito.mock(SiftingAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the max appender count
        java.lang.reflect.Field maxCountField = SiftingAppenderBase.class.getDeclaredField("maxAppenderCount");
        maxCountField.setAccessible(true);

        // Verify the default value (it is 0 in the Logback source)
        int defaultValue = (int) maxCountField.get(appender);
        assertEquals(0, defaultValue);

        // Set a new max appender count and verify that the field is updated
        int newMax = 7;
        appender.setMaxAppenderCount(newMax);
        int updatedValue = (int) maxCountField.get(appender);
        assertEquals(newMax, updatedValue);
    }
}
