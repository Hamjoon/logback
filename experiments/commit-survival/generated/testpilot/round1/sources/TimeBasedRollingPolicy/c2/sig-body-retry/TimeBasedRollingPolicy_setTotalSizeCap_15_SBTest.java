package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_SBTest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Arrange: create a policy instance and a FileSize value
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        FileSize expectedSize = FileSize.valueOf("10MB");

        // Act: set the total size cap
        policy.setTotalSizeCap(expectedSize);

        // Assert: the internal field should reflect the value we set.
        // The getTotalSizeCap() method is not public in this version of Logback,
        // so we retrieve the value via reflection.
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        FileSize actualSize = (FileSize) totalSizeCapField.get(policy);

        assertEquals("The totalSizeCap should be set to the value provided",
                     expectedSize, actualSize);
    }
}
