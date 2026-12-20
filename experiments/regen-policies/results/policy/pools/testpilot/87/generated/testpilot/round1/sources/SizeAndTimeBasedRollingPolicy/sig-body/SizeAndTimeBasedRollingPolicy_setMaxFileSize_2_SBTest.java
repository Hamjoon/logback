package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_setMaxFileSize_2_SBTest {

    @Test
    public void testSetMaxFileSize() {
        // Create a rolling policy instance (raw type to avoid generic boilerplate)
        SizeAndTimeBasedRollingPolicy policy = new SizeAndTimeBasedRollingPolicy();

        // Define a concrete FileSize value
        FileSize expectedSize = FileSize.valueOf("10MB");

        // Invoke the method under test
        policy.setMaxFileSize(expectedSize);

        // Verify that the internal state reflects the value we set
        assertEquals("maxFileSize should be set to the value passed to setMaxFileSize",
                     expectedSize, policy.getMaxFileSize());
    }
}
