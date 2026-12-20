package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StatusBase_add_Test {

    /**
     * Per‑test fixture – creates a fresh parent status for each test case.
     */
    private TestStatus parentStatus;

    /**
     * Simple concrete subclass of {@link StatusBase} used only for testing.
     */
    private static final class TestStatus extends StatusBase {

        TestStatus(int level, String msg, Object origin) {
            // The protected constructor of StatusBase is assumed to have this signature.
            super(level, msg, origin);
        }

        @Override
        public String getMessage() {
            return super.message;
        }

        @Override
        public Object getOrigin() {
            return super.origin;
        }

        @Override
        public int getLevel() {
            return super.level;
        }

        @Override
        public Throwable getThrowable() {
            return super.throwable;
        }

        @Override
        public long getTimestamp() {
            return super.timestamp;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use INFO level (arbitrary) for the parent status.
        parentStatus = new TestStatus(Status.INFO, "parent", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        parentStatus = null;
    }

    /**
     * Verify that a non‑null child is stored and can be iterated over.
     */
    @Test
    void shouldAddNonNullChild() {
        // given
        TestStatus child = new TestStatus(Status.ERROR, "child", this);
        // when
        parentStatus.add(child);
        // then
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should contain the added child");
        assertSame(child, it.next(), "The stored child should be the one that was added");
        assertTrue(parentStatus.hasChildren(), "hasChildren() must report true after a successful add");
    }

    /**
     * Adding a null child must raise a {@link NullPointerException}.
     */
    @Test
    void shouldThrowWhenAddingNull() {
        // when / then
        NullPointerException npe = assertThrows(NullPointerException.class, () -> parentStatus.add(null), "add(null) must throw NullPointerException");
        assertEquals("Null values are not valid Status.", npe.getMessage(), "Exception message should match the contract");
    }

    /**
     * Adding several children must preserve insertion order.
     */
    @Test
    void shouldMaintainInsertionOrderForMultipleChildren() {
        // given
        TestStatus child1 = new TestStatus(Status.WARN, "first", this);
        TestStatus child2 = new TestStatus(Status.ERROR, "second", this);
        TestStatus child3 = new TestStatus(Status.INFO, "third", this);
        // when
        parentStatus.add(child1);
        parentStatus.add(child2);
        parentStatus.add(child3);
        // then
        Iterator<Status> it = parentStatus.iterator();
        assertTrue(it.hasNext(), "Iterator should have first child");
        assertSame(child1, it.next(), "First inserted child should be returned first");
        assertTrue(it.hasNext(), "Iterator should have second child");
        assertSame(child2, it.next(), "Second inserted child should be returned second");
        assertTrue(it.hasNext(), "Iterator should have third child");
        assertSame(child3, it.next(), "Third inserted child should be returned third");
        assertFalse(it.hasNext(), "No more children should be present");
        assertTrue(parentStatus.hasChildren(), "hasChildren() must be true after multiple adds");
    }
}
