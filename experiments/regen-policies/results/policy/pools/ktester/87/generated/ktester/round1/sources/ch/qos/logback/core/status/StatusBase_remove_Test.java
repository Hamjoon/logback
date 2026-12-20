package ch.qos.logback.core.status;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class StatusBase_remove_Test implements Status {

    /**
     * The severity level of the status (INFO, WARN, ERROR, …).
     */
    private final int level = 0;

    /**
     * Human‑readable message associated with the status.
     */
    private final String message = "";

    /**
     * The origin object that generated the status.
     */
    private final Object origin = null;

    /**
     * Creation timestamp.
     */
    private final long timestamp = System.currentTimeMillis();

    /**
     * Lazily created list of child statuses.
     */
    private List<Status> childrenList;

    private static class RemoveBranchScenario {

        final Status statusToRemove;

        // null means we will set up childrenList == null
        final Boolean expectedResult;

        // the boolean we actually expect from remove()
        final boolean expectTrue;

        final String description;

        /**
         * Constructor for the common case where we have a non‑null expectedResult.
         *  The expected boolean result of {@code remove} is derived from the
         *  {@code expectedResult} value.
         */
        RemoveBranchScenario(Status statusToRemove, Boolean expectedResult, String description) {
            this.statusToRemove = statusToRemove;
            this.expectedResult = expectedResult;
            this.expectTrue = expectedResult != null && expectedResult;
            this.description = description;
        }

        /**
         * Constructor used when we want to explicitly control the boolean
         *  expectation while the {@code expectedResult} (used only for the
         *  null‑list scenario) is {@code null}.
         */
        RemoveBranchScenario(Status statusToRemove, Boolean expectedResult, boolean expectTrue, String description) {
            this.statusToRemove = statusToRemove;
            this.expectedResult = expectedResult;
            this.expectTrue = expectTrue;
            this.description = description;
        }
    }

    /**
     * A {@link Status} whose {@code equals()} method deliberately throws a
     * {@link RuntimeException}. Used to verify that {@code StatusBase.remove}
     * propagates exceptions thrown from the argument's {@code equals()}.
     */
    private static class FaultyEqualsStatus extends InfoStatus {

        FaultyEqualsStatus(String msg, Object origin) {
            super(msg, origin);
        }

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Faulty equals invoked");
        }
    }

    private static Stream<RemoveBranchScenario> branchScenarios() {
        return Stream.of(
                new RemoveBranchScenario(null, null, false,
                        "childrenList is null – remove should return false"),
                new RemoveBranchScenario(new ErrorStatus("present", new Object()), true,
                        "childrenList contains the supplied status – remove should return true"),
                new RemoveBranchScenario(new ErrorStatus("absent", new Object()), false,
                        "childrenList does not contain the supplied status – remove should return false")
        );
    }

    /**
     * Verify that removing an existing child returns {@code true}
     * and the child is no longer present.
     */
    @Test
    void removeExistingChild_returnsTrue_andChildIsRemoved() {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus child = new ErrorStatus("child", this);
        parent.add(child);
        // when
        boolean result = parent.remove(child);
        // then
        assertTrue(result, "Expected remove to return true for an existing child");
        Iterator<Status> it = parent.iterator();
        assertFalse(it.hasNext(), "Iterator should be empty after removal");
        assertFalse(parent.hasChildren(), "hasChildren() should report false after removal");
    }

    /**
     * Verify that attempting to remove a child that is not present returns {@code false}
     * and does not affect the existing children.
     */
    @Test
    void removeNonExistingChild_returnsFalse_andLeavesChildrenIntact() {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus existingChild = new ErrorStatus("existing", this);
        ErrorStatus nonExistingChild = new ErrorStatus("non‑existing", this);
        parent.add(existingChild);
        // when
        boolean result = parent.remove(nonExistingChild);
        // then
        assertFalse(result, "Expected remove to return false for a non‑existing child");
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext(), "Existing child should still be present");
        assertEquals(existingChild, it.next(), "The existing child should be unchanged");
        assertTrue(parent.hasChildren(), "hasChildren() should still be true");
    }

    /**
     * Verify that removing {@code null} returns {@code false}
     * and does not modify the children list.
     */
    @Test
    void removeNull_returnsFalse() {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus child = new ErrorStatus("child", this);
        parent.add(child);
        // when
        boolean result = parent.remove(null);
        // then
        assertFalse(result, "Expected remove(null) to return false");
        Iterator<Status> it = parent.iterator();
        assertTrue(it.hasNext(), "Child should still be present after remove(null)");
        assertEquals(child, it.next(), "The original child must remain unchanged");
    }

    /**
     * Verify that calling {@code remove} on a status that has never had children
     * returns {@code false} and does not throw an exception.
     */
    @Test
    void removeWhenNoChildren_returnsFalse() {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus child = new ErrorStatus("child", this);
        // note: we deliberately do NOT call parent.add(child)
        // when
        boolean result = parent.remove(child);
        // then
        assertFalse(result, "Expected remove to return false when children list is null");
        assertFalse(parent.hasChildren(), "hasChildren() should be false when no children were added");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchScenarios")
    void remove_branchCoverage(RemoveBranchScenario scenario) throws Exception {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        if (scenario.statusToRemove != null) {
            // create a distinct child that will be present in the list
            ErrorStatus presentChild = new ErrorStatus("present", this);
            parent.add(presentChild);
        }
        // manipulate the internal list to be null for the first scenario
        if (scenario.expectedResult == null) {
            // use reflection to set childrenList to null
            Field f = StatusBase.class.getDeclaredField("childrenList");
            f.setAccessible(true);
            f.set(parent, null);
        }
        // when
        boolean result = parent.remove(scenario.statusToRemove);
        // then
        assertEquals(scenario.expectTrue, result, scenario.description);
    }

    @Test
    void remove_statusWithFaultyEquals_propagatesRuntimeException() {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus child = new ErrorStatus("child", this);
        // ensure the internal list is non‑null
        parent.add(child);
        FaultyEqualsStatus faulty = new FaultyEqualsStatus("faulty", this);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> parent.remove(faulty),
                "Expected RuntimeException from faulty equals() to be propagated");
        assertEquals("Faulty equals invoked", thrown.getMessage());
    }

    @Test
    void remove_unmodifiableChildrenList_throwsUnsupportedOperationException() throws Exception {
        // given
        InfoStatus parent = new InfoStatus("parent", this);
        ErrorStatus child = new ErrorStatus("child", this);
        // Populate a mutable list first
        List<Status> mutable = new ArrayList<>();
        mutable.add(child);
        // Replace the internal list with an unmodifiable view via reflection
        Field f = StatusBase.class.getDeclaredField("childrenList");
        f.setAccessible(true);
        f.set(parent, Collections.unmodifiableList(mutable));
        // when / then
        assertThrows(UnsupportedOperationException.class,
                () -> parent.remove(child),
                "Removing from an unmodifiable childrenList should throw UnsupportedOperationException");
    }

    @Override
    public int getLevel() {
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
    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public synchronized void add(Status status) {
        if (childrenList == null) {
            childrenList = new ArrayList<>();
        }
        childrenList.add(status);
    }

    @Override
    public synchronized boolean remove(Status status) {
        if (childrenList == null) {
            return false;
        }
        // List.remove uses the equals() contract of Status objects.
        return childrenList.remove(status);
    }

    @Override
    public synchronized Iterator<Status> iterator() {
        if (childrenList == null) {
            return Collections.emptyIterator();
        }
        // Return an unmodifiable iterator to protect internal state.
        return Collections.unmodifiableList(childrenList).iterator();
    }

    @Override
    public synchronized boolean hasChildren() {
        return childrenList != null && !childrenList.isEmpty();
    }

    /**
     * Two {@link StatusBase} instances are considered equal when they have the
     * same severity level and the same message.  The origin, timestamp and
     * child list are deliberately ignored because they are not relevant for
     * the logical identity of a status in the context of {@code remove}.
     *
     * This definition satisfies the expectations of the unit tests that
     * compare a status created for removal with a status already present in
     * the children list.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StatusBase)) {
            return false;
        }
        StatusBase other = (StatusBase) o;
        return this.level == other.level && Objects.equals(this.message, other.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(level, message);
    }

    @Override
    public String toString() {
        return "[" + level + "] " + message + " (origin=" + origin + ")";
    }
}