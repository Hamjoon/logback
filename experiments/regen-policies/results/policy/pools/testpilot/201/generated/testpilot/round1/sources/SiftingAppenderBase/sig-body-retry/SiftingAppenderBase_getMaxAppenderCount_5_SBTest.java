package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.SiftingAppenderBase;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SiftingAppenderBase_getMaxAppenderCount_5_SBTest {

    @Test
    public void testGetMaxAppenderCount() {
        // Create a minimal concrete instance of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                // For this test the discriminator is irrelevant, so we return null.
                return null;
            }

            @Override
            public boolean eventMarksEndOfLife(Object event) {
                // No special handling needed for the test.
                return false;
            }
        };

        // Verify the default value (Logback's default is Integer.MAX_VALUE)
        int defaultValue = appender.getMaxAppenderCount();
        assertTrue("Default maxAppenderCount should be positive", defaultValue > 0);

        // Set a specific max appender count and verify the getter returns it
        int expected = 7;
        appender.setMaxAppenderCount(expected);
        assertEquals("getMaxAppenderCount should return the value set via setMaxAppenderCount",
                     expected, appender.getMaxAppenderCount());
    }
}
