package ch.qos.logback.core.net;

import java.util.concurrent.LinkedBlockingDeque;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class QueueFactory_newLinkedBlockingDeque_Test {

    private QueueFactory queueFactory;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        queueFactory = new QueueFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        queueFactory = null;
    }

    private static Stream<Arguments> capacityLessThanOneProvider() {
        return Stream.of(Arguments.of(0), Arguments.of(-10), Arguments.of(-1));
    }

    @Test
    void newLinkedBlockingDeque_givenZeroCapacity_returnsDequeWithCapacityOne() {
        // given
        int capacity = 0;
        // method coerces capacity < 1 to 1
        int expected = 1;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque, "Deque should not be null");
        assertEquals(expected, deque.remainingCapacity(), "Remaining capacity should equal the coerced capacity when deque is empty");
    }

    @Test
    void newLinkedBlockingDeque_givenNegativeCapacity_returnsDequeWithCapacityOne() {
        // given
        int capacity = -5;
        // method coerces capacity < 1 to 1
        int expected = 1;
        // when
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque, "Deque should not be null");
        assertEquals(expected, deque.remainingCapacity(), "Remaining capacity should equal the coerced capacity when deque is empty");
    }

    @Test
    void newLinkedBlockingDeque_givenPositiveCapacity_returnsDequeWithSameCapacity() {
        // given
        int capacity = 10;
        // capacity is used as‑is when >= 1
        int expected = 10;
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque, "Deque should not be null");
        assertEquals(expected, deque.remainingCapacity(), "Remaining capacity should match the requested capacity when deque is empty");
    }

    @Test
    void newLinkedBlockingDeque_givenCapacityOne_returnsDequeWithCapacityOne() {
        // given
        int capacity = 1;
        int expected = 1;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque);
        assertEquals(expected, deque.remainingCapacity(), "When capacity is exactly 1 the deque should keep that capacity");
        assertEquals(0, deque.size(), "Newly created deque must be empty");
    }

    @Test
    void newLinkedBlockingDeque_givenCapacityGreaterThanOne_returnsDequeWithSameCapacity() {
        // given
        int capacity = 5;
        int expected = 5;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque);
        assertEquals(expected, deque.remainingCapacity(), "Capacity greater than 1 should be used unchanged");
        assertEquals(0, deque.size(), "Deque must start empty");
    }

    @Test
    void addingElements_upToCapacity_andOverflow() {
        // given
        int capacity = 2;
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // when
        boolean first = deque.offer("elem1");
        boolean second = deque.offer("elem2");
        // should fail because capacity is reached
        boolean third = deque.offer("elem3");
        // then
        assertTrue(first, "First offer should succeed");
        assertTrue(second, "Second offer should succeed");
        assertFalse(third, "Third offer must be rejected (capacity overflow)");
        assertEquals(2, deque.size(), "Size must equal the capacity after two successful offers");
        assertEquals(0, deque.remainingCapacity(), "No remaining capacity after filling the deque");
    }

    @Test
    void genericTypeHandling_StringElement() {
        // given
        int capacity = 3;
        String element = "testString";
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // when
        boolean offered = deque.offer(element);
        // then
        assertTrue(offered, "Offering a non‑null element must succeed");
        assertEquals(1, deque.size(), "Size should be 1 after a single offer");
        assertEquals(2, deque.remainingCapacity(), "Remaining capacity should be capacity‑size");
        assertEquals(element, deque.peek(), "Deque should contain the offered element");
    }

    @Test
    void nullElementRejection_throwsNullPointerException() {
        // given
        int capacity = 3;
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // when / then
        assertThrows(NullPointerException.class, () -> deque.offer(null), "Offering null must throw NullPointerException");
    }

    @Test
    void removalFreesCapacity_andAllowsNewElement() {
        // given
        int capacity = 2;
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        deque.offer("a");
        deque.offer("b");
        assertEquals(0, deque.remainingCapacity(), "Deque should be full after two offers");
        // when
        // removes "a"
        String removed = deque.poll();
        // should now succeed
        boolean offered = deque.offer("c");
        // then
        assertEquals("a", removed, "poll() must return the first inserted element");
        assertTrue(offered, "After removal, offering a new element should succeed");
        assertEquals(0, deque.remainingCapacity(), "Deque should be full again");
        assertEquals(2, deque.size(), "Size should be back to capacity");
        assertTrue(deque.contains("b"));
        assertTrue(deque.contains("c"));
    }

    @Test
    void offerFirst_respectsCapacity() {
        // given
        int capacity = 1;
        LinkedBlockingDeque<String> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // when
        boolean first = deque.offerFirst("first");
        boolean second = deque.offerFirst("second");
        // then
        assertTrue(first, "First offerFirst must succeed");
        assertFalse(second, "Second offerFirst must be rejected due to capacity");
        assertEquals(1, deque.size(), "Size must be 1");
        assertEquals(0, deque.remainingCapacity(), "No remaining capacity");
        assertEquals("first", deque.peekFirst(), "The element retained must be the first one offered");
    }

    @Test
    void pollOnEmpty_returnsNull_andDoesNotChangeCapacity() {
        // given
        int capacity = 5;
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // when
        Integer polled = deque.poll();
        // then
        assertNull(polled, "poll() on an empty deque should return null");
        assertEquals(0, deque.size(), "Size stays zero");
        assertEquals(5, deque.remainingCapacity(), "Remaining capacity stays unchanged");
    }

    @Test
    void largeCapacityCreation_doesNotThrow_andReportsCorrectRemaining() {
        // given
        // 2^31‑1
        int capacity = Integer.MAX_VALUE;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertNotNull(deque, "Deque should be created even with max int capacity");
        assertEquals(0, deque.size(), "New deque must be empty");
        assertEquals(capacity, deque.remainingCapacity(), "remainingCapacity() must reflect the large capacity when empty");
    }

    @Test
    void sizeAfterCreation_isZero() {
        // given
        int capacity = 4;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(capacity);
        // then
        assertEquals(0, deque.size(), "A newly created deque must have size 0");
        assertEquals(4, deque.remainingCapacity(), "Remaining capacity should equal the requested capacity for an empty deque");
    }

    @ParameterizedTest(name = "capacity={0} → expected actual capacity=1")
    @MethodSource("capacityLessThanOneProvider")
    void capacityLessThanOne_isCoercedToOne(int inputCapacity) {
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(inputCapacity);
        // then
        assertNotNull(deque);
        assertEquals(1, deque.remainingCapacity(), "Any capacity < 1 must be coerced to 1");
        assertEquals(0, deque.size(), "Deque must start empty");
    }
}