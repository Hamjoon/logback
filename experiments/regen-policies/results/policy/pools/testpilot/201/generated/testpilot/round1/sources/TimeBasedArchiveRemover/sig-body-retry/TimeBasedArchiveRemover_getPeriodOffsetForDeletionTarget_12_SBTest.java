package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.FileNamePattern;
import ch.qos.logback.core.rolling.TimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget()}
     * method and allows us to set {@code maxHistory} (which is private in the
     * superclass) via reflection.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {

        TestRemover(int maxHistory) {
            super(createDummyFileNamePattern(), createDummyRollingCalendar());

            // set the private field {@code maxHistory}
            try {
                Field f = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
                f.setAccessible(true);
                f.setInt(this, maxHistory);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set maxHistory via reflection", e);
            }
        }

        /** Helper to create a minimal {@link FileNamePattern}. */
        private static FileNamePattern createDummyFileNamePattern() {
            // The pattern does not matter for this test – it just needs to be valid.
            return new FileNamePattern("dummy");
        }

        /** Helper to create a minimal {@link RollingCalendar}. */
        private static RollingCalendar createDummyRollingCalendar() {
            try {
                // RollingCalendar has a constructor that takes a
                // TimeBasedFileNamingAndTriggeringPolicy; we can pass {@code null}
                // because the calendar does not use it for the arithmetic we test.
                Constructor<RollingCalendar> ctor =
                        RollingCalendar.class.getDeclaredConstructor(TimeBasedFileNamingAndTriggeringPolicy.class);
                ctor.setAccessible(true);
                return ctor.newInstance((Object) null);
            } catch (Exception e) {
                throw new RuntimeException("Unable to instantiate RollingCalendar", e);
            }
        }

        int invokeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // maxHistory = 0  => expected offset = -1
        TestRemover removerZero = new TestRemover(0);
        assertEquals("Offset should be -1 when maxHistory is 0",
                -1, removerZero.invokeGetPeriodOffsetForDeletionTarget());

        // maxHistory = 5  => expected offset = -6
        TestRemover removerFive = new TestRemover(5);
        assertEquals("Offset should be -(maxHistory+1) when maxHistory is 5",
                -6, removerFive.invokeGetPeriodOffsetForDeletionTarget());

        // maxHistory = 10 => expected offset = -11
        TestRemover removerTen = new TestRemover(10);
        assertEquals("Offset should be -(maxHistory+1) when maxHistory is 10",
                -11, removerTen.invokeGetPeriodOffsetForDeletionTarget());

        // Edge case: negative maxHistory (not typical usage, but method is pure arithmetic)
        TestRemover removerNeg = new TestRemover(-3);
        assertEquals("Offset should be -(maxHistory+1) even for negative maxHistory",
                2, removerNeg.invokeGetPeriodOffsetForDeletionTarget());
    }
}
