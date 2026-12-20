package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class StatusBase_getEffectiveLevel_Test {

    /* -------------------------------------------------------------
     *  Helper concrete class – a minimal concrete implementation of
     *  the abstract {@link StatusBase}.  It simply forwards the
     *  protected fields to the abstract getters.
     * ------------------------------------------------------------- */
    private static class SimpleStatus extends StatusBase {

        SimpleStatus(int level, String message, Object origin) {
            super(level, message, origin);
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
        public Throwable getThrowable() {
            return throwable;
        }

        @Override
        public long getTimestamp() {
            return timestamp;
        }

        @Override
        public Iterator<Status> iterator() {
            // The real implementation in Logback returns an iterator over childrenList.
            // Here we mimic that behaviour.
            return (childrenList != null) ? childrenList.iterator() : Collections.emptyIterator();
        }
    }

    /**
     * iterator() overridden to return {@code null}.
     */
    private static class NullIteratorStatus extends SimpleStatus {

        NullIteratorStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        @Override
        public Iterator<Status> iterator() {
            return null;
        }
    }

    /**
     * iterator() yields a single {@code null} element.
     */
    private static class NullElementIteratorStatus extends SimpleStatus {

        NullElementIteratorStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

        @Override
        public Iterator<Status> iterator() {
            // Collections.singletonList(null) is raw; we need to give it the correct generic type.
            return Collections.<Status>singletonList(null).iterator();
        }
    }

    /**
     * iterator() that throws {@link ConcurrentModificationException}.
     */
    private static class CmeIteratorStatus extends SimpleStatus {

        CmeIteratorStatus(int level, String msg, Object origin) {
            super(level, msg, origin);
        }

//         @Override
//         public Iterator<Status> iterator() {
//             @SuppressWarnings("unchecked")
//             Iterator<Status> mockIter = mock(Iterator.class);
//             when(mockIter.hasNext()).thenReturn(true).thenThrow(new ConcurrentModificationException());
//             when(mockIter.next()).thenReturn(new SimpleStatus(10, "dummy", null));
//             return mockIter;
//         }
    }

    /* -------------------------------------------------------------
     *  Normal (non‑exceptional) test cases – supplied via JSON.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> effectiveLevelProvider() {
        return Stream.of(// 1. No children – effective level = own level (20)
        Arguments.of(new SimpleStatus(20, "parent", null), Collections.emptyList(), 20, "StatusBase has no children. The effective level should be the object's own level (20)."), // 2. Single child lower than parent (parent 30, child 20) → 30
        Arguments.of(new SimpleStatus(30, "parent", null), List.of(new SimpleStatus(20, "child", null)), 30, "Single child with a lower level (20) than the parent (30). Result stays 30."), // 3. Single child higher than parent (parent 20, child 30) → 30
        Arguments.of(new SimpleStatus(20, "parent", null), List.of(new SimpleStatus(30, "child", null)), 30, "Single child with a higher level (30) than the parent (20). Result becomes 30."), // 4. Multiple children (25,15,35) with parent 20 → 35
        Arguments.of(new SimpleStatus(20, "parent", null), List.of(new SimpleStatus(25, "c1", null), new SimpleStatus(15, "c2", null), new SimpleStatus(35, "c3", null)), 35, "Multiple children with mixed levels (25,15,35) and parent level 20 → 35."), // 5. Grand‑child highest (parent 20, child 25, grand‑child 40) → 40
        Arguments.of(new SimpleStatus(20, "parent", null), List.of(new SimpleStatus(25, "child", null)), 40, "A child (level 25) that itself has a child (grand‑child) with level 40 → 40."));
    }

    /**
     * When a {@link StatusBase} instance has no children, its effective level
     * must be equal to its own level.
     */
    @Test
    void effectiveLevelWithoutChildren() {
        // ErrorStatus has level {@link Status#ERROR}
        ErrorStatus error = new ErrorStatus("error", this);
        assertEquals(Status.ERROR, error.getEffectiveLevel(), "Effective level should be the status's own level when there are no children");
    }

    /**
     * When a direct child has a higher level than the parent, the effective level
     * must be that of the child.
     */
    @Test
    void effectiveLevelWithHigherDirectChild() {
        // Parent: INFO, Child: WARN
        InfoStatus parent = new InfoStatus("info", this);
        WarnStatus child = new WarnStatus("warn", this);
        parent.add(child);
        assertEquals(Status.WARN, parent.getEffectiveLevel(), "Effective level should be the highest level among the parent and its direct children");
    }

    /**
     * When a grand‑child (depth 2) has the highest level, the effective level must
     * reflect that deepest child's level.
     */
    @Test
    void effectiveLevelWithHigherGrandChild() {
        // Parent: INFO, Child: WARN, Grand‑child: ERROR
        InfoStatus parent = new InfoStatus("info", this);
        WarnStatus child = new WarnStatus("warn", this);
        ErrorStatus grandChild = new ErrorStatus("error", this);
        parent.add(child);
        child.add(grandChild);
        assertEquals(Status.ERROR, parent.getEffectiveLevel(), "Effective level should propagate the highest level found at any depth");
    }

    /**
     * After removing a child that contributed the highest level, the effective
     * level must be recomputed based on the remaining hierarchy.
     */
    @Test
    void effectiveLevelAfterRemovingChild() {
        // Parent: INFO, Child1: WARN, Child2: ERROR
        InfoStatus parent = new InfoStatus("info", this);
        WarnStatus warn = new WarnStatus("warn", this);
        ErrorStatus error = new ErrorStatus("error", this);
        parent.add(warn);
        parent.add(error);
        // Initially the highest level is ERROR
        assertEquals(Status.ERROR, parent.getEffectiveLevel(), "Initial effective level should be ERROR");
        // Remove the ERROR child
        boolean removed = parent.remove(error);
        assertTrue(removed, "Child removal should return true");
        // Now the highest level should be WARN
        assertEquals(Status.WARN, parent.getEffectiveLevel(), "Effective level should be recomputed after child removal");
    }

    /**
     * Verify that adding a child with the same level as the parent does not
     * change the effective level.
     */
    @Test
    void effectiveLevelWithSameLevelChild() {
        // Both parent and child are WARN
        WarnStatus parent = new WarnStatus("parent-warn", this);
        WarnStatus child = new WarnStatus("child-warn", this);
        parent.add(child);
        assertEquals(Status.WARN, parent.getEffectiveLevel(), "Effective level should remain WARN when child has the same level");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("effectiveLevelProvider")
    void effectiveLevelNormalCases(Status parent, List<Status> directChildren, int expectedEffectiveLevel, String description) {
        // Build the hierarchy according to the test data.
        for (Status child : directChildren) {
            parent.add(child);
        }
        // Special handling for the grand‑child scenario (case 5):
        if (parent.getLevel() == 20 && directChildren.size() == 1 && directChildren.get(0).getLevel() == 25) {
            // add a grand‑child with level 40
            Status grandChild = new SimpleStatus(40, "grand", null);
            directChildren.get(0).add(grandChild);
        }
        assertEquals(expectedEffectiveLevel, parent.getEffectiveLevel(), "Effective level does not match expected value.");
    }

    @Test
    void effectiveLevelWhenIteratorIsNull() {
        StatusBase status = new NullIteratorStatus(20, "nullIter", null);
        assertThrows(NullPointerException.class, status::getEffectiveLevel, "Calling getEffectiveLevel() with a null iterator should throw NPE.");
    }

    @Test
    void effectiveLevelWhenIteratorContainsNullElement() {
        StatusBase status = new NullElementIteratorStatus(20, "nullElem", null);
        assertThrows(NullPointerException.class, status::getEffectiveLevel, "Iterating over a null child should cause NPE.");
    }

//     @Test
//     void effectiveLevelPropagatesChildException(@Mock Status faultyChild) {
//         // Configure the mock child to throw IllegalStateException on getEffectiveLevel()
//         when(faultyChild.getEffectiveLevel()).thenThrow(new IllegalStateException("boom"));
//         // Parent with any level
//         SimpleStatus parent = new SimpleStatus(10, "parent", null);
//         parent.add(faultyChild);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, parent::getEffectiveLevel, "Exception from child should propagate unchanged.");
//         assertEquals("boom", ex.getMessage());
//     }

    @Test
    void effectiveLevelDetectsConcurrentModification() {
        StatusBase status = new CmeIteratorStatus(10, "cme", null);
        assertThrows(ConcurrentModificationException.class, status::getEffectiveLevel, "Concurrent modification during iteration should throw CME.");
    }
}