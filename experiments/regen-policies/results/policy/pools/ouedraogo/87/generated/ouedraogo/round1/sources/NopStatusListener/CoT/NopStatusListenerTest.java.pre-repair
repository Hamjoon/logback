package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Test suite for {@link NopStatusListener}.
 * <p>
 * The class under test implements {@link StatusListener} and provides a no‑operation
 * implementation of {@link StatusListener#addStatusEvent(Status)}. The default method
 * {@link StatusListener#isResetResistant()} is also exercised.
 * </p>
 */
public class NopStatusListenerTest {

    /**
     * Minimal concrete implementation of the {@link Status} interface.
     * It stores a few fields and a mutable list of child {@link Status} objects.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final Object origin;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, Object origin, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.origin = origin;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return !children.isEmpty(); }
        @Override public void add(Status child) { children.add(child); }
        @Override public boolean remove(Status child) { return children.remove(child); }
        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // Helper methods for test assertions
        List<Status> getChildrenSnapshot() { return new ArrayList<>(children); }
    }

    /*** 1. Public methods extracted from NopStatusListener ***/
    // public void addStatusEvent(Status status)
    // (inherited) public default boolean isResetResistant()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testAddStatusEventDoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(0, this, "test message", null, System.currentTimeMillis());

        // The method should execute without throwing any exception.
        listener.addStatusEvent(status);
    }

    @Test
    public void testAddStatusEventWithNullDoesNotThrow() {
        NopStatusListener listener = new NopStatusListener();

        // Passing null must not result in NullPointerException because the implementation is a nop.
        listener.addStatusEvent(null);
    }

    @Test
    public void testAddStatusEventDoesNotModifyStatus() {
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(1, "origin", "msg", new RuntimeException("boom"), 123456789L);
        SimpleStatus child = new SimpleStatus(0, null, "child", null, 0L);
        status.add(child);

        // Capture state before invocation
        int levelBefore = status.getLevel();
        Object originBefore = status.getOrigin();
        String messageBefore = status.getMessage();
        Throwable throwableBefore = status.getThrowable();
        long timestampBefore = status.getTimestamp();
        List<Status> childrenBefore = status.getChildrenSnapshot();

        // Invoke the nop method
        listener.addStatusEvent(status);

        // Verify that none of the observable state has changed
        assertEquals(levelBefore, status.getLevel());
        assertEquals(originBefore, status.getOrigin());
        assertEquals(messageBefore, status.getMessage());
        assertEquals(throwableBefore, status.getThrowable());
        assertEquals(timestampBefore, status.getTimestamp());
        assertEquals(childrenBefore, status.getChildrenSnapshot());
    }

    /*** 3. Edge‑case & exception handling tests ***/

    @Test
    public void testAddStatusEventWithStatusHavingMultipleChildren() {
        NopStatusListener listener = new NopStatusListener();

        SimpleStatus parent = new SimpleStatus(2, "parent", "parentMsg", null, 0L);
        SimpleStatus child1 = new SimpleStatus(0, "c1", "msg1", null, 1L);
        SimpleStatus child2 = new SimpleStatus(1, "c2", "msg2", null, 2L);
        parent.add(child1);
        parent.add(child2);

        // Ensure children are present before the call
        assertTrue(parent.hasChildren());
        assertEquals(2, parent.getChildrenSnapshot().size());

        // Call the nop method – it must not alter the children collection
        listener.addStatusEvent(parent);

        assertTrue(parent.hasChildren());
        assertEquals(2, parent.getChildrenSnapshot().size());
        assertTrue(parent.getChildrenSnapshot().contains(child1));
        assertTrue(parent.getChildrenSnapshot().contains(child2));
    }

    @Test
    public void testIsResetResistantDefaultBehavior() {
        // The default implementation of isResetResistant() in the interface is expected to return false.
        StatusListener listener = new NopStatusListener();
        assertFalse("NopStatusListener should not be reset‑resistant by default", listener.isResetResistant());
    }

    /*** 4. Additional sanity test for repeated invocations ***/

    @Test
    public void testRepeatedAddStatusEventCalls() {
        NopStatusListener listener = new NopStatusListener();
        SimpleStatus status = new SimpleStatus(0, null, "repeat", null, System.currentTimeMillis());

        // Call the method many times to ensure idempotency and lack of side effects.
        for (int i = 0; i < 100; i++) {
            listener.addStatusEvent(status);
        }

        // No exception means the test passes; we also verify that status is unchanged.
        assertEquals("repeat", status.getMessage());
    }
}
