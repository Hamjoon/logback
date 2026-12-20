package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FixedWindowRollingPolicy_setMaxIndex_7_STest {

    @Test
    public void testSetMaxIndex() {
        // Create the policy and configure a pattern that contains the %i token
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setFileNamePattern("test.%i.log");
        // Initialise the policy so that the internal FileNamePattern and IntegerTokenConverter are created
        policy.start();

        // Apply a new max index
        int newMaxIndex = 5;
        policy.setMaxIndex(newMaxIndex);

        // Verify that the policy's own maxIndex field reflects the change
        assertEquals("Policy maxIndex should be updated", newMaxIndex, policy.getMaxIndex());

        // Use reflection to obtain the private FileNamePattern instance
        try {
            Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePattern");
            fnpField.setAccessible(true);
            FileNamePattern fnp = (FileNamePattern) fnpField.get(policy);
            assertNotNull("FileNamePattern should have been created", fnp);

            // Retrieve the IntegerTokenConverter and verify its maxIndex via reflection
            IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
            assertNotNull("IntegerTokenConverter should be present", itc);

            Field maxIndexField = IntegerTokenConverter.class.getDeclaredField("maxIndex");
            maxIndexField.setAccessible(true);
            int itcMaxIndex = (int) maxIndexField.get(itc);

            assertEquals("IntegerTokenConverter maxIndex should match the policy's maxIndex",
                    newMaxIndex, itcMaxIndex);
        } catch (Exception e) {
            fail("Reflection failed while accessing internal state: " + e);
        } finally {
            policy.stop();
        }
    }
}
