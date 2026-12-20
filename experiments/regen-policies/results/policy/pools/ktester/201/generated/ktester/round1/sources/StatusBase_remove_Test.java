package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusBase_remove_Test {

    private InfoStatus parent;

    private ErrorStatus child;

    private WarnStatus anotherChild;

    /**
     * Minimal {@link Status} implementation that bases {@code equals} and
     * {@code hashCode} on {@code level}, {@code message} and {@code origin}.
     */
    private static class SimpleStatus implements Status {

        private final int level;

        private final String message;

        private final Object origin;

        private final List<Status> children = new ArrayList<>();

        SimpleStatus(int level, String message, Object origin) {
            this.level = level;
            this.message = message;
            this.origin = origin;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public int getEffectiveLevel() {
            // For this simple implementation the effective level is the same as the level.
            return level;
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public Object getOrigin() {
            return origin;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public synchronized void add(Status child) {
            children.add(child);
        }

        @Override
        public synchronized boolean hasChildren() {
            return !children.isEmpty();
        }

        @Override
        public synchronized Iterator<Status> iterator() {
            return Collections.unmodifiableList(children).iterator();
        }

        @Override
        public synchronized boolean remove(Status status) {
            return children.remove(status);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Status))
                return false;
            Status that = (Status) o;
            return level == that.getLevel() && Objects.equals(message, that.getMessage()) && Objects.equals(origin, that.getOrigin());
        }

        @Override
        public int hashCode() {
            return Objects.hash(level, message, origin);
        }

        @Override
        public String toString() {
            return "SimpleStatus{" + "level=" + level + ", message='" + message + '\'' + '}';
        }
    }

    /**
     * A {@link Status} whose {@code equals} method always throws a
     * {@link RuntimeException}. Used to verify exception propagation.
     */
    private static class ExplodingStatus implements Status {

        @Override
        public int getLevel() {
            return 0;
        }

        @Override
        public int getEffectiveLevel() {
            // Same as getLevel for this test implementation.
            return 0;
        }

        @Override
        public String getMessage() {
            return "exploding";
        }

        @Override
        public Object getOrigin() {
            return null;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

        @Override
        public long getTimestamp() {
            return System.currentTimeMillis();
        }

        @Override
        public void add(Status child) {
            // no‑op
        }

        @Override
        public boolean hasChildren() {
            return false;
        }

        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public boolean remove(Status status) {
            return false;
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("boom");
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public String toString() {
            return "ExplodingStatus";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh parent status for each test.
        parent = new InfoStatus("parent", this);
        child = new ErrorStatus("child", this);
        anotherChild = new WarnStatus("another", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        parent = null;
        child = null;
        anotherChild = null;
    }

    /**
     * Replaces the private {@code childrenList} with the supplied list.
     */
    private static void setChildrenList(StatusBase statusBase, List<Status> list) {
        try {
            Field f = StatusBase.class.getDeclaredField("childrenList");
            f.setAccessible(true);
            f.set(statusBase, list);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void removeExistingChild_returnsTrue_andRemovesIt() {
        // given
        parent.add(child);
        assertTrue(parent.hasChildren(), "pre‑condition: child must be present");
        // when
        boolean result = parent.remove(child);
        // then
        assertTrue(result, "remove should return true for an existing child");
        assertFalse(parent.iterator().hasNext(), "iterator should be empty after removal");
        assertFalse(parent.hasChildren(), "hasChildren should be false after removal");
    }

    @Test
    void removeNonExistingChild_returnsFalse_andLeavesListIntact() {
        // given
        parent.add(child);
        // 'anotherChild' has never been added.
        assertTrue(parent.hasChildren(), "pre‑condition: parent must have at least one child");
        // when
        boolean result = parent.remove(anotherChild);
        // then
        assertFalse(result, "remove should return false when the child is not present");
        // The original child should still be there.
        assertTrue(parent.iterator().hasNext(), "iterator should still contain the original child");
        assertEquals(child, parent.iterator().next(), "the original child must remain unchanged");
    }

    @Test
    void removeNullArgument_returnsFalse_andDoesNotThrow() {
        // given
        parent.add(child);
        assertTrue(parent.hasChildren(), "pre‑condition: parent must have a child");
        // when
        boolean result = parent.remove(null);
        // then
        assertFalse(result, "remove should return false when passed null");
        assertTrue(parent.iterator().hasNext(), "existing child must still be present");
    }

    @Test
    void removeWhenNoChildren_returnsFalse() {
        // parent has never had a child added; childrenList is null.
        assertFalse(parent.hasChildren(), "pre‑condition: parent must have no children");
        // when
        boolean result = parent.remove(child);
        // then
        assertFalse(result, "remove should return false when childrenList is null");
    }

    /**
     * Returns the private {@code childrenList} field of a {@link StatusBase}
     * instance via reflection.  Used only in tests that need to inject
     * special values (e.g. {@code null}) that the public API does not allow.
     */
    @SuppressWarnings("unchecked")
    private static List<Status> getChildrenList(StatusBase statusBase) {
        try {
            Field f = StatusBase.class.getDeclaredField("childrenList");
            f.setAccessible(true);
            return (List<Status>) f.get(statusBase);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Group: remove method – childrenList is null
     */
    @Test
    void removeWhenChildrenListIsNull_returnsFalse() {
        // childrenList is never initialised (parent created in @BeforeEach)
        SimpleStatus anyStatus = new SimpleStatus(0, "any", null);
        assertFalse(parent.remove(anyStatus), "remove must return false when childrenList is null");
    }

    /**
     * Group: remove method – successful removal from non‑empty list
     */
    @Test
    void removeExistingChildFromListWithTwoElements_returnsTrue() {
        SimpleStatus childStatus = new SimpleStatus(1, "child", null);
        SimpleStatus dummy = new SimpleStatus(2, "dummy", null);
        parent.add(childStatus);
        parent.add(dummy);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(childStatus);
        assertTrue(result, "remove should return true when the element exists");
        // Verify that the remaining element is still present.
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext());
        assertEquals(dummy, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Group: remove method – status not present in list
     */
    @Test
    void removeMissingStatus_returnsFalse() {
        SimpleStatus missingStatus = new SimpleStatus(3, "missing", null);
        // add a different status
        parent.add(child);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(missingStatus);
        assertFalse(result, "remove must return false when status is not in the list");
        assertTrue(parent.hasChildren(), "list must stay unchanged");
    }

    /**
     * Group: remove method – empty childrenList
     */
    @Test
    void removeFromExplicitlyEmptyChildrenList_returnsFalse() {
        // Initialise the list via add, then clear it.
        parent.add(child);
        List<Status> list = getChildrenList(parent);
        // now childrenList is non‑null but empty
        list.clear();
        assertFalse(parent.hasChildren());
        SimpleStatus anyStatus = new SimpleStatus(1, "any", null);
        boolean result = parent.remove(anyStatus);
        assertFalse(result, "remove must return false for empty list");
        assertFalse(parent.hasChildren());
    }

    /**
     * Group: remove method – null argument with non‑null list
     */
    @Test
    void removeNullWhenListDoesNotContainNull_returnsFalse() {
        parent.add(child);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(null);
        assertFalse(result, "remove(null) must return false when list has no null entry");
        assertTrue(parent.hasChildren());
    }

    /**
     * Group: remove method – null argument present in list
     *
     * The public {@code add} method does not allow {@code null}, so we
     * inject a {@code null} entry via reflection.
     */
    @Test
    void removeNullWhenListContainsNull_returnsTrue() {
        // Force a non‑null list containing a null entry.
        setChildrenList(parent, new ArrayList<>(Collections.singletonList(null)));
        // hasChildren checks list != null, not emptiness
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(null);
        assertTrue(result, "remove(null) must return true when a null entry exists");
        assertFalse(parent.iterator().hasNext(), "list should be empty after removal");
    }

    /**
     * Group: remove method – equal but different instance
     */
    @Test
    void removeEqualButDifferentInstance_returnsTrue() {
        SimpleStatus original = new SimpleStatus(2, "duplicate", this);
        // equals based on content
        SimpleStatus duplicate = new SimpleStatus(2, "duplicate", this);
        parent.add(original);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(duplicate);
        assertTrue(result, "remove must succeed for an equal but distinct instance");
        assertFalse(parent.hasChildren(), "list should be empty after removal");
    }

    /**
     * Group: remove method – removal does not search nested children
     */
    @Test
    void removeGrandChild_notFoundInTopLevelList_returnsFalse() {
        // top‑level child
        SimpleStatus topChild = new SimpleStatus(3, "top", null);
        // grand‑child that will be added to the top child
        SimpleStatus grandChild = new SimpleStatus(4, "grand", null);
        // Add grandChild to topChild via its add method
        topChild.add(grandChild);
        // Add topChild to parent
        parent.add(topChild);
        assertTrue(parent.hasChildren());
        // Attempt to remove grandChild directly from parent
        boolean result = parent.remove(grandChild);
        assertFalse(result, "remove must not search nested children");
        // Ensure topChild is still present
        assertTrue(parent.iterator().hasNext());
        assertEquals(topChild, parent.iterator().next());
    }

    /**
     * Group: remove method – multiple identical statuses
     */
    @Test
    void removeOneOfMultipleIdenticalStatuses_leavesOneRemaining() {
        SimpleStatus duplicate1 = new SimpleStatus(5, "dup", null);
        // equal to duplicate1
        SimpleStatus duplicate2 = new SimpleStatus(5, "dup", null);
        parent.add(duplicate1);
        parent.add(duplicate2);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(duplicate1);
        assertTrue(result, "remove should succeed for one of the identical entries");
        // After removal there must be exactly one element left and it must be equal to duplicate2
        List<Status> remaining = new ArrayList<>();
        parent.iterator().forEachRemaining(remaining::add);
        assertEquals(1, remaining.size(), "exactly one element should remain");
        assertEquals(duplicate2, remaining.get(0), "the remaining element must be the other duplicate");
    }

    /**
     * Group: remove method – iterator reflects removal
     */
    @Test
    void iteratorDoesNotContainRemovedElement() {
        SimpleStatus childToRemove = new SimpleStatus(6, "removeMe", null);
        SimpleStatus other = new SimpleStatus(7, "stay", null);
        parent.add(childToRemove);
        parent.add(other);
        assertTrue(parent.hasChildren());
        boolean result = parent.remove(childToRemove);
        assertTrue(result, "removal must succeed");
        // Verify iterator content
        List<Status> afterRemoval = new ArrayList<>();
        parent.iterator().forEachRemaining(afterRemoval::add);
        assertEquals(1, afterRemoval.size(), "only one element should remain");
        assertEquals(other, afterRemoval.get(0), "the remaining element must be the one not removed");
    }

    /**
     * Group: remove method – exception from status equals
     *
     * The {@link ExplodingStatus} overrides {@code equals} to always throw.
     */
    @Test
    void removeWhenEqualsThrows_propagatesRuntimeException() {
        ExplodingStatus exploding = new ExplodingStatus();
        // ensure childrenList is non‑null
        parent.add(child);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> parent.remove(exploding), "remove must propagate RuntimeException thrown from equals");
        assertEquals("boom", thrown.getMessage());
    }
}
