package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link FixedWindowRollingPolicy#setMaxIndex(int)}.
 *
 * The method simply assigns the supplied value to the private {@code maxIndex}
 * field. This test verifies that the assignment really takes place by
 * inspecting the field via reflection.
 */
public class FixedWindowRollingPolicy_setMaxIndex_7_SBTest {

    @Test
    public void testSetMaxIndex() throws Exception {
        // Arrange: create a fresh policy instance
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Act: set a specific max index
        int expectedMaxIndex = 12;
        policy.setMaxIndex(expectedMaxIndex);

        // Assert: the private field 'maxIndex' now holds the expected value
        Field maxIndexField = FixedWindowRollingPolicy.class.getDeclaredField("maxIndex");
        maxIndexField.setAccessible(true);
        int actualMaxIndex = (int) maxIndexField.get(policy);
        assertEquals("maxIndex should be set to the value passed to setMaxIndex()", 
                     expectedMaxIndex, actualMaxIndex);
    }
}
