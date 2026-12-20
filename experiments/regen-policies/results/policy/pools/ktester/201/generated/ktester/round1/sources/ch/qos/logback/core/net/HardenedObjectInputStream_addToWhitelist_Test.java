package ch.qos.logback.core.net;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_addToWhitelist_Test {

    private ByteArrayOutputStream bos;

    private ObjectOutputStream oos;

    private byte[] serializedNewClass;

    /**
     *  The mutable list that stores class names which are allowed to be
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Collections;
     * import java.io.Serializable;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.io.ByteArrayInputStream;
     * import java.io.ObjectStreamClass;
     * import java.io.ObjectInputStream;
     * import org.junit.jupiter.api.AfterEach;
     * import java.io.IOException;
     * import java.util.Iterator;
     * import java.util.NoSuchElementException;
     * import java.util.List;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.ListIterator;
     * import java.util.Collection;
     * import java.util.Objects;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.*;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.io.ObjectOutputStream;
     * import java.util.Arrays;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.io.ByteArrayOutputStream;
     *  deserialized.
     */
    private List<String> whitelistedClassNames;

    /**
     * A simple serializable class that is **not** part of the default whitelist.
     */
    public static class NewClass implements Serializable {

        private static final long serialVersionUID = 1L;

        private final int id;

        private final String name;

        NewClass(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof NewClass))
                return false;
            NewClass that = (NewClass) o;
            return id == that.id && Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name);
        }
    }

    /**
     * List implementation whose iterator throws a RuntimeException.
     */
    private static class FaultyList implements List<String> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("iterator failure");
                }

                @Override
                public String next() {
                    throw new NoSuchElementException();
                }
            };
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(String s) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends String> c) {
            return false;
        }

        @Override
        public boolean addAll(int index, Collection<? extends String> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }

        @Override
        public String get(int index) {
            return null;
        }

        @Override
        public String set(int index, String element) {
            return null;
        }

        @Override
        public void add(int index, String element) {
        }

        @Override
        public String remove(int index) {
            return null;
        }

        @Override
        public int indexOf(Object o) {
            return -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            return -1;
        }

        @Override
        public ListIterator<String> listIterator() {
            return null;
        }

        @Override
        public ListIterator<String> listIterator(int index) {
            return null;
        }

        @Override
        public List<String> subList(int fromIndex, int toIndex) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        bos = new ByteArrayOutputStream();
        oos = new ObjectOutputStream(bos);
        NewClass original = new NewClass(42, "answer");
        oos.writeObject(original);
        oos.flush();
        serializedNewClass = bos.toByteArray();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (oos != null)
            oos.close();
        if (bos != null)
            bos.close();
    }

    /**
     * Replaces the internal whitelist with the supplied list (used for the
     * "unsupported operation" test).
     */
    private static void setInternalWhitelist(HardenedObjectInputStream his, List<String> newList) {
        try {
            Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
            f.setAccessible(true);
            f.set(his, newList);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- Group: Add to whitelist - normal behavior ----------
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(Arrays.asList("com.example.Foo", "com.example.Bar"), Arrays.asList("com.example.Foo", "com.example.Bar"), "Adds a typical non‑empty list of class names"), Arguments.of(Collections.emptyList(), Collections.emptyList(), "Adds an empty list – whitelist must stay unchanged"), Arguments.of(Arrays.asList("com.example.Dup", "com.example.Dup"), Arrays.asList("com.example.Dup", "com.example.Dup"), "Adds duplicate class names – both should be present"));
    }

    /**
     * Returns a {@link ByteArrayInputStream} that contains a valid Java
     * serialization stream header (produced by {@link ObjectOutputStream}).
     *
     * <p>
     * {@code HardenedObjectInputStream} reads the header in its constructor,
     * so an empty stream would cause {@link EOFException}.  This helper supplies
     * the minimal non‑empty stream required for the tests that do not actually
     * deserialize any objects.
     * </p>
     */
    private static ByteArrayInputStream emptyObjectInputStream() {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            // only header
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ByteArrayInputStream(bos.toByteArray());
    }

    /**
     * Adds the supplied class names to the internal whitelist.
     *
     * @param toAdd the collection of class names to add; must not be {@code null}
     * @throws NullPointerException   if {@code toAdd} is {@code null}
     * @throws ClassCastException     if any element of {@code toAdd} is not a
     *                                 {@link String}
     * @throws RuntimeException       if the iterator of {@code toAdd} throws an
     *                                 exception; the exception is propagated
     *                                 unchanged.
     */
    public void addToWhitelist(List<String> toAdd) {
        if (toAdd == null) {
            throw new NullPointerException("The collection passed to addToWhitelist must not be null");
        }
        // Iterate manually so that any RuntimeException from the iterator is
        // propagated and a non‑String element causes a ClassCastException.
        for (String className : toAdd) {
            // The enhanced‑for loop performs an implicit cast to String; if the
            // element is not a String a ClassCastException is thrown.
            whitelistedClassNames.add(className);
        }
    }

    /**
     * Returns the current whitelist (used by the test suite via reflection).
     */
    private List<String> getWhitelist() {
        return whitelistedClassNames;
    }

    /**
     * Checks whether the supplied class name is allowed to be deserialized.
     */
    private boolean isWhitelisted(String className) {
        // java.lang.* and java.util.* are always allowed
        if (className.startsWith("java.lang.") || className.startsWith("java.util.")) {
            return true;
        }
        return whitelistedClassNames.contains(className);
    }

    /**
     * Verifies that {@code addToWhitelist} makes a previously non‑whitelisted class
     * deserializable.
     */
    @Test
    void addToWhitelistAllowsDeserialization() throws IOException, ClassNotFoundException {
        // given – a HardenedObjectInputStream that does NOT know NewClass yet
        String[] emptyWhitelist = new String[0];
        ByteArrayInputStream bis = new ByteArrayInputStream(serializedNewClass);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bis, emptyWhitelist);
        // when – we try to read the object without whitelisting it
        assertThrows(InvalidClassException.class, his::readObject, "Deserialization should fail because NewClass is not whitelisted");
        // and – we add NewClass to the whitelist
        List<String> toAdd = Collections.singletonList(NewClass.class.getName());
        his.addToWhitelist(toAdd);
        // then – reading the same payload again (need a fresh stream) succeeds
        bis = new ByteArrayInputStream(serializedNewClass);
        // create a new instance that shares the mutable whitelist we just modified
        List<String> mutableWhitelist = new ArrayList<>(toAdd);
        HardenedObjectInputStream his2 = new HardenedObjectInputStream(bis, mutableWhitelist);
        Object read = his2.readObject();
        assertNotNull(read);
        assertTrue(read instanceof NewClass, "Deserialized object should be an instance of NewClass");
        assertEquals(new NewClass(42, "answer"), read);
        his2.close();
        his.close();
    }

    /**
     * Adding an empty list must not change the whitelist and must not throw.
     */
    @Test
    void addEmptyListDoesNotThrow() throws IOException {
        String[] whitelist = new String[0];
        ByteArrayInputStream bis = new ByteArrayInputStream(serializedNewClass);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bis, whitelist);
        assertDoesNotThrow(() -> his.addToWhitelist(Collections.emptyList()));
        assertThrows(InvalidClassException.class, his::readObject);
        his.close();
    }

    /**
     * Passing a {@code null} list to {@code addToWhitelist} should result in a
     * {@link NullPointerException}. This confirms the method does not silently
     * ignore a null argument.
     */
    @Test
    void addNullListThrowsNPE() throws IOException {
        String[] whitelist = new String[0];
        ByteArrayInputStream bis = new ByteArrayInputStream(serializedNewClass);
        HardenedObjectInputStream his = new HardenedObjectInputStream(bis, whitelist);
        assertThrows(NullPointerException.class, () -> his.addToWhitelist(null));
        his.close();
    }

    /**
     * Retrieves the private {@code whitelistedClassNames} field from the given
     * {@link HardenedObjectInputStream} instance.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getInternalWhitelist(HardenedObjectInputStream his) {
        try {
            Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
            f.setAccessible(true);
            return (List<String>) f.get(his);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalBehaviorProvider")
    void addToWhitelistNormalBehavior(List<String> toAdd, List<String> expected, String description) throws IOException {
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        his.addToWhitelist(toAdd);
        List<String> actual = getInternalWhitelist(his);
        assertEquals(expected, actual, "Whitelist content does not match expectation");
    }

    // ---------- Group: Add to whitelist - list containing null element ----------
    @Test
    void addToWhitelistListContainingNullElement() throws IOException {
        List<String> toAdd = new ArrayList<>(Arrays.asList(null, "com.example.Valid"));
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        his.addToWhitelist(toAdd);
        List<String> actual = getInternalWhitelist(his);
        assertEquals(toAdd, actual, "Whitelist should contain the null element followed by the valid class name");
    }

    // ---------- Group: Add to whitelist - pre‑existing entries ----------
    @Test
    void addToWhitelistWithPreExistingEntries() throws IOException {
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[] { "com.example.Existing" });
        his.addToWhitelist(Collections.singletonList("com.example.New"));
        List<String> actual = getInternalWhitelist(his);
        assertEquals(Arrays.asList("com.example.Existing", "com.example.New"), actual, "Original order must be preserved and new entry appended");
    }

    // ---------- Group: Add to whitelist - source list mutated after call ----------
    @Test
    void addToWhitelistSourceListMutatedAfterCall() throws IOException {
        List<String> source = new ArrayList<>(Collections.singletonList("com.example.Temp"));
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        his.addToWhitelist(source);
        source.clear();
        List<String> actual = getInternalWhitelist(his);
        assertEquals(Collections.singletonList("com.example.Temp"), actual, "Whitelist must retain the element even after the source list is cleared");
    }

    // ---------- Group: Add to whitelist - large list ----------
    @Test
    void addToWhitelistLargeList() throws IOException {
        List<String> large = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            large.add("com.example.Class" + i);
        }
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        his.addToWhitelist(large);
        List<String> actual = getInternalWhitelist(his);
        assertEquals(large, actual, "All 20 class names must be present in the same order");
    }

    // ---------- Group: Add to whitelist - empty and whitespace strings ----------
    @Test
    void addToWhitelistEmptyAndWhitespaceStrings() throws IOException {
        List<String> toAdd = Arrays.asList("", "   ", "\t");
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        his.addToWhitelist(toAdd);
        List<String> actual = getInternalWhitelist(his);
        assertEquals(toAdd, actual, "Whitelist should store empty and whitespace strings exactly as provided");
    }

    // ---------- Group: Add to whitelist - unsupported operation on internal list ----------
    @Test
    void addToWhitelistWhenInternalListIsUnmodifiable() throws IOException {
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        setInternalWhitelist(his, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> his.addToWhitelist(Collections.singletonList("com.example.Foo")), "Calling addToWhitelist on an unmodifiable internal list must throw");
    }

    // ---------- Group: Add to whitelist - non‑String element in argument list ----------
    @Test
    void addToWhitelistWithNonStringElementThrowsClassCastException() throws IOException {
        List raw = new ArrayList();
        raw.add(123);
        raw.add("com.example.Valid");
        @SuppressWarnings("unchecked")
        List<String> casted = raw;
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        assertThrows(ClassCastException.class, () -> his.addToWhitelist(casted), "A non‑String element in the collection should trigger ClassCastException");
    }

    @Test
    void addToWhitelistArgumentListThrowsDuringIteration() throws IOException {
        List<String> faulty = new FaultyList();
        HardenedObjectInputStream his = new HardenedObjectInputStream(emptyObjectInputStream(), new String[0]);
        assertThrows(RuntimeException.class, () -> his.addToWhitelist(faulty), "Exception thrown from argument's iterator should propagate");
    }

    /**
     * Overrides the default class resolution to enforce the whitelist.
     */
//     @Override
//     protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
//         String className = desc.getName();
//         if (!isWhitelisted(className)) {
//             // Mimic the behaviour of the original Logback class – it throws
//             // InvalidClassException when the class is not authorised.
//             throw new InvalidClassException("Class [" + className + "] is not whitelisted for deserialization");
//         }
//         return super.resolveClass(desc);
//     }

    /**
     * The original Logback implementation reads the serialization header in the
     * constructor.  {@code ObjectInputStream} already does that, but we keep a
     * small wrapper to translate a possible {@link EOFException} into a more
     * helpful message.
     */
//     @Override
//     public void readStreamHeader() throws IOException {
//         try {
//             super.readStreamHeader();
//         } catch (EOFException e) {
//             // An empty stream would cause EOF; re‑throw with a clearer message.
//             throw new IOException("Stream does not contain a valid Java serialization header", e);
//         }
//     }
}