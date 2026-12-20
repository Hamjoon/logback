package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.testUtil.RandomUtil
// public static int getPositiveInt()
public class RandomUtil_getPositiveInt_2_STest {

    @Test
    public void testGetPositiveInt() {
        // Run the method many times to increase confidence that it never returns a negative value.
        for (int i = 0; i < 1000; i++) {
            int result = RandomUtil.getPositiveInt();
            // The contract of getPositiveInt() is to return a non‑negative integer.
            assertThat("RandomUtil.getPositiveInt() should never return a negative value", 
                       result, Matchers.greaterThanOrEqualTo(0));
        }
    }
}
