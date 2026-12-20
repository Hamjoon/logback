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
        int result = RandomUtil.getPositiveInt();
        // The method should never return a negative value.
        assertThat(result, Matchers.greaterThanOrEqualTo(0));
    }
}
