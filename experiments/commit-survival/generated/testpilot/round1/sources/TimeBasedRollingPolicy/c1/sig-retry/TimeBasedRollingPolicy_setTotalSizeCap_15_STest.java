package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class TimeBasedRollingPolicy_setTotalSizeCap_15_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // Create a TimeBasedRollingPolicy instance (raw type is acceptable for the test)
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // Define a size cap and set it on the policy
        FileSize expectedCap = FileSize.valueOf("10MB");
        policy.setTotalSizeCap(expectedCap);

        // Use reflection to read the private totalSizeCap field (the public getter is not available)
        Field totalSizeCapField = TimeBasedRollingPolicy.class.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        FileSize actualCap = (FileSize) totalSizeCapField.get(policy);

        // Verify that the stored value matches the one we set
        assertEquals("The totalSizeCap should be stored and returned unchanged",
                     expectedCap, actualCap);
    }
}
