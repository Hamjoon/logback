package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Random;
import static org.mockito.Mockito.*;

public class RandomUtil_getPositiveInt_2_SBTest {

    @Test
    public void testGetPositiveInt() throws Exception {
        // Prepare a mock Random that will return a sequence of values:
        // - a negative number, a positive number and zero.
        Random mockRandom = mock(Random.class);
        when(mockRandom.nextInt())
                .thenReturn(-42)   // should become 42
                .thenReturn(17)    // should stay 17
                .thenReturn(0);    // should stay 0

        // Inject the mock into RandomUtil (the field is private static).
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        randomField.set(null, mockRandom);

        // First call – negative value becomes positive.
        int result1 = RandomUtil.getPositiveInt();
        assertEquals("Negative input should be converted to its absolute value", 42, result1);
        assertTrue("Result must be non‑negative", result1 >= 0);

        // Second call – already positive, should be unchanged.
        int result2 = RandomUtil.getPositiveInt();
        assertEquals("Positive input should be returned unchanged", 17, result2);
        assertTrue("Result must be non‑negative", result2 >= 0);

        // Third call – zero should stay zero.
        int result3 = RandomUtil.getPositiveInt();
        assertEquals("Zero input should be returned as zero", 0, result3);
        assertTrue("Result must be non‑negative", result3 >= 0);
    }
}
