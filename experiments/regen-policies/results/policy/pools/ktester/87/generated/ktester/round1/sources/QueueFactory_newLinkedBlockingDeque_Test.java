package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.LinkedBlockingDeque;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class QueueFactory_newLinkedBlockingDeque_Test {

    /**
     * Instance of the class under test – created once for all tests.
     */
    private static QueueFactory queueFactory;

    @BeforeAll
    static void setupBeforeAll() {
        // No external dependencies – just instantiate the factory.
        queueFactory = new QueueFactory();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up for this simple factory.
        queueFactory = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> capacityLessThanOneProvider() {
        return Stream.of(arguments(0, 1), arguments(-5, 1));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> capacityGreaterOrEqualOneProvider() {
        return Stream.of(arguments(1, 1), arguments(10, 10));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> capacityJustAboveMinimumProvider() {
        return Stream.of(arguments(2, 2));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> typicalMediumCapacityProvider() {
        return Stream.of(arguments(100, 100));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> largeCapacityProvider() {
        return Stream.of(arguments(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> extremeNegativeCapacityProvider() {
        return Stream.of(arguments(Integer.MIN_VALUE, 1));
    }

    @Test
    void shouldCreateDequeWithCapacityOneWhenGivenZero() {
        // given
        int suppliedCapacity = 0;
        // per implementation rule
        int expectedCapacity = 1;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory should not return null");
        assertEquals(expectedCapacity, deque.remainingCapacity(), "Deque should have a capacity of 1 when supplied capacity is 0");
    }

    @Test
    void shouldCreateDequeWithCapacityOneWhenGivenNegative() {
        // given
        int suppliedCapacity = -10;
        // per implementation rule
        int expectedCapacity = 1;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory should not return null");
        assertEquals(expectedCapacity, deque.remainingCapacity(), "Deque should have a capacity of 1 when supplied capacity is negative");
    }

    @Test
    void shouldCreateDequeWithExactCapacityWhenGivenPositive() {
        // given
        int suppliedCapacity = 7;
        int expectedCapacity = 7;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory should not return null");
        assertEquals(expectedCapacity, deque.remainingCapacity(), "Deque should have the same capacity as the supplied positive value");
    }

    @Test
    void dequeShouldBeEmptyImmediatelyAfterCreation() {
        // given
        int suppliedCapacity = 3;
        // when
        LinkedBlockingDeque<Object> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertTrue(deque.isEmpty(), "Newly created deque must be empty");
        assertEquals(suppliedCapacity, deque.remainingCapacity(), "Remaining capacity should equal the supplied capacity when deque is empty");
    }

    /**
     * Group: capacity less than 1 (branch: capacity < 1 → true)
     *
     * <p>Supplies capacities {@code 0} and {@code -5}. The factory must coerce
     * them to a minimum capacity of {@code 1}.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("capacityLessThanOneProvider")
    void shouldCoerceCapacityToOneWhenLessThanOne(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory must not return null");
        assertInstanceOf(LinkedBlockingDeque.class, deque, "Returned object should be a LinkedBlockingDeque");
        assertEquals(0, deque.size(), "New deque must be empty");
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Remaining capacity should be coerced to 1 when supplied capacity is < 1");
    }

    /**
     * Group: capacity greater than or equal to 1 (branch: capacity < 1 → false)
     *
     * <p>Tests the boundary value {@code 1} and a typical positive value {@code 10}.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("capacityGreaterOrEqualOneProvider")
    void shouldCreateDequeWithExactCapacityWhenCapacityIsAtLeastOne(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory must not return null");
        assertInstanceOf(LinkedBlockingDeque.class, deque, "Returned object should be a LinkedBlockingDeque");
        assertEquals(0, deque.size(), "New deque must be empty");
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Remaining capacity should match the supplied capacity when it is >= 1");
    }

    /**
     * Group: capacity just above minimum (branch: capacity < 1 → false)
     *
     * <p>Verifies the smallest capacity greater than the minimum, i.e. {@code 2}.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("capacityJustAboveMinimumProvider")
    void shouldCreateDequeWithCapacityTwoWhenSuppliedTwo(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque, "Factory must not return null");
        assertInstanceOf(LinkedBlockingDeque.class, deque);
        assertEquals(0, deque.size(), "Deque must be empty after creation");
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Remaining capacity should be 2 for supplied capacity 2");
    }

    /**
     * Group: typical medium capacity
     *
     * <p>Uses a typical medium‑sized capacity {@code 100}.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("typicalMediumCapacityProvider")
    void shouldCreateDequeWithMediumCapacity(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque);
        assertInstanceOf(LinkedBlockingDeque.class, deque);
        assertEquals(0, deque.size());
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Remaining capacity should equal the supplied medium capacity");
    }

    /**
     * Group: large capacity (near {@code Integer.MAX_VALUE})
     *
     * <p>Ensures the factory can handle the upper bound of an {@code int}
     * without overflow.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("largeCapacityProvider")
    void shouldCreateDequeWithMaximumIntCapacity(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque);
        assertInstanceOf(LinkedBlockingDeque.class, deque);
        assertEquals(0, deque.size());
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Remaining capacity should match Integer.MAX_VALUE");
    }

    /**
     * Group: extreme negative capacity (branch: capacity < 1 → true)
     *
     * <p>The most negative {@code int} value must still be coerced to the
     * minimum capacity of {@code 1}.</p>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → expectedRemaining={1}")
    @MethodSource("extremeNegativeCapacityProvider")
    void shouldCoerceExtremeNegativeCapacityToOne(int suppliedCapacity, int expectedRemaining) {
        // when
        LinkedBlockingDeque<Integer> deque = queueFactory.newLinkedBlockingDeque(suppliedCapacity);
        // then
        assertNotNull(deque);
        assertInstanceOf(LinkedBlockingDeque.class, deque);
        assertEquals(0, deque.size());
        assertEquals(expectedRemaining, deque.remainingCapacity(), "Extreme negative capacity should be coerced to 1");
    }
}
