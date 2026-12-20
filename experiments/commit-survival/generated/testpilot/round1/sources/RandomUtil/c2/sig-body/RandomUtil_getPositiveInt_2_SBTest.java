package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Random;

public class RandomUtil_getPositiveInt_2_SBTest {

    @Test
    public void testGetPositiveInt() throws Exception {
        // Arrange: create a mock Random that returns a negative value first, then a positive value
        Random mockRandom = Mockito.mock(Random.class);
        Mockito.when(mockRandom.nextInt()).thenReturn(-42, 13);

        // Use reflection to replace the private static Random instance inside RandomUtil
        Field randomField = RandomUtil.class.getDeclaredField("random");
        randomField.setAccessible(true);
        // Preserve the original Random to restore later (good practice)
        Random originalRandom = (Random) randomField.get(null);
        randomField.set(null, mockRandom);

        try {
            // Act & Assert: first call should convert -42 to 42
            int first = RandomUtil.getPositiveInt();
            assertEquals("Negative input should be made positive", 42, first);
            // Second call should return the positive value unchanged
            int second = RandomUtil.getPositiveInt();
            assertEquals("Positive input should be returned unchanged", 13, second);
        } finally {
            // Restore the original Random instance to avoid side‑effects on other tests
            randomField.set(null, originalRandom);
        }
    }
}
