package ch.qos.logback.core.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusBase_hasChildren_Test {

    /**
     * The status instance used in the tests.
     */
    private InfoStatus status;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh status object for every test method.
        // The constructor of StatusBase (via InfoStatus) sets
        // childrenList to {@code null} initially.
        status = new InfoStatus("root status", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        status = null;
    }

    @Test
    @DisplayName("hasChildren() returns false when no children have been added")
    void hasChildrenWhenEmpty() {
        // Given – a freshly created status (childrenList == null)
        // When
        boolean result = status.hasChildren();
        // Then
        assertFalse(result, "hasChildren() should return false for a status without children");
    }

    @Test
    @DisplayName("hasChildren() returns true after a child status is added")
    void hasChildrenAfterAdd() {
        // Given
        ErrorStatus child = new ErrorStatus("error child", this);
        // When
        status.add(child);
        // Then
        assertTrue(status.hasChildren(), "hasChildren() should return true after a child status has been added");
    }

    @Test
    @DisplayName("hasChildren() returns false after the only child is removed")
    void hasChildrenAfterRemove() {
        // Given
        ErrorStatus child = new ErrorStatus("error child", this);
        status.add(child);
        assertTrue(status.hasChildren(), "Pre‑condition: status should have a child before removal");
        // When
        boolean removed = status.remove(child);
        // Then
        assertTrue(removed, "remove() should report successful removal");
        assertFalse(status.hasChildren(), "hasChildren() should return false after the last child has been removed");
    }

    @Test
    @DisplayName("hasChildren() remains false when remove(null) is called")
    void hasChildrenAfterRemoveNull() {
        // Given – status with no children
        // When
        boolean removed = status.remove(null);
        // Then
        assertFalse(removed, "remove(null) should return false");
        assertFalse(status.hasChildren(), "hasChildren() should still be false when remove(null) is invoked");
    }

    @Test
    @DisplayName("hasChildren() returns false when childrenList is initialized but empty")
    void hasChildrenWhenListInitializedEmpty() {
        // Simulate the situation where the list exists but contains no elements.
        // The field has package visibility, so we can set it directly.
        status.childrenList = new ArrayList<>();
        assertFalse(status.hasChildren(),
                "hasChildren() should return false when childrenList is non‑null but empty");
    }

    @Test
    @DisplayName("hasChildren() returns true when multiple children are added")
    void hasChildrenWithMultipleChildren() {
        // Add three distinct children.
        status.add(new ErrorStatus("c1", this));
        status.add(new WarnStatus("c2", this));
        status.add(new InfoStatus("c3", this));
        assertTrue(status.hasChildren(),
                "hasChildren() should return true when more than one child is present");
    }

    @Test
    @DisplayName("hasChildren() returns false after iterator‑based removal of all children")
    void hasChildrenAfterIteratorRemoval() {
        // Add two children.
        status.add(new ErrorStatus("first", this));
        status.add(new WarnStatus("second", this));
        // Remove via iterator.
        Iterator<Status> it = status.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertFalse(status.hasChildren(),
                "hasChildren() should be false after all children have been removed via iterator");
    }

//     @Test
//     @DisplayName("hasChildren() works with heterogeneous child implementations")
//     void hasChildrenWithHeterogeneousChild() {
//         // Define a minimal custom Status implementation.
//         class CustomStatus extends StatusBase {
//             CustomStatus(String msg, Object origin) {
//                 super(msg, origin);
//             }
// 
//             @Override
//             public int getLevel() {
//                 return 0;
//             }
//         }
//         Status customChild = new CustomStatus("custom child", this);
//         status.add(customChild);
//         assertTrue(status.hasChildren(),
//                 "hasChildren() should return true even when the child is a custom Status subclass");
//     }

    @Test
    @DisplayName("hasChildren() correctly reflects state after repeated add/remove cycles")
    void hasChildrenAfterRepeatedCycles() {
        for (int i = 0; i < 3; i++) {
            InfoStatus child = new InfoStatus("cycle-" + i, this);
            status.add(child);
            assertTrue(status.hasChildren(),
                    ("After addition in cycle " + i) + ", hasChildren() must be true");
            boolean removed = status.remove(child);
            assertTrue(removed,
                    ("Removal in cycle " + i) + " should succeed");
            assertFalse(status.hasChildren(),
                    ("After removal in cycle " + i) + ", hasChildren() must be false");
        }
    }

    @ParameterizedTest(name = "hasChildren() with {0} added children should be true")
    @ValueSource(ints = {1, 2, 5, 10})
    @DisplayName("hasChildren() returns true for any positive number of children")
    void hasChildrenWithVariousCounts(int childCount) {
        // Add the requested number of children.
        for (int i = 0; i < childCount; i++) {
            status.add(new InfoStatus("child-" + i, this));
        }
        assertTrue(status.hasChildren(),
                ("hasChildren() must be true when " + childCount) + " children are present");
    }
}