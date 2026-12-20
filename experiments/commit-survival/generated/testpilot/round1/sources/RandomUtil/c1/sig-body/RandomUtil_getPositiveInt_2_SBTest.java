package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RandomUtil_getPositiveInt_2_SBTest {

    @Test
    public void testGetPositiveInt() {
        // Run the method many times to increase confidence that it never returns a negative value.
        for (int i = 0; i < 1000; i++) {
            int result = RandomUtil.getPositiveInt();
            assertTrue("RandomUtil.getPositiveInt() returned a negative value: " + result, result >= 0);
        }
    }
}
