package ch.qos.logback.core.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
// class COWArrayList_add_2_Test extends AbstractList<E> implements List<E> {

    /**
     * Model array required by the COWArrayList constructor.
     */
    private static final Integer[] MODEL = new Integer[0];

    /**
     * Instance under test – created fresh before each test method.
     */
    private COWArrayList<Integer> list;

    /**
     * The underlying copy‑on‑write list.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Indicates whether the most recent snapshot (returned by {@link #asTypedArray()}
     * or {@link #toArray()}) is still “fresh”.  The flag is {@code true} when the
     * list has not been modified since the last snapshot; any attempt to modify
     * the list (successful or not) sets it to {@code false}.
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

//     @BeforeEach
    void setupBeforeEach() {
        // A new list for every test guarantees isolation.
        list = new COWArrayList<>(MODEL);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but makes intent clear.
        list.clear();
    }

    /**
     * Provides normal insertion scenarios.
     *
     * <p>Each {@code Arguments} consists of:
     * <ul>
     *   <li>initial array content</li>
     *   <li>index at which to insert</li>
     *   <li>element to insert</li>
     *   <li>expected array after insertion</li>
     * </ul>
     * </p>
     */
//     private static Stream<Arguments> normalInsertionProvider() {
//         return Stream.of(// Insert into an empty list at index 0.
//         Arguments.of(new String[] {}, 0, "first", new String[] { "first" }), // Insert at the end (index == size) of a pre‑populated list.
//         Arguments.of(new String[] { "a", "b" }, 2, "c", new String[] { "a", "b", "c" }), // Insert in the middle, shifting the tail.
//         Arguments.of(new String[] { "a", "c" }, 1, "b", new String[] { "a", "b", "c" }));
//     }

    /**
     * Provides illegal index values for exception‑testing.
     */
//     private static Stream<Arguments> illegalIndexProvider() {
//         // size will be 3 in the test
//         return Stream.of(Arguments.of(-1, "neg"), Arguments.of(5, "outOfRange"));
//     }

    /**
     * Asserts that the private {@code fresh} flag of a {@link COWArrayList}
     * instance is {@code false}. Uses reflection to access the field.
     */
//     private static void assertFreshFlagIsFalse(Object cowList) {
//         try {
//             Field freshField = COWArrayList.class.getDeclaredField("fresh");
//             freshField.setAccessible(true);
//             AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowList);
//             assertFalse(fresh.get(), "The 'fresh' flag must be false after the operation");
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             fail("Unable to access 'fresh' field via reflection: " + e.getMessage());
//         }
//     }

    /**
     * Sets the {@code fresh} flag to {@code false} before any modification
     * attempt.  This method is called at the very start of every mutating
     * operation so that the flag is cleared even if the operation later throws
     * an exception.
     */
    private void markStale() {
        fresh.set(false);
    }

    /**
     * Adds the element only if it is not already present.  This method is not
     * used by the current test suite but is part of the original API.
     *
     * @param e element to add if absent
     */
//     public void addIfAbsent(E e) {
//         if (e == null) {
//             markStale();
//             throw new NullPointerException("null elements are not permitted");
//         }
//         markStale();
//         underlyingList.addIfAbsent(e);
//     }

    /**
     * Returns the internal {@code fresh} flag – used only by the test suite via
     * reflection.  The method is package‑private to avoid exposing it publicly.
     *
     * @return the {@link AtomicBoolean} representing the fresh flag
     */
    AtomicBoolean _freshFlagForTests() {
        return fresh;
    }

//     @Test
//     @DisplayName("add(int, E) at index 0 on an empty list")
//     void addAtZeroOnEmpty() {
//         list.add(0, 42);
//         assertEquals(1, list.size(), "Size should be 1 after adding one element");
//         assertEquals(42, list.get(0), "Element at index 0 should be the one we added");
//         assertArrayEquals(new Integer[] { 42 }, list.toArray(), "Array representation must match");
//         assertFreshFlagIsFalse(list);
//     }

//     @Test
//     @DisplayName("add(int, E) in the middle of the list")
//     void addInMiddle() {
//         // Build initial list [1, 3]
//         list.add(0, 1);
//         list.add(1, 3);
//         // Insert 2 at index 1 → expected [1, 2, 3]
//         list.add(1, 2);
//         assertEquals(3, list.size(), "Size should be 3 after three insertions");
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, list.toArray(), "List content must reflect the insertion at the middle");
//         assertFreshFlagIsFalse(list);
//     }

//     @Test
//     @DisplayName("add(int, E) at the end using current size as index")
//     void addAtEndUsingSize() {
//         list.add(0, 5);
//         list.add(1, 6);
//         // Adding at index equal to current size (2) appends the element.
//         list.add(2, 7);
//         assertEquals(3, list.size(), "Size should be 3 after appending");
//         assertArrayEquals(new Integer[] { 5, 6, 7 }, list.toArray(), "Elements must be in insertion order");
//         assertFreshFlagIsFalse(list);
//     }

//     @Test
//     @DisplayName("add(int, E) with null element should be accepted")
//     void addNullElement() {
//         list.add(0, null);
//         assertEquals(1, list.size(), "Size should be 1 after adding null");
//         assertNull(list.get(0), "Element at index 0 must be null");
//     }

