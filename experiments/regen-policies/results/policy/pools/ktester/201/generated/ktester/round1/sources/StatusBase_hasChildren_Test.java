package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusBase_hasChildren_Test {

    // concrete subclass of StatusBase used for testing
    private InfoStatus status;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance before each test
        status = new InfoStatus("root status", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC and avoid accidental reuse
        status = null;
    }

    private static Stream<Arguments> provideChildCounts() {
        return Stream.of(// single child
        Arguments.of(1, true), // multiple children
        Arguments.of(3, true));
    }

    @Test
    void hasChildren_returnsFalseWhenNoChildrenAdded() {
        // given: a freshly created status (no children)
        // when
        boolean result = status.hasChildren();
        // then
        assertFalse(result, "hasChildren() should return false when no children are present");
    }

    @Test
    void hasChildren_returnsTrueAfterAddingAChild() {
        // given
        ErrorStatus child = new ErrorStatus("error child", this);
        // when
        status.add(child);
        // then
        assertTrue(status.hasChildren(), "hasChildren() should return true after a child is added");
    }

    @Test
    void hasChildren_returnsFalseAfterRemovingTheOnlyChild() {
        // given
        ErrorStatus child = new ErrorStatus("error child", this);
        status.add(child);
        assertTrue(status.hasChildren(), "pre‑condition failed: child should be present");
        // when
        boolean removed = status.remove(child);
        // then
        assertTrue(removed, "remove() should report successful removal");
        assertFalse(status.hasChildren(), "hasChildren() should return false after the only child is removed");
    }

    @Test
    void hasChildren_isUnaffectedByAttemptingToRemoveNonExistingChild() {
        // given
        ErrorStatus existing = new ErrorStatus("existing", this);
        status.add(existing);
        assertTrue(status.hasChildren(), "pre‑condition failed: existing child should be present");
        // when
        boolean removed = status.remove(new WarnStatus("non‑existing", this));
        // then
        assertFalse(removed, "remove() should return false when the child does not exist");
        assertTrue(status.hasChildren(), "hasChildren() should still be true when removal failed");
    }

    @Test
    void hasChildren_returnsFalseWhenChildrenListIsNull() {
        // given: a new StatusBase instance via an anonymous subclass that does not touch childrenList
        StatusBase custom = new StatusBase(Status.INFO, "custom", this) {
        };
        // when
        boolean result = custom.hasChildren();
        // then
        assertFalse(result, "hasChildren() should return false when childrenList is null");
    }

    /**
     * When the internal {@code childrenList} is explicitly initialised to an empty
     * {@link ArrayList} but no child is added, {@code hasChildren()} must still
     * return {@code false}.
     */
    @Test
    void hasChildren_returnsFalseWhenChildrenListExplicitlyEmpty() {
        // given: a fresh status and we force the list to be an empty ArrayList
        status.childrenList = new ArrayList<>();
        // when
        boolean result = status.hasChildren();
        // then
        assertFalse(result, "hasChildren() should return false when childrenList is an empty list");
    }

    /**
     * Parameterised test covering the scenarios:
     * <ul>
     *   <li>adding a single child → true</li>
     *   <li>adding multiple children (three) → true</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => childCount={0}, expected={1}")
    @MethodSource("provideChildCounts")
    void hasChildren_returnsTrueWhenChildrenCountGreaterThanZero(int childCount, boolean expected) {
        // given: add {@code childCount} children
        for (int i = 0; i < childCount; i++) {
            status.add(new WarnStatus("child-" + i, this));
        }
        // when
        boolean result = status.hasChildren();
        // then
        assertEquals(expected, result, "hasChildren() should return " + expected + " when " + childCount + " children are present");
    }

    /**
     * Add several children, then remove all of them. After the list becomes empty,
     * {@code hasChildren()} must return {@code false}.
     */
    @Test
    void hasChildren_returnsFalseAfterRemovingAllChildren() {
        // given: add three distinct children
        List<Status> added = List.of(new ErrorStatus("error-1", this), new WarnStatus("warn-1", this), new InfoStatus("info-1", this));
        added.forEach(status::add);
        assertTrue(status.hasChildren(), "pre‑condition failed: children should be present after addition");
        // when: remove each child
        added.forEach(child -> {
            boolean removed = status.remove(child);
            assertTrue(removed, "remove() should succeed for child: " + child);
        });
        // then: no children left
        assertFalse(status.hasChildren(), "hasChildren() should return false after all children have been removed");
    }
}