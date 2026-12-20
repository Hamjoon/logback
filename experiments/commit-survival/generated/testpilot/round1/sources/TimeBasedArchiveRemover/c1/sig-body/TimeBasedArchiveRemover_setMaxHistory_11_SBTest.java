package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

public class TimeBasedArchiveRemover_setMaxHistory_11_SBTest {

    @Test
    public void testSetMaxHistory() throws Exception {
        // Arrange: create the remover instance
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover();
        // Some constructors expect a context; provide a minimal one to avoid NPEs
        remover.setContext(new ContextAwareBase());

        // Act & Assert: set a series of values and verify the private field is updated
        int[] testValues = {0, 1, 5, 42, Integer.MAX_VALUE};

        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);

        for (int value : testValues) {
            remover.setMaxHistory(value);
            int actual = (int) maxHistoryField.get(remover);
            assertEquals("maxHistory should be set to " + value, value, actual);
        }
    }
}
