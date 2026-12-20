package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderBase_doAppend_2_SBTest {

    /**
     * Minimal concrete AppenderBase implementation used for testing.
     */
    private static class TestAppender extends AppenderBase<String> {
        private final List<String> appended = new ArrayList<>();
        private boolean appendInvoked = false;

        @Override
        protected void append(String eventObject) {
            appendInvoked = true;
            appended.add(eventObject);
        }

        List<String> getAppended() {
            return appended;
        }

        boolean isAppendInvoked() {
            return appendInvoked;
        }

        // -----------------------------------------------------------------
        // Access to AppenderBase's private fields via reflection
        // -----------------------------------------------------------------
        private static Field guardField;
        private static Field statusRepeatCountField;
        private static Field exceptionCountField;

        static {
            try {
                guardField = AppenderBase.class.getDeclaredField("guard");
                guardField.setAccessible(true);
                statusRepeatCountField = AppenderBase.class.getDeclaredField("statusRepeatCount");
                statusRepeatCountField.setAccessible(true);
                exceptionCountField = AppenderBase.class.getDeclaredField("exceptionCount");
                exceptionCountField.setAccessible(true);
            } catch (NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
        }

        boolean getGuard() {
            try {
                return (Boolean) guardField.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        void setGuard(boolean g) {
            try {
                guardField.set(this, g);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        int getStatusRepeatCount() {
            try {
                return (Integer) statusRepeatCountField.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        int getExceptionCount() {
            try {
                return (Integer) exceptionCountField.get(this);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testDoAppend() throws Exception {
        // -----------------------------------------------------------------
        // 1. Not‑started appender – should ignore the event and not call append()
        // -----------------------------------------------------------------
        TestAppender notStarted = new TestAppender();
        notStarted.setName("notStarted");
        notStarted.doAppend("msg-not-started");
        assertFalse("append() must not be invoked when appender is not started",
                notStarted.isAppendInvoked());
        assertEquals("statusRepeatCount should be incremented once",
                1, notStarted.getStatusRepeatCount());

        // -----------------------------------------------------------------
        // 2. Started appender with a DENY filter – event must be filtered out
        // -----------------------------------------------------------------
        TestAppender withDenyFilter = new TestAppender();
        withDenyFilter.setName("withDeny");
        withDenyFilter.start();

        @SuppressWarnings("unchecked")
        Filter<String> denyFilter = (Filter<String>) Mockito.mock(Filter.class);
        Mockito.when(denyFilter.decide(Mockito.any())).thenReturn(FilterReply.DENY);
        withDenyFilter.addFilter(denyFilter);

        withDenyFilter.doAppend("msg-filtered");
        assertFalse("append() must not be invoked when filter returns DENY",
                withDenyFilter.isAppendInvoked());
        assertEquals("No events should be recorded", 0, withDenyFilter.getAppended().size());

        // -----------------------------------------------------------------
        // 3. Started appender with no filters – event must be appended
        // -----------------------------------------------------------------
        TestAppender normal = new TestAppender();
        normal.setName("normal");
        normal.start(); // no filters attached
        normal.doAppend("msg-ok");
        assertTrue("append() must be invoked for a normal event", normal.isAppendInvoked());
        assertEquals("Exactly one event should be recorded", 1, normal.getAppended().size());
        assertEquals("msg-ok", normal.getAppended().get(0));

        // -----------------------------------------------------------------
        // 4. Guard re‑entry protection – when guard is true the method returns immediately
        // -----------------------------------------------------------------
        normal.setGuard(true);
        int sizeBefore = normal.getAppended().size();
        normal.doAppend("msg-guarded");
        assertEquals("No new event must be recorded while guard is true",
                sizeBefore, normal.getAppended().size());
        assertTrue("guard flag must stay true after early return", normal.getGuard());

        // reset guard for further checks
        normal.setGuard(false);

        // -----------------------------------------------------------------
        // 5. Exception handling – append() throws, exceptionCount is incremented
        // -----------------------------------------------------------------
        TestAppender throwingAppender = new TestAppender() {
            @Override
            protected void append(String eventObject) {
                throw new RuntimeException("boom");
            }
        };
        throwingAppender.setName("throwing");
        throwingAppender.start();

        throwingAppender.doAppend("msg-exception");
        assertEquals("exceptionCount must be incremented after a failure",
                1, throwingAppender.getExceptionCount());
        // No event should be recorded because append threw
        assertEquals("No events should be recorded when append throws", 0, throwingAppender.getAppended().size());
    }
}
