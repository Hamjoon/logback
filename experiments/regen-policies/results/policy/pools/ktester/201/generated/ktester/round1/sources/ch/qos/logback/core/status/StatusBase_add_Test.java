package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import java.lang.reflect.*;

class StatusBase_add_Test {

    /**
     * The object under test – a concrete implementation of {@link StatusBase}.
     */
    private StatusBase status;

    @BeforeEach
    void setupBeforeEach() {
        // Use InfoStatus (concrete subclass) as the test fixture.
        status = new InfoStatus("root", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guarantee a clean state for the next test.
        status = null;
    }

    /**
     * Collects all children of {@code status} into a {@link List} using its iterator.
     */
    private static List<Status> collectChildren(StatusBase status) {
        List<Status> list = new ArrayList<>();
        Iterator<Status> it = status.iterator();
        while (it.hasNext()) {
            list.add(it.next());
        }
        return list;
    }

    @Test
    void addValidChild_shouldBeStoredAndIterated() {
        // given
        Status child = new ErrorStatus("error", this);
        // when
        status.add(child);
        // then
        assertTrue(status.hasChildren(), "hasChildren() should return true after adding a child");
        Iterator<Status> it = status.iterator();
        assertTrue(it.hasNext(), "Iterator should contain at least one element");
        assertSame(child, it.next(), "The stored child should be the one that was added");
        assertFalse(it.hasNext(), "Iterator should contain exactly one element");
    }

    @Test
    void addNullChild_shouldThrowNullPointerException() {
        // given
        Status nullStatus = null;
        // when / then
        assertThrows(NullPointerException.class, () -> status.add(nullStatus), "add(null) must throw NullPointerException");
    }

    @Test
    void addMultipleChildren_shouldPreserveInsertionOrder() {
        // given
        Status first = new WarnStatus("first", this);
        Status second = new InfoStatus("second", this);
        // when
        status.add(first);
        status.add(second);
        // then
        Iterator<Status> it = status.iterator();
        assertTrue(it.hasNext(), "Iterator should have elements after adding children");
        assertSame(first, it.next(), "First added child should be returned first");
        assertTrue(it.hasNext(), "Second child should still be present");
        assertSame(second, it.next(), "Second added child should be returned second");
        assertFalse(it.hasNext(), "No more children should be present");
        assertTrue(status.hasChildren(), "hasChildren() must be true when children exist");
    }

    @Test
    @DisplayName("Duplicate handling – adding the same instance twice")
    void addSameInstanceTwice_shouldStoreBothOccurrences() {
        Status dup = new WarnStatus("dup", this);
        status.add(dup);
        // second addition of the same object
        status.add(dup);
        assertTrue(status.hasChildren(), "hasChildren() must be true after duplicates are added");
        List<Status> list = collectChildren(status);
        assertEquals(2, list.size(), "childrenList size must be 2");
        assertSame(dup, list.get(0), "First element must be the duplicate instance");
        assertSame(dup, list.get(1), "Second element must also be the same duplicate instance");
    }

    @Test
    @DisplayName("Add after removal – list should reflect removal then addition")
    void addAfterRemoval_shouldMaintainCorrectContents() {
        Status s1 = new InfoStatus("s1", this);
        Status s2 = new WarnStatus("s2", this);
        Status s3 = new ErrorStatus("s3", this);
        // initial population
        status.add(s1);
        status.add(s2);
        // remove s1
        boolean removed = status.remove(s1);
        assertTrue(removed, "remove(s1) should return true");
        // add a new child
        status.add(s3);
        List<Status> list = collectChildren(status);
        assertEquals(2, list.size(), "After removal + addition list size must be 2");
        assertSame(s2, list.get(0), "First element must be the remaining original child");
        assertSame(s3, list.get(1), "Second element must be the newly added child");
    }

    @Test
    @DisplayName("Self reference – a Status can be added as its own child")
    void addSelfReference_shouldStoreItself() {
        // 'status' itself is a StatusBase, we add it as a child.
        status.add(status);
        List<Status> list = collectChildren(status);
        assertEquals(1, list.size(), "childrenList size must be 1 after self‑reference addition");
        assertSame(status, list.get(0), "The stored child must be the parent instance itself");
    }

    @Test
    @DisplayName("Large batch – adding ten distinct children preserves order")
    void addLargeBatch_shouldContainAllInInsertionOrder() {
        List<Status> batch = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            batch.add(new InfoStatus("status" + i, this));
        }
        batch.forEach(status::add);
        List<Status> stored = collectChildren(status);
        assertEquals(10, stored.size(), "childrenList size must be 10 after batch addition");
        for (int i = 0; i < 10; i++) {
            assertSame(batch.get(i), stored.get(i), "Element at index " + i + " must match the inserted status");
        }
    }

    @Test
    @DisplayName("Concurrent additions – 5 threads each add 3 statuses")
    void concurrentAdditions_shouldResultInAllChildrenWithoutException() throws Exception {
        final int threads = 5;
        final int perThread = 3;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);
        for (int t = 0; t < threads; t++) {
            final int threadId = t;
            exec.submit(() -> {
                try {
                    // make all threads start together
                    startLatch.await();
                    for (int i = 0; i < perThread; i++) {
                        Status s = new InfoStatus("t" + threadId + "-c" + i, this);
                        status.add(s);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all threads
        startLatch.countDown();
        // wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All threads should finish in time");
        exec.shutdownNow();
        List<Status> stored = collectChildren(status);
        assertEquals(threads * perThread, stored.size(), "childrenList size must be " + (threads * perThread));
        // No further assertions on order – any interleaving is acceptable.
    }

    @Test
    @DisplayName("Null after valid additions – existing list must stay unchanged")
    void addNullAfterValidChildren_shouldThrowAndPreserveList() {
        Status s1 = new InfoStatus("s1", this);
        Status s2 = new WarnStatus("s2", this);
        status.add(s1);
        status.add(s2);
        // attempt to add null
        assertThrows(NullPointerException.class, () -> status.add(null), "Adding null after valid children must throw NPE");
        // verify list unchanged
        List<Status> list = collectChildren(status);
        assertEquals(2, list.size(), "List size must remain 2 after failed null addition");
        assertSame(s1, list.get(0));
        assertSame(s2, list.get(1));
    }

    @Test
    @DisplayName("Unmodifiable internal list – add should propagate UnsupportedOperationException")
    void addWhenChildrenListIsUnmodifiable_shouldThrowUnsupportedOperationException() throws Exception {
        // Prepare an unmodifiable list and inject it via reflection
        List<Status> unmod = Collections.unmodifiableList(new ArrayList<>());
        Field f = StatusBase.class.getDeclaredField("childrenList");
        f.setAccessible(true);
        f.set(status, unmod);
        Status newChild = new ErrorStatus("new", this);
        assertThrows(UnsupportedOperationException.class, () -> status.add(newChild), "Adding to an unmodifiable childrenList must throw UnsupportedOperationException");
        // Ensure the internal list is still the unmodifiable one and unchanged
        assertSame(unmod, f.get(status), "Internal childrenList reference must stay the same");
        assertTrue(unmod.isEmpty(), "Unmodifiable list should remain empty");
    }
}