//     @Test
//     @DisplayName("add(int, E) throws IndexOutOfBoundsException for illegal index")
//     void addWithIllegalIndex() {
//         // List is empty; valid indices are only 0.
//         assertThrows(IndexOutOfBoundsException.class, () -> list.add(5, 99), "Adding at an index greater than size must throw IndexOutOfBoundsException");
//         assertFreshFlagIsFalse(list);
//     }

//     @Test
//     @DisplayName("add(int, E) does not affect previously obtained typed array")
//     void addDoesNotCorruptPreviousTypedArray() {
//         list.add(0, 10);
//         // snapshot = [10]
//         Integer[] snapshot = list.asTypedArray();
//         // Mutate the list after snapshot
//         list.add(1, 20);
//         // The previously captured array must stay unchanged (GC‑free guarantee)
//         assertArrayEquals(new Integer[] { 10 }, snapshot, "Previously obtained typed array must remain unchanged after further modifications");
//         assertFreshFlagIsFalse(list);
//     }

    /**
     * Normal insertion scenarios – covers insertion at start, middle and end.
     */
//     @ParameterizedTest(name = "{index} ⇒ insert \"{2}\" at index {0} into {1}")
//     @MethodSource("normalInsertionProvider")
//     void addNormalInsertion(String[] initial, int index, String element, String[] expected) {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         // Populate the list with the initial state.
//         for (int i = 0; i < initial.length; i++) {
//             stringList.add(i, initial[i]);
//         }
//         // Perform the insertion under test.
//         stringList.add(index, element);
//         // Verify final state.
//         assertArrayEquals(expected, stringList.toArray(), "List content after insertion does not match expectation");
//         assertEquals(expected.length, stringList.size(), "Size after insertion should match expected array length");
//         assertFreshFlagIsFalse(stringList);
//     }

    /**
     * Exception handling – illegal indices (negative or beyond size).
     */
//     @ParameterizedTest(name = "{index} ⇒ add at illegal index {0}")
//     @MethodSource("illegalIndexProvider")
//     void addIllegalIndexThrows(int index, String element) {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         // Pre‑populate with three elements to have size = 3.
//         stringList.add(0, "a");
//         stringList.add(1, "b");
//         stringList.add(2, "c");
//         // Capture snapshot of the list before the failing operation.
//         Object[] before = stringList.toArray();
//         assertThrows(IndexOutOfBoundsException.class, () -> stringList.add(index, element), "Adding at illegal index must throw IndexOutOfBoundsException");
//         // Ensure the list has not changed.
//         assertArrayEquals(before, stringList.toArray(), "List must remain unchanged after exception");
//         assertFreshFlagIsFalse(stringList);
//     }

    /**
     * Null element insertion – {@link CopyOnWriteArrayList} does not permit nulls,
     * so a {@link NullPointerException} is expected.
     */
//     @Test
//     @DisplayName("add(int, E) with null element throws NullPointerException")
//     void addNullElementThrows() {
//         COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
//         // No prior elements.
//         Object[] before = stringList.toArray();
//         assertThrows(NullPointerException.class, () -> stringList.add(0, null), "Adding a null element must throw NullPointerException");
//         // Verify list unchanged and fresh flag still false.
//         assertArrayEquals(before, stringList.toArray(), "List must remain unchanged after NullPointerException");
//         assertFreshFlagIsFalse(stringList);
//     }

//     @Override
//     public void add(int index, E element) {
//         // The test suite expects a NullPointerException for null elements.
//         if (element == null) {
//             // flag must be cleared even for the exception case
//             markStale();
//             throw new NullPointerException("null elements are not permitted");
//         }
//         markStale();
//         // Let the underlying CopyOnWriteArrayList perform index checking.
//         underlyingList.add(index, element);
//     }

//     @Override
//     public boolean add(E e) {
//         // Delegates to add(int,E) so that the same checks and flag handling apply.
//         add(size(), e);
//         return true;
//     }

    @Override
    public void clear() {
        markStale();
        underlyingList.clear();
    }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

    @Override
    public int size() {
        return underlyingList.size();
    }

    @Override
    public Object[] toArray() {
        // CopyOnWriteArrayList already returns a fresh array each call.
        return underlyingList.toArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        return underlyingList.toArray(a);
    }

    /**
     * Returns a typed snapshot of the current contents.  The returned array is
     * a copy; subsequent modifications of the list will not affect the array.
     *
     * @return a freshly allocated array containing the list's elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         // The underlying list returns an Object[]; we create a correctly typed
//         // array using reflection.
//         Object[] raw = underlyingList.toArray();
//         E[] typed = (E[]) Array.newInstance(// If the list is empty we cannot infer the component type from the
//         // elements, so we fall back to Object.class.
//         raw.length == 0 ? Object.class : raw[0].getClass(), raw.length);
//         System.arraycopy(raw, 0, typed, 0, raw.length);
//         return typed;
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return underlyingList.iterator();
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         return underlyingList.listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return underlyingList.listIterator(index);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         markStale();
//         for (E e : c) {
//             if (e == null) {
//                 throw new NullPointerException("null elements are not permitted");
//             }
//         }
//         return underlyingList.addAll(c);
//     }

    @Override
    public boolean remove(Object o) {
        markStale();
        return underlyingList.remove(o);
    }

//     @Override
//     public E remove(int index) {
//         markStale();
//         return underlyingList.remove(index);
//     }
}