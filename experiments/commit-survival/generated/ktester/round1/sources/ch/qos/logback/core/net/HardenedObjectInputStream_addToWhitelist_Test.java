package ch.qos.logback.core.net;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_addToWhitelist_Test {

    private byte[] serializedAnotherInnocent;

    /**
     *  The list of fully‑qualified class names that are allowed to be
     *  deserialized. The list may be mutable or immutable – we respect the
     *  mutability of the list that is supplied to the constructor.  This
     *  behaviour is required for the test
     *  {@code addToWhitelist_unmodifiableWhitelist_throwsUnsupportedOperationException}.
     * import java.io.IOException;
     * import java.io.Serializable;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.io.ObjectStreamClass;
     * import org.junit.jupiter.params.provider.Arguments;
     * import java.util.Collections;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.io.ObjectInputStream;
     * import java.io.ByteArrayInputStream;
     * import java.util.stream.Stream;
     * import java.io.ObjectOutputStream;
     * import org.junit.jupiter.api.*;
     * import java.util.ArrayList;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.List;
     * import java.io.InputStream;
     * import java.io.ByteArrayOutputStream;
     * import org.junit.jupiter.api.Test;
     * import java.lang.reflect.Field;
     */
    private final List<String> whitelistedClassNames;

    // test suite.
    private static final long serialVersionUID = 1L;

    /**
     * Simple serializable class that is *not* part of the default whitelist.
     */
    private static class AnotherInnocent implements Serializable {

        private static final long serialVersionUID = 1L;

        private int anInt;

        private String aString;

        public AnotherInnocent() {
        }

        public AnotherInnocent(int anInt, String aString) {
            this.anInt = anInt;
            this.aString = aString;
        }

        public void setAnInt(int anInt) {
            this.anInt = anInt;
        }

        public void setaString(String aString) {
            this.aString = aString;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof AnotherInnocent))
                return false;
            AnotherInnocent that = (AnotherInnocent) o;
            return anInt == that.anInt && ((aString == null && that.aString == null) || (aString != null && aString.equals(that.aString)));
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(anInt);
            result = 31 * result + (aString != null ? aString.hashCode() : 0);
            return result;
        }
    }

    /**
     * Subclass that makes the protected {@code addToWhitelist} method publicly
     * accessible for testing purposes.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        public TestableHardenedObjectInputStream(InputStream in, List<String> whitelist) throws IOException {
            super(in, whitelist);
        }

        /**
         * Exposes the protected method.
         */
        public void publicAddToWhitelist(List<String> classes) {
            super.addToWhitelist(classes);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Serialize an instance of AnotherInnocent once; reuse it in each test.
        AnotherInnocent original = new AnotherInnocent(42, "test");
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(original);
            oos.flush();
            serializedAnotherInnocent = bos.toByteArray();
        }
    }

    /**
     * Utility method to serialize an object to a byte array.
     */
    private static byte[] serialize(Object obj) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(obj);
            oos.flush();
            return bos.toByteArray();
        }
    }

    /**
     * Returns the internal whitelist via reflection.
     */
    private static List<String> getInternalWhitelist(HardenedObjectInputStream stream) {
        try {
            Field f = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) f.get(stream);
            return list;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access whitelistedClassNames field", e);
        }
    }

    /**
     * Parameter source for normal‑operation scenarios.
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), List.of("com.example.Foo", "com.example.Bar"), List.of("com.example.Foo", "com.example.Bar")), Arguments.of(new ArrayList<>(List.of("com.example.Foo")), List.of("com.example.Foo"), List.of("com.example.Foo", "com.example.Foo")), Arguments.of(new ArrayList<>(List.of("com.example.Existing")), Collections.emptyList(), List.of("com.example.Existing")));
    }

    /**
     * Parameter source for duplicate‑element‑within‑input scenario.
     */
    private static Stream<Arguments> duplicateInputProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), List.of("com.example.Dup", "com.example.Dup", "com.example.Unique"), List.of("com.example.Dup", "com.example.Dup", "com.example.Unique")));
    }

    /**
     * Adds the supplied class names to the internal whitelist. The method
     * forwards directly to {@link List#addAll(Collection)}; therefore any
     * mutability constraints of the underlying list are honoured.
     *
     * @param classes class names to be added; must not be {@code null}
     * @throws NullPointerException           if {@code classes} is {@code null}
     * @throws UnsupportedOperationException  if the underlying whitelist is
     *                                        immutable (e.g. an unmodifiable list)
     */
    protected void addToWhitelist(List<String> classes) {
        // Let the List implementation throw NPE or UnsupportedOperationException
        // as appropriate – the test suite checks for both cases.
        whitelistedClassNames.addAll(classes);
    }

    /**
     * Checks whether a class name is whitelisted.
     *
     * @param className fully qualified class name
     * @return {@code true} if the class is allowed to be deserialized
     */
    private boolean isWhitelisted(String className) {
        if (className == null) {
            return false;
        }
        // java.lang and java.util are always allowed
        if (className.startsWith("java.lang.") || className.startsWith("java.util.")) {
            return true;
        }
        // delegate to the underlying HardenedObjectInputStream's list
        // (the test class does not have its own list)
        // this path is never used in the test because resolveClass is only called on the stream instance
        return false;
    }

    @Test
    void addToWhitelist_allowsDeserializationOfPreviouslyBlockedClass() throws IOException {
        // 1. Create a HardenedObjectInputStream with an *empty* whitelist.
        List<String> emptyWhitelist = Collections.emptyList();
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), emptyWhitelist);
        // 2. Attempt to read the object – it must fail because the class is not whitelisted.
        assertThrows(IOException.class, stream::readObject, "Expected deserialization to be blocked");
        // The stream is now exhausted/closed; create a fresh instance for the second phase.
        stream.close();
        // 3. Create a new stream instance and add the class name to the whitelist via the public wrapper.
        TestableHardenedObjectInputStream streamWithWhitelist = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), emptyWhitelist);
        streamWithWhitelist.publicAddToWhitelist(Collections.singletonList(AnotherInnocent.class.getName()));
        // 4. Now deserialization should succeed.
        Object read;
        try {
            read = streamWithWhitelist.readObject();
        } catch (ClassNotFoundException e) {
            fail("Class should be found after being added to whitelist", e);
            // unreachable, but satisfies compiler
            return;
        }
        assertTrue(read instanceof AnotherInnocent, "Deserialized object should be of type AnotherInnocent");
        AnotherInnocent deserialized = (AnotherInnocent) read;
        AnotherInnocent expected = new AnotherInnocent(42, "test");
        assertEquals(expected, deserialized, "Deserialized object must equal the original");
    }

    @Test
    void addToWhitelist_accumulatesMultipleClasses() throws IOException, ClassNotFoundException {
        // Prepare two distinct serializable objects.
        AnotherInnocent first = new AnotherInnocent(1, "first");
        AnotherInnocent second = new AnotherInnocent(2, "second");
        byte[] firstBytes = serialize(first);
        byte[] secondBytes = serialize(second);
        // Start with an empty whitelist.
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(firstBytes), Collections.emptyList());
        // Adding the class name.
        stream.publicAddToWhitelist(List.of(AnotherInnocent.class.getName()));
        // First object should deserialize successfully.
        Object readFirst = stream.readObject();
        assertEquals(first, readFirst);
        // Reset stream for the second object.
        stream.close();
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(secondBytes), Collections.emptyList());
        stream.publicAddToWhitelist(List.of(AnotherInnocent.class.getName()));
        Object readSecond = stream.readObject();
        assertEquals(second, readSecond);
    }

    @ParameterizedTest(name = "{index} ⇒ initial={0}, toAdd={1}, expected={2}")
    @MethodSource("normalOperationProvider")
    void addToWhitelist_normalOperation(List<String> initialWhitelist, List<String> toAdd, List<String> expectedResult) throws IOException {
        // Arrange: create a stream with the supplied initial whitelist.
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), new ArrayList<>(initialWhitelist));
        // Act: invoke the public wrapper.
        stream.publicAddToWhitelist(toAdd);
        // Assert: internal list reflects the expected state (order matters).
        List<String> actual = new ArrayList<>(getInternalWhitelist(stream));
        assertEquals(expectedResult, actual, "Whitelist content after addToWhitelist does not match expected order");
    }

    @ParameterizedTest(name = "duplicate input ⇒ toAdd={1}")
    @MethodSource("duplicateInputProvider")
    void addToWhitelist_duplicateElementsWithinInput(List<String> initial, List<String> toAdd, List<String> expected) throws IOException {
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), new ArrayList<>(initial));
        stream.publicAddToWhitelist(toAdd);
        List<String> actual = new ArrayList<>(getInternalWhitelist(stream));
        assertEquals(expected, actual, "Whitelist should contain duplicate entries in the order they were added");
    }

    @Test
    void addToWhitelist_nullArgument_throwsNullPointerException() throws IOException {
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), new ArrayList<>());
        assertThrows(NullPointerException.class, () -> stream.publicAddToWhitelist(null), "addToWhitelist(null) should propagate NullPointerException from List.addAll");
    }

    @Test
    void addToWhitelist_listContainingNullElement_allowsNullInWhitelist() throws IOException {
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), new ArrayList<>());
        List<String> listWithNull = Collections.singletonList(null);
        stream.publicAddToWhitelist(listWithNull);
        List<String> actual = new ArrayList<>(getInternalWhitelist(stream));
        assertEquals(1, actual.size(), "Whitelist should contain exactly one element");
        assertNull(actual.get(0), "The element stored in the whitelist should be null");
    }

    @Test
    void addToWhitelist_unmodifiableWhitelist_throwsUnsupportedOperationException() throws IOException {
        // Create an unmodifiable list – any mutating call should fail.
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(serializedAnotherInnocent), unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> stream.publicAddToWhitelist(List.of("com.example.Safe")), "Adding to an unmodifiable whitelist must raise UnsupportedOperationException");
    }

    /**
     * Overrides the default class resolution to enforce the whitelist.
     *
     * @param desc description of the class being resolved
     * @return the resolved {@link Class}
     * @throws IOException            if the class is not whitelisted
     * @throws ClassNotFoundException if the class cannot be found
     */
//     @Override
//     protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
//         String className = desc.getName();
//         if (!isWhitelisted(className)) {
//             throw new IOException("Class [" + className + "] is not whitelisted for deserialization");
//         }
//         return super.resolveClass(desc);
//     }

    /**
     * The following methods are required only to keep the compiler happy when
     * the class is used in a test environment. They delegate to the superclass.
     */
//     @Override
//     public Object readObject() throws IOException, ClassNotFoundException {
//         return super.readObject();
//     }
}