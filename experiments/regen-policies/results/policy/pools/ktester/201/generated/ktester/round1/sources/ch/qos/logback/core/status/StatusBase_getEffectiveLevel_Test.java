package ch.qos.logback.core.status;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class StatusBase_getEffectiveLevel_Test {

    /**
     * Supplies the test data for {@link #effectiveLevel_Parameterized(...)}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>parent level (int)</li>
     *   <li>list of child levels (List&lt;Integer&gt;)</li>
     *   <li>expected effective level (int)</li>
     *   <li>description (String) – used only for readability of the test name</li>
     * </ul>
     * </p>
     */
//     private static Stream<Arguments> effectiveLevelProvider() {
//         return Stream.of(// 1) No children – effective level equals parent's own level (INFO)
//         Arguments.of(StatusBase.INFO, Collections.emptyList(), StatusBase.INFO, "StatusBase instance with level INFO and no children."), // 2) Child lower than parent – effective level stays at INFO
//         Arguments.of(StatusBase.INFO, List.of(Status.DEBUG), StatusBase.INFO, "Parent INFO with a DEBUG child (lower level)."), // 3) Child higher than parent – effective level becomes WARN
//         Arguments.of(StatusBase.INFO, List.of(StatusBase.WARN), StatusBase.WARN, "Parent INFO with a WARN child (higher level)."), // 4) Multiple children – highest child level (ERROR) wins
//         Arguments.of(StatusBase.INFO, List.of(StatusBase.DEBUG, StatusBase.WARN, StatusBase.ERROR), StatusBase.ERROR, "Parent INFO with DEBUG, WARN and ERROR children – highest is ERROR."), // 5) Child with same level – result unchanged
//         Arguments.of(StatusBase.INFO, List.of(StatusBase.INFO), StatusBase.INFO, "Parent INFO with an INFO child (equal level)."), // 6) Children added in ascending order – highest (ERROR) should be returned
//         Arguments.of(StatusBase.DEBUG, List.of(StatusBase.INFO, StatusBase.WARN, StatusBase.ERROR), StatusBase.ERROR, "Parent DEBUG with INFO, WARN, ERROR children – highest appears last."));
//     }

    /**
     * Helper that creates a concrete {@link StatusBase} implementation matching the requested level.
     *
     * @param level   one of the constants defined in {@link Status}
     * @param msg     message for the status
     * @param origin  origin object (normally the test instance)
     * @return a concrete {@link StatusBase} (InfoStatus, WarnStatus, …)
     */
//     private static StatusBase createStatusByLevel(int level, String msg, Object origin) {
//         // The logback core library provides concrete subclasses for each level.
//         // We instantiate the appropriate one via a switch.
//         switch(level) {
//             case Status.DEBUG:
//                 return new DebugStatus(msg, origin);
//             case StatusBase.INFO:
//                 return new InfoStatus(msg, origin);
//             case StatusBase.WARN:
//                 return new WarnStatus(msg, origin);
//             case StatusBase.ERROR:
//                 return new ErrorStatus(msg, origin);
//             default:
//                 throw new IllegalArgumentException("Unsupported level: " + level);
//         }
//     }

    /**
     * When a {@link StatusBase} has no children, its effective level must be its own level.
     */
    @Test
    void effectiveLevel_NoChildren() {
        // INFO level (value 20000) – no children added.
        InfoStatus status = new InfoStatus("info message", this);
        assertEquals(StatusBase.INFO, status.getEffectiveLevel(), "Effective level should equal the status' own level when there are no children");
    }

    /**
     * Direct child with a higher level should raise the effective level.
     */
    @Test
    void effectiveLevel_DirectChildHigher() {
        // Parent is INFO, child is WARN (higher than INFO).
        InfoStatus parent = new InfoStatus("parent info", this);
        WarnStatus child = new WarnStatus("child warn", this);
        parent.add(child);
        assertEquals(StatusBase.WARN, parent.getEffectiveLevel(), "Effective level should be the highest level among the status and its direct children");
    }

    /**
     * A nested child (depth 2) with the highest level should be taken into account.
     */
    @Test
    void effectiveLevel_NestedChildHighest() {
        // Build hierarchy: INFO -> WARN -> ERROR
        InfoStatus root = new InfoStatus("root info", this);
        WarnStatus middle = new WarnStatus("middle warn", this);
        ErrorStatus leaf = new ErrorStatus("leaf error", this);
        root.add(middle);
        middle.add(leaf);
        assertEquals(StatusBase.ERROR, root.getEffectiveLevel(), "Effective level should propagate from the deepest child with the highest level");
    }

    /**
     * When several children exist, the method must return the maximum level among them.
     */
    @Test
    void effectiveLevel_MultipleChildren() {
        // Parent INFO, children: WARN, INFO, ERROR
        InfoStatus parent = new InfoStatus("parent", this);
        WarnStatus warnChild = new WarnStatus("warn child", this);
        InfoStatus infoChild = new InfoStatus("info child", this);
        ErrorStatus errorChild = new ErrorStatus("error child", this);
        parent.add(warnChild);
        parent.add(infoChild);
        parent.add(errorChild);
        assertEquals(StatusBase.ERROR, parent.getEffectiveLevel(), "Effective level should be the maximum level among all direct children");
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – parameterised tests derived from the JSON data
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("effectiveLevelProvider")
    @DisplayName("Effective level – normal hierarchy handling")
    void effectiveLevel_Parameterized(int parentLevel, List<Integer> childLevels, int expectedEffectiveLevel, String description) {
        // Build a parent status of the requested level
        StatusBase parent = createStatusByLevel(parentLevel, "parent", this);
        // Add children according to the supplied list
        for (int childLevel : childLevels) {
            StatusBase child = createStatusByLevel(childLevel, "child-" + childLevel, this);
            parent.add(child);
        }
        assertEquals(expectedEffectiveLevel, parent.getEffectiveLevel(), "Effective level does not match expectation: " + description);
    }

    @Test
    @DisplayName("Null child element inside children list causes NullPointerException")
    void effectiveLevel_NullChildInList_ThrowsNPE() throws Exception {
        // Use a concrete status (InfoStatus) and inject a list containing a null element.
        InfoStatus parent = new InfoStatus("parent", this);
        // Directly set the private field 'childrenList' via reflection.
        Field childrenField = StatusBase.class.getDeclaredField("childrenList");
        childrenField.setAccessible(true);
        List<Status> listWithNull = new ArrayList<>();
        // the problematic entry
        listWithNull.add(null);
        childrenField.set(parent, listWithNull);
        // The method should throw NPE when it tries to call getEffectiveLevel() on the null child.
        assertThrows(NullPointerException.class, parent::getEffectiveLevel, "Expected NullPointerException when a null child is present in the iterator");
    }

    @Test
    @DisplayName("Iterator method returns null – NullPointerException")
    void effectiveLevel_NullIterator_ThrowsNPE() {
        // Subclass that deliberately returns null from iterator()
        StatusBase broken = new StatusBase(StatusBase.INFO, "broken", this) {

            @Override
            public int getLevel() {
                return StatusBase.INFO;
            }

            @Override
            public String getMessage() {
                return "broken";
            }

            @Override
            public Object getOrigin() {
                return this;
            }

            @Override
            public Iterator<Status> iterator() {
                // force NPE inside getEffectiveLevel()
                return null;
            }

            @Override
            public void add(Status child) {
                // no‑op for this test
            }

            @Override
            public boolean remove(Status statusToRemove) {
                // no‑op for this test – return false as nothing was removed
                return false;
            }

            @Override
            public boolean hasChildren() {
                return false;
            }

            @Override
            public long getTimestamp() {
                return System.currentTimeMillis();
            }

            @Override
            public Throwable getThrowable() {
                return null;
            }
        };
        assertThrows(NullPointerException.class, broken::getEffectiveLevel, "Expected NullPointerException when iterator() returns null");
    }

    @Test
    @DisplayName("Child throws IllegalStateException – exception propagates")
    void effectiveLevel_ChildThrowsIllegalStateException_Propagates() {
        // Parent status (INFO)
        InfoStatus parent = new InfoStatus("parent", this);
        // Mock child that throws when getEffectiveLevel() is invoked
        Status misbehavingChild = Mockito.mock(Status.class);
        Mockito.when(misbehavingChild.getEffectiveLevel()).thenThrow(new IllegalStateException("boom"));
        // The mock also needs to return a level for other methods that might be called.
        Mockito.when(misbehavingChild.getLevel()).thenReturn(StatusBase.INFO);
        parent.add(misbehavingChild);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, parent::getEffectiveLevel, "Expected IllegalStateException to propagate from child");
        assertEquals("boom", thrown.getMessage());
    }
}