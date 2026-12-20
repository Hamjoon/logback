package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusBase_getEffectiveLevel_Test {

    /* -----------------------------------------------------------
     * Helper concrete class that allows us to set any level value.
     * ----------------------------------------------------------- */
    private static class SimpleStatus extends StatusBase {

        SimpleStatus(int level, String message, Object origin) {
            // StatusBase has a constructor (int level, String message, Object origin)
            super(level, message, origin);
        }
    }

    /* -----------------------------------------------------------
     * Subclass that deliberately returns a null iterator.
     * ----------------------------------------------------------- */
    private static class NullIteratorStatus extends SimpleStatus {

        NullIteratorStatus(int level) {
            super(level, "null‑iterator", null);
        }

        @Override
        public synchronized Iterator<Status> iterator() {
            // force NPE in getEffectiveLevel()
            return null;
        }
    }

    /* -----------------------------------------------------------
     * Parameter factories – one per JSON group.
     * ----------------------------------------------------------- */
    private static Stream<Arguments> noChildrenProvider() {
        return Stream.of(// root level 200, no children → expect 200
        Arguments.of(200, List.of(), 200));
    }

    private static Stream<Arguments> singleChildHigherProvider() {
        return Stream.of(// root 200, child 300 → expect 300
        Arguments.of(200, List.of(300), 300));
    }

    private static Stream<Arguments> singleChildLowerProvider() {
        return Stream.of(// root 200, child 100 → expect 200
        Arguments.of(200, List.of(100), 200));
    }

    private static Stream<Arguments> multipleChildrenMixedProvider() {
        return Stream.of(// root 200, children 100, 300, 400 → expect 400
        Arguments.of(200, List.of(100, 300, 400), 400));
    }

    private static Stream<Arguments> nestedChildHigherProvider() {
        return Stream.of(// root 200 → child 300 → grand‑child 500 → expect 500
        Arguments.of(200, List.of(300, 500), 500));
    }

    private static Stream<Arguments> allChildrenLowerOrEqualProvider() {
        return Stream.of(// root 300, children 300 and 200 → expect 300
        Arguments.of(300, List.of(300, 200), 300));
    }

    @Test
    void effectiveLevelWhenNoChildren() {
        // The root status has level ERROR and no children.
        ErrorStatus root = new ErrorStatus("root error", this);
        assertEquals(Status.ERROR, root.getEffectiveLevel(), "Effective level should be the root's own level when there are no children");
    }

    @Test
    void effectiveLevelOneLevelDeep() {
        // Root is INFO, child is WARN → effective level should be WARN.
        InfoStatus root = new InfoStatus("info root", this);
        WarnStatus child = new WarnStatus("warning child", this);
        root.add(child);
        assertEquals(Status.WARN, root.getEffectiveLevel(), "Effective level should be the highest level among root and its direct children");
    }

    @Test
    void effectiveLevelTwoLevelsDeep() {
        // Root INFO → child WARN → grand‑child ERROR.
        // The highest level in the hierarchy is ERROR, so that should be returned.
        InfoStatus root = new InfoStatus("info root", this);
        WarnStatus child = new WarnStatus("warning child", this);
        ErrorStatus grandChild = new ErrorStatus("error grandchild", this);
        root.add(child);
        child.add(grandChild);
        assertEquals(Status.ERROR, root.getEffectiveLevel(), "Effective level should be the highest level found in the whole subtree");
    }

    @Test
    void effectiveLevelIgnoresLowerChildren() {
        // Root WARN, child INFO → effective level should stay WARN.
        WarnStatus root = new WarnStatus("warning root", this);
        InfoStatus child = new InfoStatus("info child", this);
        root.add(child);
        assertEquals(Status.WARN, root.getEffectiveLevel(), "Effective level must not be lowered by children with a lower level");
    }

    @ParameterizedTest(name = "[{index}] root={0}, children={1} → expected={2}")
    @MethodSource("noChildrenProvider")
    void effectiveLevel_NoChildren(int rootLevel, List<Integer> childLevels, int expected) {
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        // no children added
        assertEquals(expected, root.getEffectiveLevel(), "Effective level should be the root's own level when there are no children");
    }

    @ParameterizedTest(name = "[{index}] root={0}, child={1} → expected={2}")
    @MethodSource("singleChildHigherProvider")
    void effectiveLevel_SingleChildHigher(int rootLevel, List<Integer> childLevels, int expected) {
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        SimpleStatus child = new SimpleStatus(childLevels.get(0), "child", this);
        root.add(child);
        assertEquals(expected, root.getEffectiveLevel(), "Effective level should be the highest level among root and its direct children");
    }

    @ParameterizedTest(name = "[{index}] root={0}, child={1} → expected={2}")
    @MethodSource("singleChildLowerProvider")
    void effectiveLevel_SingleChildLower(int rootLevel, List<Integer> childLevels, int expected) {
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        SimpleStatus child = new SimpleStatus(childLevels.get(0), "child", this);
        root.add(child);
        assertEquals(expected, root.getEffectiveLevel(), "Effective level must not be lowered by a child with a lower level");
    }

    @ParameterizedTest(name = "[{index}] root={0}, children={1} → expected={2}")
    @MethodSource("multipleChildrenMixedProvider")
    void effectiveLevel_MultipleChildrenMixed(int rootLevel, List<Integer> childLevels, int expected) {
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        for (int lvl : childLevels) {
            root.add(new SimpleStatus(lvl, "child-" + lvl, this));
        }
        assertEquals(expected, root.getEffectiveLevel(), "Effective level should be the maximum level among all direct children");
    }

    @ParameterizedTest(name = "[{index}] root={0}, chain={1} → expected={2}")
    @MethodSource("nestedChildHigherProvider")
    void effectiveLevel_NestedChildHigher(int rootLevel, List<Integer> chainLevels, int expected) {
        // chainLevels[0] = direct child, chainLevels[1] = grand‑child, etc.
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        SimpleStatus current = root;
        for (int lvl : chainLevels) {
            SimpleStatus next = new SimpleStatus(lvl, "node-" + lvl, this);
            current.add(next);
            current = next;
        }
        assertEquals(expected, root.getEffectiveLevel(), "Effective level should propagate the highest level from any depth");
    }

    @ParameterizedTest(name = "[{index}] root={0}, children={1} → expected={2}")
    @MethodSource("allChildrenLowerOrEqualProvider")
    void effectiveLevel_AllChildrenLowerOrEqual(int rootLevel, List<Integer> childLevels, int expected) {
        SimpleStatus root = new SimpleStatus(rootLevel, "root", this);
        for (int lvl : childLevels) {
            root.add(new SimpleStatus(lvl, "child-" + lvl, this));
        }
        assertEquals(expected, root.getEffectiveLevel(), "Effective level stays at root level when no child exceeds it");
    }

    @Test
    void effectiveLevel_IteratorReturnsNull_ThrowsNPE() {
        NullIteratorStatus root = new NullIteratorStatus(200);
        // Adding a child is irrelevant – the NPE occurs before iteration over children.
        assertThrows(NullPointerException.class, root::getEffectiveLevel, "When iterator() returns null, getEffectiveLevel() should throw NullPointerException");
    }
}
