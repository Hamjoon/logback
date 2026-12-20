package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingCalendar_isCollisionFree_3_SBTest {

    @Test
    public void testIsCollisionFree() throws Exception {
        // --------------------------------------------------------------------
        // Helper to set the private 'periodicityType' field on a RollingCalendar
        // --------------------------------------------------------------------
        java.util.function.BiConsumer<RollingCalendar, Integer> setPeriodicity = (rc, type) -> {
            try {
                Field f = RollingCalendar.class.getDeclaredField("periodicityType");
                f.setAccessible(true);
                f.setInt(rc, type);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // --------------------------------------------------------------------
        // 1. TOP_OF_HOUR – result is the negation of a single collision check
        // --------------------------------------------------------------------
        RollingCalendar rcHour = spy(new RollingCalendar());
        setPeriodicity.accept(rcHour, RollingCalendar.TOP_OF_HOUR);

        // collision returns true → isCollisionFree() should be false
        doReturn(true).when(rcHour).collision(anyLong());
        assertFalse("TOP_OF_HOUR with collision should be false", rcHour.isCollisionFree());

        // collision returns false → isCollisionFree() should be true
        doReturn(false).when(rcHour).collision(anyLong());
        assertTrue("TOP_OF_HOUR without collision should be true", rcHour.isCollisionFree());

        // --------------------------------------------------------------------
        // 2. TOP_OF_DAY – three distinct collision checks; any true → false
        // --------------------------------------------------------------------
        RollingCalendar rcDay = spy(new RollingCalendar());
        setPeriodicity.accept(rcDay, RollingCalendar.TOP_OF_DAY);

        // Scenario A: first check true → overall false
        Answer<Boolean> dayAnswerA = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {true, false, false};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        doAnswer(dayAnswerA).when(rcDay).collision(anyLong());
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
        doAnswer(dayAnswerB).when(rcDay).collision(anyLong());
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
        doAnswer(dayAnswerC).when(rcDay).collision(anyLong());
        assertFalse("TOP_OF_DAY third collision true → false", rcDay.isCollisionFree());

        // Scenario D: all false → overall true
        doReturn(false).when(rcDay).collision(anyLong());
        assertTrue("TOP_OF_DAY all collisions false → true", rcDay.isCollisionFree());

        // --------------------------------------------------------------------
        // 3. TOP_OF_WEEK – two distinct collision checks; any true → false
        // --------------------------------------------------------------------
        RollingCalendar rcWeek = spy(new RollingCalendar());
        setPeriodicity.accept(rcWeek, RollingCalendar.TOP_OF_WEEK);

        // First check true
        Answer<Boolean> weekAnswerA = new Answer<Boolean>() {
            int idx = 0;
            final boolean[] seq = {true, false};

            @Override
            public Boolean answer(InvocationOnMock invocation) {
                return seq[idx++];
            }
        };
        doAnswer(weekAnswerA).when(rcWeek).collision(anyLong());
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
        doAnswer(weekAnswerB).when(rcWeek).collision(anyLong());
        assertFalse("TOP_OF_WEEK second collision true → false", rcWeek.isCollisionFree());

        // Both false → true
        doReturn(false).when(rcWeek).collision(anyLong());
        assertTrue("TOP_OF_WEEK all collisions false → true", rcWeek.isCollisionFree());

        // --------------------------------------------------------------------
        // 4. Default case (e.g., TOP_OF_MONTH) – should always be true
        // --------------------------------------------------------------------
        RollingCalendar rcDefault = spy(new RollingCalendar());
        // Use a value that is not handled explicitly; TOP_OF_MONTH is typical
        setPeriodicity.accept(rcDefault, RollingCalendar.TOP_OF_MONTH);
        // Even if collision would return true, the method should ignore it
        doReturn(true).when(rcDefault).collision(anyLong());
        assertTrue("Default case should always be true", rcDefault.isCollisionFree());
    }
}
