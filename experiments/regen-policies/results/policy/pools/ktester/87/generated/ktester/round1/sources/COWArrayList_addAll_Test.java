package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// kept to satisfy the template, though not used
@ExtendWith(MockitoExtension.class)
class COWArrayList_addAll_Test {

    /**
     * Model array required by the constructor – can be empty because the
     *  implementation only keeps a reference to it.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – recreated before each test to guarantee isolation.
     */
    private COWArrayList<Integer> cowArrayList;

    @BeforeEach
    void setupBeforeEach() {
        cowArrayList = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Provides invalid collections that must cause {@link NullPointerException}
     * when passed to {@code addAll}.
     *
     * <ul>
     *   <li>{@code null} collection</li>
     *   <li>collection containing a {@code null} element</li>
     * </ul>
     */
    private static Stream<Arguments> provideInvalidCollections() {
        return Stream.of(// null collection
        Arguments.of((Collection<Integer>) null), // collection with a single null element
        Arguments.of(Arrays.asList((Integer) null)));
    }

    @Test
    void addAllAddsElementsAndReturnsTrue() {
        // given
        List<Integer> toAdd = Arrays.asList(10, 20, 30);
        // when
        boolean result = cowArrayList.addAll(toAdd);
        // then
        assertTrue(result, "addAll should return true when collection is non‑empty");
        // the list should now contain the added elements in order
        assertArrayEquals(new Integer[] { 10, 20, 30 }, cowArrayList.toArray(), "Underlying list should contain all added elements");
        // also verify the typed array view reflects the same state
        assertArrayEquals(new Integer[] { 10, 20, 30 }, cowArrayList.asTypedArray(), "Typed array view should be consistent with the underlying list");
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // given
        // start with a known element
        cowArrayList.add(1);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowArrayList.addAll(empty);
        // then
        assertFalse(result, "addAll should return false when the collection is empty");
        // list must still contain the original element only
        assertArrayEquals(new Integer[] { 1 }, cowArrayList.toArray(), "List content must remain unchanged after adding an empty collection");
        assertArrayEquals(new Integer[] { 1 }, cowArrayList.asTypedArray(), "Typed array view must also remain unchanged");
    }

    @Test
    void addAllIsIdempotentWhenCalledMultipleTimes() {
        // given
        List<Integer> firstBatch = Arrays.asList(5, 6);
        List<Integer> secondBatch = Arrays.asList(7, 8, 9);
        // when
        boolean firstResult = cowArrayList.addAll(firstBatch);
        boolean secondResult = cowArrayList.addAll(secondBatch);
        // then
        assertTrue(firstResult, "First addAll should succeed");
        assertTrue(secondResult, "Second addAll should also succeed");
        assertArrayEquals(new Integer[] { 5, 6, 7, 8, 9 }, cowArrayList.toArray(), "All elements from both collections should be present in order");
    }

    @ParameterizedTest(name = "[{index}] addAll throws NPE for collection: {0}")
    @MethodSource("provideInvalidCollections")
    void addAllInvalidCollectionsThrowNullPointerException(Collection<Integer> invalidCollection) {
        // When the collection is null or contains null, the underlying
        // CopyOnWriteArrayList rejects it with a NullPointerException.
        assertThrows(NullPointerException.class, () -> cowArrayList.addAll(invalidCollection), "addAll should throw NullPointerException for invalid input");
    }
}
