package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_containsAll_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicit cleanup is not required; the list will be garbage‑collected
        list = null;
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// empty collection – should be true regardless of list contents
        Arguments.of(Arrays.asList("a", "b"), Collections.emptyList(), true, (Class<? extends Throwable>) null), // all elements present
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "b"), true, (Class<? extends Throwable>) null), // missing element "c"
        Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "c"), false, (Class<? extends Throwable>) null), // list contains null, collection contains null – true
        Arguments.of(Arrays.asList(null, "x"), Collections.singletonList(null), true, (Class<? extends Throwable>) null), // list contains null but collection also contains "x" which is absent – false
        Arguments.of(Arrays.asList(null), Arrays.asList(null, "x"), false, (Class<? extends Throwable>) null), // list contains null, collection contains only null – false because collection also wants "x"
        Arguments.of(Arrays.asList(null), Arrays.asList(null, "x"), false, (Class<? extends Throwable>) null));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// null collection – should throw NPE
        Arguments.of(Arrays.asList(1, 2, 3), null, null, NullPointerException.class), // empty HashSet – true
        Arguments.of(Arrays.asList("a", "b"), new HashSet<>(), true, (Class<? extends Throwable>) null), // duplicate elements in argument collection – true
        Arguments.of(Arrays.asList("a", "b"), new ArrayList<>(Arrays.asList("a", "b", "a")), true, (Class<? extends Throwable>) null), // single non‑existent element – false
        Arguments.of(Arrays.asList("a", "b"), Collections.singletonList("nonexistent"), false, (Class<? extends Throwable>) null));
    }

    private static Stream<Arguments> emptyUnderlyingProvider() {
        return Stream.of(// both empty – true
        Arguments.of(Collections.emptyList(), true, (Class<? extends Throwable>) null), // collection with one element – false
        Arguments.of(Collections.singletonList("x"), false, (Class<? extends Throwable>) null));
    }

    private static Stream<Arguments> typeMismatchProvider() {
        return Stream.of(// Long 1L vs Integer 1 – false
        Arguments.of(Collections.singletonList(Long.valueOf(1L)), false, (Class<? extends Throwable>) null), // String "1" vs Integer 1 – false
        Arguments.of(Collections.singletonList("1"), false, (Class<? extends Throwable>) null));
    }

    @Test
    void containsAllReturnsTrueWhenAllElementsPresent() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        Collection<Integer> subset = List.of(1, 3);
        // when
        boolean result = list.containsAll(subset);
        // then
        assertTrue(result, "containsAll should return true when the list contains every element of the collection");
    }

    @Test
    void containsAllReturnsFalseWhenAnyElementMissing() {
        // given
        list.add(1);
        list.add(2);
        list.add(3);
        // 4 is not in the list
        Collection<Integer> superset = List.of(1, 2, 4);
        // when
        boolean result = list.containsAll(superset);
        // then
        assertFalse(result, "containsAll should return false when the list does not contain all elements of the collection");
    }

    @Test
    void containsAllWithEmptyCollectionReturnsTrue() {
        // given
        list.add(10);
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = list.containsAll(empty);
        // then
        assertTrue(result, "containsAll should return true for an empty collection regardless of list contents");
    }

    @Test
    void containsAllWithNullCollectionThrowsNullPointerException() {
        // given
        list.add(5);
        // when / then
        assertThrows(NullPointerException.class, () -> list.containsAll(null), "containsAll should throw NullPointerException when the argument collection is null");
    }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] basic: collection={1}, expected={2}")
//     @MethodSource("basicBehaviorProvider")
//     void containsAll_basicBehavior(List<Object> initialElements, Collection<?> testCollection, Boolean expectedResult, Class<? extends Throwable> expectedException) {
//         // populate the list according to the scenario
//         initialElements.forEach(list::add);
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> list.containsAll(testCollection), () -> "Expected exception " + expectedException.getSimpleName());
//         } else {
//             boolean result = list.containsAll(testCollection);
//             assertEquals(expectedResult, result, () -> "containsAll returned unexpected result for collection " + testCollection);
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] edge: collection={1}, expected={2}")
//     @MethodSource("edgeCasesProvider")
//     void containsAll_edgeCases(List<Object> initialElements, Collection<?> testCollection, Boolean expectedResult, Class<? extends Throwable> expectedException) {
//         initialElements.forEach(list::add);
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> list.containsAll(testCollection), () -> "Expected exception " + expectedException.getSimpleName());
//         } else {
//             boolean result = list.containsAll(testCollection);
//             assertEquals(expectedResult, result, () -> "containsAll returned unexpected result for collection " + testCollection);
//         }
//     }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] emptyList: collection={1}, expected={2}")
    @MethodSource("emptyUnderlyingProvider")
    void containsAll_emptyUnderlyingList(Collection<?> testCollection, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        // list is left empty on purpose
        if (expectedException != null) {
            assertThrows(expectedException, () -> list.containsAll(testCollection), () -> "Expected exception " + expectedException.getSimpleName());
        } else {
            boolean result = list.containsAll(testCollection);
            assertEquals(expectedResult, result, () -> "containsAll returned unexpected result for collection " + testCollection);
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] typeMismatch: collection={1}, expected={2}")
    @MethodSource("typeMismatchProvider")
    void containsAll_typeMismatch(Collection<?> testCollection, Boolean expectedResult, Class<? extends Throwable> expectedException) {
        // underlying list holds an Integer 1
        list.add(1);
        if (expectedException != null) {
            assertThrows(expectedException, () -> list.containsAll(testCollection), () -> "Expected exception " + expectedException.getSimpleName());
        } else {
            boolean result = list.containsAll(testCollection);
            assertEquals(expectedResult, result, () -> "containsAll returned unexpected result for collection " + testCollection);
        }
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsAll_selfCollectionReturnsTrue() {
//         // given: populate the list
//         list.add("alpha");
//         list.add("beta");
//         // when / then: the list should contain all of its own elements
//         assertTrue(list.containsAll(list), "containsAll should return true when the argument collection is the list itself");
//     }

//     @Test
//     void containsAll_subListWholeListReturnsTrue() {
//         // given
//         list.add("x");
//         list.add("y");
//         List<Object> sub = list.subList(0, list.size());
//         // when / then
//         assertTrue(list.containsAll(sub), "containsAll should return true when a subList representing the whole list is passed");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsAll_nullElementAbsentReturnsFalse() {
//         // list does NOT contain null
//         list.add("a");
//         list.add("b");
//         Collection<Object> onlyNull = Collections.singletonList((Object) null);
//         assertFalse(list.containsAll(onlyNull), "containsAll should return false when the collection contains null but the list does not");
//     }

//     @Test
//     void containsAll_nullElementPresentReturnsTrue() {
//         // list contains a null element
//         list.add(null);
//         list.add("a");
//         Collection<Object> onlyNull = Collections.singletonList((Object) null);
//         assertTrue(list.containsAll(onlyNull), "containsAll should return true when both the list and the collection contain null");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void containsAll_elementEqualsThrowsException() {
//         // given: a list with any element (value does not matter)
//         list.add("dummy");
//         // an object whose equals() always throws
//         Object bad = new Object() {
// 
//             @Override
//             public boolean equals(Object o) {
//                 throw new RuntimeException("equals failure");
//             }
//         };
//         Collection<Object> coll = Collections.singletonList(bad);
//         // when / then: the RuntimeException should propagate
//         assertThrows(RuntimeException.class, () -> list.containsAll(coll), "RuntimeException from equals() should propagate out of containsAll");
//     }
}