package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_setMaxIndex_7_STest {

    @Test
    public void testSetMaxIndex() {
        // Create the policy and configure a file name pattern that contains an integer token (%i)
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setFileNamePattern("test.%i.log");

        // Verify the default maxIndex (logback's default is 7)
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // Change the maxIndex
        policy.setMaxIndex(5);
        assertEquals("maxIndex should be updated to the value passed to setMaxIndex", 5, policy.getMaxIndex());

        // Use reflection to obtain the internal FileNamePattern instance
        try {
            java.lang.reflect.Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePattern");
            fnpField.setAccessible(true);
            FileNamePattern fnp = (FileNamePattern) fnpField.get(policy);
            assertNotNull("FileNamePattern should have been created by setFileNamePattern", fnp);

            // Retrieve the IntegerTokenConverter and verify that its maxIndex was also updated
            IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
            assertNotNull("IntegerTokenConverter should be present in the FileNamePattern", itc);
            assertEquals("IntegerTokenConverter's maxIndex must reflect the value set on the policy",
                    5, itc.getMaxIndex());
        } catch (Exception e) {
            fail("Reflection failed while accessing internal state: " + e);
        }
    }
}
