package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_setTotalSizeCap_13_STest {

    @Test
    public void testSetTotalSizeCap() throws Exception {
        // -----------------------------------------------------------------
        // Create the object under test using reflection because the public
        // constructor requires arguments that are irrelevant for this test.
        // -----------------------------------------------------------------
        Constructor<TimeBasedArchiveRemover> ctor =
                TimeBasedArchiveRemover.class.getDeclaredConstructor(FileNamePattern.class,
                                                                     RollingCalendar.class);
        ctor.setAccessible(true);
        // Pass nulls – the constructor does not use them for the totalSizeCap logic.
        TimeBasedArchiveRemover remover = ctor.newInstance(null, null);

        // -----------------------------------------------------------------
        // Access the private field that stores the cap
        // -----------------------------------------------------------------
        Field capField = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
        capField.setAccessible(true);

        // Verify the default value (should be the maximum possible size)
        Object initialValue = capField.get(remover);
        long initialSize;
        if (initialValue instanceof Long) {
            initialSize = (Long) initialValue;
        } else if (initialValue instanceof FileSize) {
            initialSize = ((FileSize) initialValue).getSize();
        } else {
            throw new IllegalStateException("Unexpected type for totalSizeCap field");
        }
        assertEquals(Long.MAX_VALUE, initialSize);

        // -----------------------------------------------------------------
        // Set a new total size cap
        // -----------------------------------------------------------------
        long newCap = 12_345L;
        remover.setTotalSizeCap(newCap);

        // Verify that the field was updated accordingly
        Object updatedValue = capField.get(remover);
        long updatedSize;
        if (updatedValue instanceof Long) {
            updatedSize = (Long) updatedValue;
        } else if (updatedValue instanceof FileSize) {
            updatedSize = ((FileSize) updatedValue).getSize();
        } else {
            throw new IllegalStateException("Unexpected type for totalSizeCap field after update");
        }
        assertEquals(newCap, updatedSize);
    }
}
