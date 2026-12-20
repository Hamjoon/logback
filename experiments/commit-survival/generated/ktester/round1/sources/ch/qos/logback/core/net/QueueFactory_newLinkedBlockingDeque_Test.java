package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.LinkedBlockingDeque;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QueueFactory_newLinkedBlockingDeque_Test {

    private QueueFactory queueFactory;

    @BeforeEach
    void setupBeforeEach() {
        queueFactory = new QueueFactory();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        queueFactory = null;
    }

    @Test
    void whenCapacityIsPositive_returnsDequeWithExactCapacity() {
        // given
        int requested = 10;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(requested);
        // then
        assertNotNull(deque, "Deque should not be null");
        // remainingCapacity() returns the number of additional elements that can be added.
        assertEquals(requested, deque.remainingCapacity(), "Deque capacity should match the requested positive value");
    }

    @Test
    void whenCapacityIsZero_returnsDequeWithCapacityOne() {
        // given
        int requested = 0;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(requested);
        // then
        assertNotNull(deque);
        assertEquals(1, deque.remainingCapacity(), "Zero capacity should be treated as 1");
    }

    @Test
    void whenCapacityIsNegative_returnsDequeWithCapacityOne() {
        // given
        int requested = -5;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(requested);
        // then
        assertNotNull(deque);
        assertEquals(1, deque.remainingCapacity(), "Negative capacity should be treated as 1");
    }

    @Test
    void dequeIsInitiallyEmptyRegardlessOfCapacity() {
        // given
        int[] capacities = { 1, 5, 20 };
        for (int cap : capacities) {
            // when
            LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(cap);
            // then
            assertTrue(deque.isEmpty(), "Deque should be empty immediately after creation for capacity " + cap);
            assertEquals(cap < 1 ? 1 : cap, deque.remainingCapacity(), "Remaining capacity should reflect the effective capacity");
        }
    }

    /**
     * Verifies the behaviour for capacities less than one (0 and negative values).
     * The factory must coerce such values to a capacity of 1 and the resulting
     * {@link LinkedBlockingDeque} must respect that bound when elements are offered.
     */
    @ParameterizedTest(name = "capacity={0} → effective capacity=1")
    @CsvSource({ "0", "-5" })
    void whenCapacityLessThanOne_thenDequeActsAsCapacityOne(int suppliedCapacity) {
        // when: create the deque with an invalid (<=0) capacity
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then: the effective capacity must be 1
        assertNotNull(deque, "Deque should not be null");
        assertEquals(1, deque.remainingCapacity(), "Effective capacity should be coerced to 1 for supplied capacity " + suppliedCapacity);
        assertTrue(deque.isEmpty(), "Deque should start empty");
        // when: offer the first element
        Object firstElement = new Object();
        boolean firstOfferResult = deque.offer(firstElement);
        // then: first offer succeeds, capacity is exhausted
        assertTrue(firstOfferResult, "First offer must succeed");
        assertEquals(0, deque.remainingCapacity(), "Remaining capacity must be 0 after one successful offer");
        assertEquals(1, deque.size(), "Deque size must be 1 after one successful offer");
        // when: attempt to offer a second element
        Object secondElement = new Object();
        boolean secondOfferResult = deque.offer(secondElement);
        // then: second offer must fail because the deque is bounded to 1
        assertFalse(secondOfferResult, "Second offer must fail when capacity is 1");
        assertEquals(0, deque.remainingCapacity(), "Remaining capacity must stay 0 after failed offer");
        assertEquals(1, deque.size(), "Deque size must remain 1 after failed second offer");
    }
}
