package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.TimeZone;
import java.util.Locale;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyLong;

/**
 * Fixed version of the original test.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>RollingCalendar does not have a no‑arg constructor – it requires a file name pattern
 *       (and optionally a {@link TimeZone} and {@link Locale}).</li>
 *   <li>The periodicity constants (TOP_OF_HOUR, TOP_OF_DAY, …) are package‑private, therefore
 *       they are not directly visible from the test class.</li>
 *   <li>The {@code collision(long)} method is private, so Mockito cannot stub it directly.</li>
 * </ul>
 *
 * <p>To solve these problems we:
 * <ol>
 *   <li>use the public constructor {@code RollingCalendar(String)} with a dummy pattern;</li>
 *   <li>obtain the periodicity constants via reflection;</li>
 *   <li>use PowerMock (together with Mockito) to stub the private {@code collision} method.</li>
 * </ol>
 *
 * <p>All other logic of the test remains unchanged.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(RollingCalendar.class)
public class RollingCalendar_isCollisionFree_3_SBTest {

    /**
     * Helper that sets the private {@code periodicityType} field on a {@link RollingCalendar}
     * instance.
     */
    private static void setPeriodicity(RollingCalendar rc, int type) {
        try {
            Field f = RollingCalendar.class.getDeclaredField("periodicityType");
            f.setAccessible(true);
            f.setInt(rc, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves a package‑private static int constant from {@link RollingCalendar}
     * via reflection.
     */
    private static int getConstant(String name) {
        try {
            Field f = RollingCalendar.class.getDeclaredField(name);
            f.setAccessible(true);
            return (int) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testIsCollisionFree() throws Exception {
        // --------------------------------------------------------------------
        // 1. TOP_OF_HOUR – result is the negation of a single collision check
        // --------------------------------------------------------------------
        RollingCalendar rcHour = PowerMockito.spy(new RollingCalendar("dummy"));
        setPeriodicity(rcHour, getConstant("TOP_OF_HOUR"));

        // collision returns true → isCollisionFree() should be false
        PowerMockito.doReturn(true).when(rcHour, "collision", anyLong());
        assertFalse("TOP_OF_HOUR with collision should be false", rcHour.isCollisionFree());

        // collision returns false → isCollisionFree() should be true
        PowerMockito.doReturn(false).when(rcHour, "collision", anyLong());
        assertTrue("TOP_OF_HOUR without collision should be true", rcHour.isCollisionFree());

        // --------------------------------------------------------------------
        // 2. TOP_OF_DAY – three distinct collision checks; any true → false
        // --------------------------------------------------------------------
        RollingCalendar rcDay = PowerMockito.spy(new RollingCalendar("dummy"));
        setPeriodicity(rcDay, getConstant("TOP_OF_DAY"));

        // Scenario A: first check true → overall false
        Answer<Boolean> dayAnswerA = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {true, false, false};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        PowerMockito.doAnswer(dayAnswerA).when(rcDay, "collision", anyLong());
        assertFalse("TOP_OF_DAY first collision true → false", rcDay.isCollisionFree());

        // Scenario B: second check true → overall false
        Answer<Boolean> dayAnswerB = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {false, true, false};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        PowerMockito.doAnswer(dayAnswerB).when(rcDay, "collision", anyLong());
        assertFalse("TOP_OF_DAY second collision true → false", rcDay.isCollisionFree());

        // Scenario C: third check true → overall false
        Answer<Boolean> dayAnswerC = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {false, false, true};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        PowerMockito.doAnswer(dayAnswerC).when(rcDay, "collision", anyLong());
        assertFalse("TOP_OF_DAY third collision true → false", rcDay.isCollisionFree());

        // Scenario D: all false → overall true
        PowerMockito.doReturn(false).when(rcDay, "collision", anyLong());
        assertTrue("TOP_OF_DAY all collisions false → true", rcDay.isCollisionFree());

        // --------------------------------------------------------------------
        // 3. TOP_OF_WEEK – two distinct collision checks; any true → false
        // --------------------------------------------------------------------
        RollingCalendar rcWeek = PowerMockito.spy(new RollingCalendar("dummy"));
        setPeriodicity(rcWeek, getConstant("TOP_OF_WEEK"));

        // First check true
        Answer<Boolean> weekAnswerA = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {true, false};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        PowerMockito.doAnswer(weekAnswerA).when(rcWeek, "collision", anyLong());
        assertFalse("TOP_OF_WEEK first collision true → false", rcWeek.isCollisionFree());

        // Second check true
        Answer<Boolean> weekAnswerB = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {false, true};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        PowerMockito.doAnswer(weekAnswerB).when(rcWeek, "collision", anyLong());
        assertFalse("TOP_OF_WEEK second collision true → false", rcWeek.isCollisionFree());

        // Both false → true
        PowerMockito.doReturn(false).when(rcWeek, "collision", anyLong());
        assertTrue("TOP_OF_WEEK all collisions false → true", rcWeek.isCollisionFree());

        // --------------------------------------------------------------------
        // 4. Default case (e.g., TOP_OF_MONTH) – should always be true
        // --------------------------------------------------------------------
        RollingCalendar rcDefault = PowerMockito.spy(new RollingCalendar("dummy"));
        // Use a value that is not handled explicitly; TOP_OF_MONTH is typical
        setPeriodicity(rcDefault, getConstant("TOP_OF_MONTH"));
        // Even if collision would return true, the method should ignore it
        PowerMockito.doReturn(true).when(rcDefault, "collision", anyLong());
        assertTrue("Default case should always be true", rcDefault.isCollisionFree());
    }
}
