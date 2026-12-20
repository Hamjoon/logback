package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.FixedWindowRollingPolicy;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class FixedWindowRollingPolicy_setMaxIndex_7_STest {

    @Test
    public void testSetMaxIndex() throws Exception {
        // Create the policy and configure a file name pattern that contains an integer token (%i)
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
        policy.setFileNamePattern("test.%i.log");

        // Verify the default maxIndex (logback's default is 7)
        assertEquals("Default maxIndex should be 7", 7, policy.getMaxIndex());

        // Change the maxIndex
        policy.setMaxIndex(5);
        assertEquals("maxIndex should be updated to the value passed to setMaxIndex", 5, policy.getMaxIndex());

        // Use reflection to obtain the internal FileNamePattern instance
        Field fnpField = FixedWindowRollingPolicy.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        FileNamePattern fnp = (FileNamePattern) fnpField.get(policy);
        assertNotNull("FileNamePattern should have been created by setFileNamePattern", fnp);

        // Retrieve the IntegerTokenConverter and verify that its maxIndex was also updated
        IntegerTokenConverter itc = fnp.getIntegerTokenConverter();
        assertNotNull("IntegerTokenConverter should be present in the FileNamePattern", itc);

        // IntegerTokenConverter does not expose a public getter for maxIndex,
        // so we read the private field via reflection.
        Field maxIdxField = IntegerTokenConverter.class.getDeclaredField("maxIndex");
        maxIdxField.setAccessible(true);
        int maxIdx = (int) maxIdxField.get(itc);
        assertEquals("IntegerTokenConverter's maxIndex must reflect the value set on the policy",
                5, maxIdx);
    }
}
