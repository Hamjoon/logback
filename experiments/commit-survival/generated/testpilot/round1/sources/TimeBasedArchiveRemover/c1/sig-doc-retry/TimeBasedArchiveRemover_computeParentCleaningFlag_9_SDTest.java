package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SDTest {

    @Test
    public void testComputeParentCleaningFlag() throws Exception {
        // The constructor of TimeBasedArchiveRemover requires a FileNamePattern and a RollingCalendar.
        // The values supplied here are only needed to create the instance; the method under test
        // receives its own FileNamePattern argument, so the constructor arguments can be dummy ones.
        FileNamePattern dummyPattern = new FileNamePattern("dummy", null);
        RollingCalendar dummyCalendar = new RollingCalendar("yyyy-MM-dd");
        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyPattern, dummyCalendar);

        // Obtain the (non‑public) method via reflection
        Method computeMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("computeParentCleaningFlag", FileNamePattern.class);
        computeMethod.setAccessible(true);

        // 1. Pattern without sub‑folders – should return false
        FileNamePattern simplePattern = new FileNamePattern("logs/%d{yyyy-MM-dd}.log", null);
        boolean simpleResult = (Boolean) computeMethod.invoke(remover, simplePattern);
        assertFalse("Pattern without sub‑folders must not set parent cleaning flag", simpleResult);

        // 2. Pattern with a sub‑folder after the date token – should return true
        FileNamePattern nestedPattern = new FileNamePattern("logs/%d{yyyy-MM-dd}/log.txt", null);
        boolean nestedResult = (Boolean) computeMethod.invoke(remover, nestedPattern);
        assertTrue("Pattern with sub‑folders must set parent cleaning flag", nestedResult);
    }
}
