package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link StatusBase#remove(Status)}.
 */
public class StatusBase_remove_4_SBTest {

    @Test
    public void testRemove() throws Exception {
        // -------------------------------------------------
        // 1. Normal removal – the status is present in the list
        // -------------------------------------------------
        DummyStatus parent = new DummyStatus();
        DummyStatus child = new DummyStatus();

        // add the child so that it is stored in the internal list
        parent.add(child);
        // removal should succeed
        assertTrue(parent.remove(child));
        // and the child must no longer be present
        assertThat(parent.getCopyOfChildrenList(),
                Matchers.not(Matchers.hasItem(child)));

        // -------------------------------------------------
        // 2. Edge case – internal children list is null
        // -------------------------------------------------
        DummyStatus parentWithNullList = new DummyStatus();

        // force the private field 'childrenList' to null via reflection
        Field childrenListField = StatusBase.class.getDeclaredField("childrenList");
        childrenListField.setAccessible(true);
        childrenListField.set(parentWithNullList, null);

        DummyStatus someStatus = new DummyStatus();
        // removal must return false when the list is null
        assertFalse(parentWithNullList.remove(someStatus));
    }

    /**
     * Minimal concrete implementation of {@link StatusBase}
     * required for instantiating the abstract class.
     */
    private static class DummyStatus extends StatusBase {
        @Override
        public String getMessage() {
            return "dummy";
        }

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }
    }
}
