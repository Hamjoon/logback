package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusBase_add_Test {

    /**
     * A concrete {@link StatusBase} implementation used for testing.
     */
    private InfoStatus parentStatus;

    /**
     * A child status used in the tests.
     */
    private ErrorStatus childStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh parent and child before each test to avoid cross‑test contamination.
        parentStatus = new InfoStatus("parent message", this);
        childStatus = new ErrorStatus("child error", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly nullify references – not strictly necessary but keeps the intent clear.
        parentStatus = null;
        childStatus = null;
    }

    /**
     * Helper that uses reflection to read the private {@code childrenList} field
     * and returns its size (or 0 if the list is still {@code null}).
     */
    private int getChildrenListSize(StatusBase statusBase) throws Exception {
        Field f = StatusBase.class.getDeclaredField("childrenList");
        f.setAccessible(true);
        List<?> list = (List<?>) f.get(statusBase);
        return list == null ? 0 : list.size();
    }

    private static Stream<Status> nullChildProvider() {
        return Stream.of((Status) null);
    }

    @Test
    void addValidChild_shouldBeStoredAndIterated() {
        // given
        assertFalse(parentStatus.hasChildren(), "Parent should initially have no children");
        // when
        parentStatus.add(childStatus);
        // then
        assertTrue(parentStatus.hasChildren(), "Parent should report having children after add");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should contain at least one element");
        Status retrieved = it.next();
        assertSame(childStatus, retrieved, "The stored child should be the same instance that was added");
        assertFalse(it.hasNext(), "Iterator should contain exactly one element");
    }

    @Test
    void addNullChild_shouldThrowNullPointerException() {
        // given
        assertFalse(parentStatus.hasChildren(), "Parent should initially have no children");
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> parentStatus.add(null), "Adding a null child must throw NullPointerException");
        assertEquals("Null values are not valid Status.", ex.getMessage(), "Exception message should match the guard clause");
        // Ensure state has not changed
        assertFalse(parentStatus.hasChildren(), "Parent should still have no children after failed add");
    }

    @Test
    void addMultipleChildren_shouldMaintainOrderAndCount() {
        // given
        ErrorStatus secondChild = new ErrorStatus("second error", this);
        assertFalse(parentStatus.hasChildren(), "Parent should initially have no children");
        // when
        parentStatus.add(childStatus);
        parentStatus.add(secondChild);
        // then
        assertTrue(parentStatus.hasChildren(), "Parent should report having children after multiple adds");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should have first element");
        assertSame(childStatus, it.next(), "First child should be the first added status");
        assertTrue(it.hasNext(), "Iterator should have second element");
        assertSame(secondChild, it.next(), "Second child should be the second added status");
        assertFalse(it.hasNext(), "Iterator should contain exactly two elements");
    }

    @Test
    void addFirstChild_initializesChildrenList_andStoresChild() throws Exception {
        // given
        Status mockChild = mock(Status.class);
        assertFalse(parentStatus.hasChildren(), "Parent should initially have no children");
        assertEquals(0, getChildrenListSize(parentStatus), "Internal list should be null/empty before add");
        // when
        parentStatus.add(mockChild);
        // then
        assertTrue(parentStatus.hasChildren(), "Parent should report having children after first add");
        assertEquals(1, getChildrenListSize(parentStatus), "Internal list should contain exactly one element");
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator must contain the added child");
        assertSame(mockChild, it.next(), "Iterator should return the same instance that was added");
        assertFalse(it.hasNext(), "Only one child should be present");
    }

    @Test
    void addMultipleDistinctChildren_preservesInsertionOrder() throws Exception {
        // given
        Status mockA = mock(Status.class);
        Status mockB = mock(Status.class);
        assertEquals(0, getChildrenListSize(parentStatus), "Pre‑condition: no children");
        // when
        parentStatus.add(mockA);
        parentStatus.add(mockB);
        // then
        assertEquals(2, getChildrenListSize(parentStatus), "List size must be two after two adds");
        Iterator<Status> it = parentStatus.iterator();
        assertSame(mockA, it.next(), "First iterator element must be the first added child");
        assertSame(mockB, it.next(), "Second iterator element must be the second added child");
        assertFalse(it.hasNext(), "No more elements should be present");
    }

    @Test
    void addDuplicateChild_instanceAppearsTwice() throws Exception {
        // given
        Status duplicate = mock(Status.class);
        assertEquals(0, getChildrenListSize(parentStatus));
        // when
        parentStatus.add(duplicate);
        // add the same instance again
        parentStatus.add(duplicate);
        // then
        assertEquals(2, getChildrenListSize(parentStatus), "List should contain two entries even if they reference the same object");
        Iterator<Status> it = parentStatus.iterator();
        assertSame(duplicate, it.next(), "First occurrence should be the duplicate instance");
        assertSame(duplicate, it.next(), "Second occurrence should be the same duplicate instance");
        assertFalse(it.hasNext(), "Exactly two elements expected");
    }

    @Test
    void addSelfReference_isAllowed() throws Exception {
        // given
        assertEquals(0, getChildrenListSize(parentStatus));
        // when
        // self‑reference
        parentStatus.add(parentStatus);
        // then
        assertTrue(parentStatus.hasChildren(), "Self‑reference should make hasChildren() true");
        assertEquals(1, getChildrenListSize(parentStatus), "List size should be one after adding self");
        Iterator<Status> it = parentStatus.iterator();
        assertSame(parentStatus, it.next(), "Iterator should return the same instance (self)");
        assertFalse(it.hasNext(), "Only the self reference should be present");
    }

    @Test
    void addDifferentConcreteStatusImplementation_isAccepted() throws Exception {
        // given
        // Use a different concrete subclass of StatusBase – e.g., WarnStatus (if available) or a mock.
        Status differentImpl = mock(Status.class);
        // No need to stub methods that are not used in the test.
        assertEquals(0, getChildrenListSize(parentStatus));
        // when
        parentStatus.add(differentImpl);
        // then
        assertTrue(parentStatus.hasChildren(), "hasChildren() must be true after adding a different implementation");
        assertEquals(1, getChildrenListSize(parentStatus), "Internal list size should be one");
        Iterator<Status> it = parentStatus.iterator();
        assertSame(differentImpl, it.next(), "Iterator must return the exact object that was added");
        assertFalse(it.hasNext(), "No further elements expected");
    }

    @ParameterizedTest(name = "add(null) should throw NullPointerException")
    @MethodSource("nullChildProvider")
    void addNullChild_parameterized(Status nullChild) {
        assertThrows(NullPointerException.class, () -> parentStatus.add(nullChild));
    }
}
