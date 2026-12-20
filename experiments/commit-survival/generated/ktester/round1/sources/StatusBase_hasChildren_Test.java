package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_hasChildren_Test {

    // concrete subclass of StatusBase
    private InfoStatus status;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh status instance before each test
        status = new InfoStatus("root", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly required but keeps the test tidy
        status = null;
    }

    /**
     * Provides the four scenarios described under the *hasChildren behavior* group.
     *
     * <p>Each {@link Arguments} contains:
     * <ul>
     *   <li>a short description (for readability in test reports),</li>
     *   <li>the expected boolean result,</li>
     *   <li>a {@link Consumer} that mutates the freshly created {@code status}
     *       to represent the scenario.</li>
     * </ul>
     */
    private static Stream<Arguments> behaviorProvider() {
        return Stream.of(// 1. childrenList == null  → false
        Arguments.of("childrenList is null", false, (Consumer<InfoStatus>) s -> {
        }), // 2. childrenList instantiated but empty → false
        Arguments.of("childrenList instantiated but empty", false, (Consumer<InfoStatus>) s -> {
            s.childrenList = new ArrayList<>();
        }), // 3. childrenList contains at least one child → true
        Arguments.of("childrenList contains one child", true, (Consumer<InfoStatus>) s -> {
            s.add(new ErrorStatus("error", s));
        }), // 4. add then remove the only child → false
        Arguments.of("add then remove the only child", false, (Consumer<InfoStatus>) s -> {
            ErrorStatus child = new ErrorStatus("error", s);
            s.add(child);
            s.remove(child);
        }));
    }

    private static Stream<Arguments> additionalProvider() {
        return Stream.of(// A. more than one child → true
        Arguments.of("childrenList contains >1 child", true, (Consumer<InfoStatus>) s -> {
            s.add(new ErrorStatus("e1", s));
            s.add(new WarnStatus("w1", s));
        }), // B. add two, remove one → true
        Arguments.of("add two children, remove one", true, (Consumer<InfoStatus>) s -> {
            ErrorStatus c1 = new ErrorStatus("e1", s);
            WarnStatus c2 = new WarnStatus("w1", s);
            s.add(c1);
            s.add(c2);
            s.remove(c1);
        }), // C. add two, remove both → false
        Arguments.of("add two children, remove both", false, (Consumer<InfoStatus>) s -> {
            ErrorStatus c1 = new ErrorStatus("e1", s);
            WarnStatus c2 = new WarnStatus("w1", s);
            s.add(c1);
            s.add(c2);
            s.remove(c1);
            s.remove(c2);
        }), // D. list instantiated, null element added via reflection → true
        Arguments.of("childrenList instantiated with a null element", true, (Consumer<InfoStatus>) s -> {
            List<Status> list = new ArrayList<>();
            list.add(null);
            s.childrenList = list;
        }), // E. repeated calls on empty list → false (idempotent)
        Arguments.of("repeated hasChildren on empty list", false, (Consumer<InfoStatus>) s -> {
            s.childrenList = new ArrayList<>();
        }), // F. repeated calls on non‑empty list → true (idempotent)
        Arguments.of("repeated hasChildren on non‑empty list", true, (Consumer<InfoStatus>) s -> {
            s.add(new ErrorStatus("e1", s));
        }));
    }

    @Test
    void hasChildren_returnsFalseWhenNoChildrenAdded() {
        // Given: a newly created status (childrenList is null)
        // When: checking for children
        boolean result = status.hasChildren();
        // Then: it should report false
        assertFalse(result, "hasChildren should be false when no children have been added");
    }

    @Test
    void hasChildren_returnsTrueAfterAddingAChild() {
        // Given: a status and a child status
        ErrorStatus child = new ErrorStatus("error", this);
        // When: adding the child
        status.add(child);
        // Then: hasChildren should be true
        assertTrue(status.hasChildren(), "hasChildren should be true after a child is added");
    }

    @Test
    void hasChildren_returnsFalseAfterRemovingOnlyChild() {
        // Given: a status with one child
        ErrorStatus child = new ErrorStatus("error", this);
        status.add(child);
        assertTrue(status.hasChildren(), "Precondition failed: child should have been added");
        // When: removing the child
        boolean removed = status.remove(child);
        // Then: removal succeeded and hasChildren is false
        assertTrue(removed, "Child removal should return true");
        assertFalse(status.hasChildren(), "hasChildren should be false after the only child is removed");
    }

    @Test
    void hasChildren_isUnaffectedByAttemptingToRemoveNonExistingChild() {
        // Given: a status with one child
        ErrorStatus child = new ErrorStatus("error", this);
        status.add(child);
        assertTrue(status.hasChildren(), "Precondition failed: child should have been added");
        // When: trying to remove a different (non‑present) child
        WarnStatus nonExisting = new WarnStatus("warn", this);
        boolean result = status.remove(nonExisting);
        // Then: remove returns false and hasChildren remains true
        assertFalse(result, "Removing a non‑existing child should return false");
        assertTrue(status.hasChildren(), "hasChildren should remain true when removal fails");
    }

    @Test
    void hasChildren_throwsNullPointerExceptionWhenAddingNullChild() {
        // Given: a status
        // When/Then: adding null should throw NPE and hasChildren stays false
        assertThrows(NullPointerException.class, () -> status.add(null), "Adding a null child should throw NullPointerException");
        assertFalse(status.hasChildren(), "hasChildren should still be false after failed add");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorProvider")
    void hasChildren_behaviorGroup(String description, boolean expected, Consumer<InfoStatus> setup) {
        // Arrange – apply the scenario‑specific mutation
        setup.accept(status);
        // Act – invoke the method under test twice to also verify idempotence
        boolean firstCall = status.hasChildren();
        boolean secondCall = status.hasChildren();
        // Assert
        assertEquals(expected, firstCall, () -> "First call: " + description + " – expected " + expected);
        assertEquals(expected, secondCall, () -> "Second call (idempotence): " + description + " – expected " + expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalProvider")
    void hasChildren_additionalScenarios(String description, boolean expected, Consumer<InfoStatus> setup) {
        // Arrange
        setup.accept(status);
        // Act – call the method twice to verify consistent (idempotent) behaviour
        boolean first = status.hasChildren();
        boolean second = status.hasChildren();
        // Assert
        assertEquals(expected, first, () -> "First call: " + description + " – expected " + expected);
        assertEquals(expected, second, () -> "Second call (idempotence): " + description + " – expected " + expected);
    }
}
