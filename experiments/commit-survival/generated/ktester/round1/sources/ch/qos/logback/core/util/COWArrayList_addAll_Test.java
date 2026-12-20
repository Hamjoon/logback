package ch.qos.logback.core.util;

import java.util.ArrayList;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class COWArrayList_addAll_Test {

    /**
     * Model array required by the constructor – can be zero‑length.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowaList;

    /**
     * Helper collection that throws RuntimeException when its iterator is used.
     */
    private static class RuntimeExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {
                @Override
                public boolean hasNext() {
                    throw new RuntimeException("iterator failure");
                }

                @Override
                public E next() {
                    throw new NoSuchElementException();
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * Collection whose iterator() method throws NullPointerException.
     */
    private static class IteratorThrowsNullPointerExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new NullPointerException("iterator() NPE");
        }

        @Override
        public int size() {
            return 0;
        }
    }

    /**
     * Collection whose size() method throws IllegalStateException.
     */
    private static class SizeThrowsIllegalStateExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new IllegalStateException("size() illegal state");
        }
    }

    /**
     * Collection whose iterator.hasNext() throws RuntimeException after one element.
     */
    private static class IteratorHasNextThrowsRuntimeExceptionCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {
                private int count = 0;

                @Override
                public boolean hasNext() {
                    if (count == 0) {
                        count++;
                        return true;
                    }
                    throw new RuntimeException("hasNext() failure");
                }

                @Override
                public E next() {
                    return null;
                }
            };
        }

        @Override
        public int size() {
            return 2;
        }
    }

    /**
     * Creates a fresh list before each test to guarantee isolation.
     */
    @BeforeEach
    void setupBeforeEach() {
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    /**
     * Clears references after each test – helps GC but not strictly required.
     */
    @AfterEach
    void teardownAfterEach() {
        cowaList = null;
        model = null;
    }

    /**
     * Helper to read the private {@code fresh} flag via reflection.
     */
    private static boolean isFresh(COWArrayList<?> list) {
        try {
            var f = COWArrayList.class.getDeclaredField("fresh");
            f.setAccessible(true);
            var fresh = (java.util.concurrent.atomic.AtomicBoolean) f.get(list);
            return fresh.get();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies arguments for the parameterised test.
     */
    private static Stream<Arguments> provideAddAllScenarios() {
        // Helper to create an unmodifiable list
        List<String> unmodifiable = Collections.unmodifiableList(List.of("u1", "u2"));

        // Large collection 0..99
        List<Integer> hundred = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            hundred.add(i);
        }

        return Stream.of(
                // 1. non‑empty collection ["alpha","beta"]
                Arguments.of("Adding a non‑empty collection should succeed",
                        List.of("alpha", "beta"), null, true, List.of("alpha", "beta")),

                // 2. empty collection [] on empty list
                Arguments.of("Adding an empty collection to an empty list should return false",
                        Collections.emptyList(), null, false, Collections.emptyList()),

                // 3. null collection -> NPE
                Arguments.of("Passing null collection must throw NullPointerException",
                        null, NullPointerException.class, false, Collections.emptyList()),

                // 4. collection containing null [null]
                Arguments.of("Adding a collection that contains a null element is allowed",
                        Collections.singletonList(null), null, true, Collections.singletonList(null)),

                // 5. empty collection when list already has ["existing"]
                Arguments.of("When the list already contains elements and an empty collection is added",
                        Collections.emptyList(), null, false, List.of("existing")),

                // 6. duplicate values ["dup","dup"]
                Arguments.of("Adding duplicate values to an empty list should succeed",
                        List.of("dup", "dup"), null, true, List.of("dup", "dup")),

                // 7. large collection 0..99
                Arguments.of("Adding a large collection (100 integers) should succeed",
                        new ArrayList<>(hundred), null, true, new ArrayList<>(hundred)),

                // 8. unmodifiable collection
                Arguments.of("Adding an unmodifiable collection should succeed",
                        unmodifiable, null, true, unmodifiable),

                // 9. collection whose iterator throws RuntimeException
                Arguments.of("A collection whose iterator throws RuntimeException should propagate it",
                        new RuntimeExceptionCollection<>(), RuntimeException.class, false, Collections.emptyList()),

                // 10. mix null and non‑null ["z", null, "y"]
                Arguments.of("Adding collection mixing null and non‑null elements should preserve order",
                        List.of("z", null, "y"), null, true, List.of("z", null, "y")),

                // 11. iterator() throws NullPointerException
                Arguments.of("Iterator acquisition throws NullPointerException",
                        new IteratorThrowsNullPointerExceptionCollection<>(), NullPointerException.class, false, Collections.emptyList()),

                // 12. size() throws IllegalStateException
                Arguments.of("size() throws IllegalStateException",
                        new SizeThrowsIllegalStateExceptionCollection<>(), IllegalStateException.class, false, Collections.emptyList()),

                // 13. iterator.hasNext() throws RuntimeException during traversal
                Arguments.of("iterator.hasNext() throws RuntimeException during traversal",
                        new IteratorHasNextThrowsRuntimeExceptionCollection<>(), RuntimeException.class, false, Collections.emptyList())
        );
    }

    @Test
    void addAllAddsElementsAndReturnsTrue() {
        // given
        Collection<Integer> toAdd = List.of(10, 20, 30);
        // when
        boolean result = cowaList.addAll(toAdd);
        // then
        assertTrue(result, "addAll should return true when collection is non‑empty");
        assertEquals(3, cowaList.size(), "List size must reflect added elements");
        assertArrayEquals(new Integer[]{10, 20, 30}, cowaList.toArray(), "toArray should contain exactly the added elements in order");
        assertFalse(isFresh(cowaList), "fresh flag must be false after addAll");
    }

    @Test
    void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = cowaList.addAll(empty);
        // then
        assertFalse(result, "addAll should return false when collection is empty");
        assertEquals(0, cowaList.size(), "List size must stay zero after adding empty collection");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should return an empty array");
        assertFalse(isFresh(cowaList), "fresh flag must be false after addAll");
    }

    @Test
    void addAllMultipleCallsAccumulateElements() {
        // first call
        Collection<Integer> first = List.of(1, 2);
        assertTrue(cowaList.addAll(first));
        // second call
        Collection<Integer> second = List.of(3, 4, 5);
        assertTrue(cowaList.addAll(second));
        // verify cumulative state
        assertEquals(5, cowaList.size(), "List should contain 5 elements after two addAll calls");
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, cowaList.toArray(), "Elements must appear in the order they were added");
        assertFalse(isFresh(cowaList), "fresh flag must be false after the last call");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAddAllScenarios")
    void addAllScenarios(String description,
                         Collection<?> input,
                         Class<? extends Throwable> expectedException,
                         boolean expectedResult,
                         List<?> expectedContent) {
        // arrange – possibly pre‑populate the list for some scenarios
        if (description.contains("already contains elements")) {
            // pre‑populate with a single element of the appropriate type
            cowaList.addAll(List.of(1));
        }

        // act & assert
        if (expectedException != null) {
            Throwable thrown = assertThrows(expectedException,
                    () -> cowaList.addAll((Collection) input),
                    description);
            // ensure the fresh flag was cleared even on exception
            assertFalse(isFresh(cowaList), "fresh flag must be false after exception");
        } else {
            boolean result = cowaList.addAll((Collection) input);
            assertEquals(expectedResult, result, description);
            assertFalse(isFresh(cowaList), "fresh flag must be false after successful addAll");
            assertEquals(expectedContent.size(), cowaList.size(),
                    "Size after addAll should match expected content size");
            assertArrayEquals(expectedContent.toArray(), cowaList.toArray(),
                    "Content after addAll should match expected order");
        }
    }

    @Test
    void addAllSelfAddDuplicatesElements() {
        // pre‑populate list with some values
        cowaList.addAll(List.of(1, 2, 3));
        // act – pass the list itself as the collection argument
        boolean result = cowaList.addAll(cowaList);
        // assert
        assertTrue(result, "Self‑add should return true");
        assertFalse(isFresh(cowaList), "fresh flag must be false after self‑add");
        List<Integer> expected = List.of(1, 2, 3, 1, 2, 3);
        assertEquals(expected.size(), cowaList.size(), "Size after self‑add should double");
        assertArrayEquals(expected.toArray(), cowaList.toArray(), "Elements after self‑add must be original followed by duplicate");
    }
}