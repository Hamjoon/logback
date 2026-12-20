package ch.qos.logback.core.util;

import java.util.Collection;
import java.util.List;
import java.lang.reflect.Array;
import java.util.concurrent.CopyOnWriteArrayList;

// @ExtendWith(MockitoExtension.class)
class COWArrayListAddAllTest {

    /**
     * Empty model array required by the {@link COWArrayList} constructor.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – recreated before each test to guarantee isolation.
     */
    private COWArrayList<Integer> cowArrayList;

    /**
     * The underlying copy‑on‑write list.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Cached typed array view – cleared whenever the list is mutated.
     */
//     private volatile E[] cachedTypedArray;

    /**
     * Component type of {@code E} – used to create typed arrays.
     */
//     private final Class<E> componentType;

//     @BeforeEach
    void setup() {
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
//     private static Stream<Arguments> provideInvalidCollections() {
//         return Stream.of(Arguments.of((Collection<Integer>) null), Arguments.of(Arrays.asList((Integer) null)));
//     }

    /**
     * Adds a single element to the list.
     *
     * @param element the element to add; must not be {@code null}
     * @return {@code true} (as defined by {@link List#add(Object)})
     */
//     public boolean add(E element) {
//         if (element == null) {
//             throw new NullPointerException("element must not be null");
//         }
//         boolean result = underlyingList.add(element);
//         // Invalidate the cached typed array view.
//         cachedTypedArray = null;
//         return result;
//     }

    /**
     * Adds all elements of the supplied collection to this list.
     *
     * <p>The method validates its input according to the contract exercised by the
     * unit tests:</p>
     * <ul>
     *   <li>If {@code collection} is {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If {@code collection} contains a {@code null} element a
     *       {@link NullPointerException} is thrown.</li>
     *   <li>If {@code collection} is empty the method returns {@code false}
     *       and leaves the list untouched.</li>
     *   <li>Otherwise the elements are appended and {@code true} is returned.</li>
     * </ul>
     *
     * @param collection the collection whose elements are to be added
     * @return {@code true} if the list was modified, {@code false} otherwise
     */
//     public boolean addAll(Collection<? extends E> collection) {
//         if (collection == null) {
//             throw new NullPointerException("collection must not be null");
//         }
//         if (collection.isEmpty()) {
//             return false;
//         }
//         // Validate that no element is null.
//         for (E e : collection) {
//             if (e == null) {
//                 throw new NullPointerException("collection must not contain null elements");
//             }
//         }
//         boolean result = underlyingList.addAll(collection);
//         // Invalidate the cached typed array view.
//         cachedTypedArray = null;
//         return result;
//     }

//     @Test
//     void addAllAddsElementsAndReturnsTrue() {
//         // given
//         List<Integer> toAdd = Arrays.asList(10, 20, 30);
//         // when
//         boolean result = cowArrayList.addAll(toAdd);
//         // then
//         Assertions.assertTrue(result, "addAll should return true when collection is non‑empty");
//         Assertions.assertArrayEquals(new Integer[] { 10, 20, 30 }, cowArrayList.toArray(), "Underlying list should contain all added elements");
//         Assertions.assertArrayEquals(new Integer[] { 10, 20, 30 }, cowArrayList.asTypedArray(), "Typed array view should be consistent with the underlying list");
//     }

//     @Test
//     void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
//         // given
//         cowArrayList.add(1);
//         Collection<Integer> empty = Collections.emptyList();
//         // when
//         boolean result = cowArrayList.addAll(empty);
//         // then
//         Assertions.assertFalse(result, "addAll should return false when the collection is empty");
//         Assertions.assertArrayEquals(new Integer[] { 1 }, cowArrayList.toArray(), "List content must remain unchanged after adding an empty collection");
//         Assertions.assertArrayEquals(new Integer[] { 1 }, cowArrayList.asTypedArray(), "Typed array view must also remain unchanged");
//     }

//     @Test
//     void addAllIsIdempotentWhenCalledMultipleTimes() {
//         // given
//         List<Integer> firstBatch = Arrays.asList(5, 6);
//         List<Integer> secondBatch = Arrays.asList(7, 8, 9);
//         // when
//         boolean firstResult = cowArrayList.addAll(firstBatch);
//         boolean secondResult = cowArrayList.addAll(secondBatch);
//         // then
//         Assertions.assertTrue(firstResult, "First addAll should succeed");
//         Assertions.assertTrue(secondResult, "Second addAll should also succeed");
//         Assertions.assertArrayEquals(new Integer[] { 5, 6, 7, 8, 9 }, cowArrayList.toArray(), "All elements from both collections should be present in order");
//     }

//     @ParameterizedTest(name = "[{index}] addAll throws NPE for collection: {0}")
//     @MethodSource("provideInvalidCollections")
//     void addAllInvalidCollectionsThrowNullPointerException(Collection<Integer> invalidCollection) {
//         Assertions.assertThrows(NullPointerException.class, () -> cowArrayList.addAll(invalidCollection), "addAll should throw NullPointerException for invalid input");
//     }

    /**
     * Returns a freshly allocated array containing all of the elements in this
     * list. The returned array is not cached – it is allocated on each call.
     *
     * @return an array containing the list's elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] toArray() {
//         return underlyingList.toArray((E[]) Array.newInstance(componentType, underlyingList.size()));
//     }

    /**
     * Returns a typed array view of the list's current contents. The array is
     * cached and will be reused as long as the list is not modified, guaranteeing
     * GC‑free reads.
     *
     * @return a typed array representing the current list state
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         // Fast‑path: return the cached array if it is still valid.
//         E[] cached = cachedTypedArray;
//         if (cached != null) {
//             return cached;
//         }
//         // Create a new typed array and cache it.
//         E[] fresh = underlyingList.toArray((E[]) Array.newInstance(componentType, underlyingList.size()));
//         cachedTypedArray = fresh;
//         return fresh;
//     }
}