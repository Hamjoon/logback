package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_computeParentCleaningFlag_9_SDTest {

    @Test
    public void testComputeParentCleaningFlag() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a remover instance (the constructor needs a
        // FileNamePattern and a RollingCalendar) and make the private method
        // accessible via reflection.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // dummy arguments – they are not used by the method under test
        FileNamePattern dummyPattern = new FileNamePattern("dummy", context);
        RollingCalendar rc = new RollingCalendar(context, "yyyy-MM-dd");

        TimeBasedArchiveRemover remover = new TimeBasedArchiveRemover(dummyPattern, rc);

        Method computeMethod = TimeBasedArchiveRemover.class
                .getDeclaredMethod("computeParentCleaningFlag", FileNamePattern.class);
        computeMethod.setAccessible(true);

        // Helper to invoke the method
        java.util.function.BiFunction<TimeBasedArchiveRemover, FileNamePattern, Boolean> invoke =
                (r, p) -> {
                    try {
                        return (Boolean) computeMethod.invoke(r, p);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                };

        // -----------------------------------------------------------------
        // Test data: pattern → expected flag (true = may create sub‑folders)
        // -----------------------------------------------------------------
        Object[][] cases = new Object[][]{
                // No sub‑folders – simple file name
                {"logs/app-%d{yyyy-MM-dd}.log", false},
                // Sub‑folders created by a '/' after the date token
                {"logs/%d{yyyy/MM/dd}/app.log", true},
                // Sub‑folders created because the date pattern itself contains '/' characters
                {"logs/app-%d{yyyy/MM/dd}.log", true},
                // Explicit parent directory without date token – should be false (no date‑based sub‑folders)
                {"logs/archive/app.log", false},
                // Mixed: date token then a slash in the pattern (sub‑folder)
                {"%d{yyyy-MM-dd}/app-%i.log", true}
        };

        for (Object[] c : cases) {
            String patternStr = (String) c[0];
            boolean expected = (Boolean) c[1];

            FileNamePattern fnp = new FileNamePattern(patternStr, context);
            boolean actual = invoke.apply(remover, fnp);

            assertEquals(
                    "Pattern \"" + patternStr + "\" produced unexpected parent‑cleaning flag",
                    expected,
                    actual);
        }
    }
}
