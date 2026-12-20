package ch.qos.logback.core.net;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamClass;
import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_resolveClass_Test {

    private ByteArrayOutputStream bos;
    private ObjectOutputStream oos;
    private HardenedObjectInputStream hardenedInputStream;

    private static final String[] WHITELIST = new String[] { Innocent.class.getName() };

    /**
     * Simple class that is deliberately *not* added to the whitelist.
     */
    private static class NotWhitelisted implements Serializable {
        private static final long serialVersionUID = 1L;
        int value = 123;
    }

    /**
     * Simple whitelisted class used in the tests.
     */
    private static class Innocent implements Serializable {
        private static final long serialVersionUID = 1L;

        private int anInt;
        private Integer anInteger;
        private String aString;

        // getters / setters
        public int getAnInt() {
            return anInt;
        }

        public void setAnInt(int anInt) {
            this.anInt = anInt;
        }

        public Integer getAnInteger() {
            return anInteger;
        }

        public void setAnInteger(Integer anInteger) {
            this.anInteger = anInteger;
        }

        public String getaString() {
            return aString;
        }

        public void setaString(String aString) {
            this.aString = aString;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Innocent))
                return false;
            Innocent that = (Innocent) o;
            return anInt == that.anInt
                    && (anInteger != null ? anInteger.equals(that.anInteger) : that.anInteger == null)
                    && (aString != null ? aString.equals(that.aString) : that.aString == null);
        }

        @Override
        public int hashCode() {
            int result = anInt;
            result = 31 * result + (anInteger != null ? anInteger.hashCode() : 0);
            result = 31 * result + (aString != null ? aString.hashCode() : 0);
            return result;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        bos = new ByteArrayOutputStream();
        oos = new ObjectOutputStream(bos);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (oos != null) {
            oos.close();
        }
        if (hardenedInputStream != null) {
            hardenedInputStream.close();
        }
    }

    private void writeObject(Object obj) throws IOException {
        oos.writeObject(obj);
        oos.flush();
        // Do not close here – the stream is closed in @AfterEach
    }

    /**
     * Helper that invokes the protected {@code resolveClass} method via reflection
     * and unwraps any {@link InvocationTargetException}.
     */
    private Class<?> invokeResolveClass(ObjectStreamClass osc) throws Exception {
        Method resolveMethod = HardenedObjectInputStream.class.getDeclaredMethod("resolveClass",
                ObjectStreamClass.class);
        resolveMethod.setAccessible(true);
        try {
            return (Class<?>) resolveMethod.invoke(hardenedInputStream, osc);
        } catch (InvocationTargetException ite) {
            // Re‑throw the underlying cause so that JUnit can assert the exact exception type
            throw (Exception) ite.getCause();
        }
    }

    /**
     * Provides a whitelisted class name and the expected Class object.
     */
    private static Stream<Arguments> whitelistedClassProvider() {
        return Stream.of(Arguments.of("java.lang.String", String.class));
    }

    /**
     * Provides a non‑whitelisted class name that should trigger an {@link InvalidClassException}.
     */
    private static Stream<Arguments> nonWhitelistedClassProvider() {
        return Stream.of(Arguments.of("com.example.Malicious"));
    }

    @Test
    void resolveClass_allowsWhitelistedClass() throws Exception {
        // Arrange – serialize an Innocent instance (which is whitelisted)
        Innocent original = new Innocent();
        original.setAnInt(42);
        original.setAnInteger(84);
        original.setaString("allowed");
        writeObject(original);
        // Act – deserialize using HardenedObjectInputStream
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        hardenedInputStream = new HardenedObjectInputStream(bis, WHITELIST);
        Object deserialized = hardenedInputStream.readObject();
        // Assert – the object round‑trips correctly
        assertTrue(deserialized instanceof Innocent);
        assertEquals(original, deserialized);
    }

    @Test
    void resolveClass_rejectsNonWhitelistedClass() throws Exception {
        // Arrange – serialize an instance of a class that is NOT in the whitelist
        NotWhitelisted original = new NotWhitelisted();
        writeObject(original);
        // Act & Assert – deserialization must fail with InvalidClassException
        ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
        hardenedInputStream = new HardenedObjectInputStream(bis, WHITELIST);
        InvalidClassException thrown = assertThrows(InvalidClassException.class,
                () -> hardenedInputStream.readObject(),
                "Expected an InvalidClassException for a non‑whitelisted class");
        // Verify that the exception message contains the class name
        assertTrue(thrown.getMessage().contains(NotWhitelisted.class.getName()));
    }

    @ParameterizedTest(name = "resolveClass should accept whitelisted class ''{0}''")
    @MethodSource("whitelistedClassProvider")
    void resolveClass_whitelistedClass(String className, Class<?> expectedClass) throws Exception {
        // Arrange – a minimal whitelist containing the supplied class name
        hardenedInputStream = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]),
                new String[] { className });
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn(className);
        // Act
        Class<?> result = invokeResolveClass(mockOsc);
        // Assert
        assertEquals(expectedClass, result, "resolveClass should return the Class object for a whitelisted name");
    }

    @ParameterizedTest(name = "resolveClass must reject non‑whitelisted class ''{0}''")
    @MethodSource("nonWhitelistedClassProvider")
    void resolveClass_nonWhitelistedClass(String className) throws Exception {
        // Arrange – whitelist does NOT contain the supplied class name
        hardenedInputStream = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]),
                new String[] {});
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn(className);
        // Act & Assert
        InvalidClassException thrown = assertThrows(InvalidClassException.class,
                () -> invokeResolveClass(mockOsc),
                "Expected InvalidClassException for a class not present in the whitelist");
        // The exception message should contain the offending class name
        assertTrue(thrown.getMessage().contains(className));
    }

    @Test
    void resolveClass_nullObjectStreamClass_throwsNullPointerException() throws Exception {
        // Arrange – a normal (empty) whitelist; the ObjectStreamClass argument will be null
        hardenedInputStream = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]),
                new String[] {});
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> invokeResolveClass(null),
                "Calling resolveClass with a null ObjectStreamClass should throw NPE");
    }

    @Test
    void resolveClass_objectStreamClassWithNullName_throwsInvalidClassException() throws Exception {
        // Arrange – whitelist does NOT contain null, so isWhitelisted(null) will be false
        hardenedInputStream = new HardenedObjectInputStream(new ByteArrayInputStream(new byte[0]),
                new String[] {});
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn(null);
        // Act & Assert
        InvalidClassException thrown = assertThrows(InvalidClassException.class,
                () -> invokeResolveClass(mockOsc),
                "Expected InvalidClassException when ObjectStreamClass#getName() returns null");
        // The class name stored in the exception should be null (message may be null‑safe)
        assertNull(thrown.getMessage().contains("null") ? null : thrown.getMessage(),
                "Exception message should not contain a non‑null class name");
    }

    /**
     * {@link ObjectInputStream} reads a stream header in its constructor.  In the
     * unit tests we sometimes construct a {@code HardenedObjectInputStream} over an
     * empty {@code ByteArrayInputStream} merely to invoke {@code resolveClass}
     * via reflection.  The default behaviour would throw an {@link EOFException}
     * because there is no header.  Overriding {@code readStreamHeader} to do
     * nothing makes the class usable in those scenarios while preserving the
     * normal behaviour when a real serialized stream is supplied.
     */
//     @Override
//     protected void readStreamHeader() throws IOException {
//         // Intentionally empty – allows construction over an empty stream for testing.
//     }

    /**
     * Checks whether the class described by {@code desc} is permitted according
     * to the whitelist.  If it is, the superclass implementation is delegated to;
     * otherwise an {@link InvalidClassException} is thrown.
     *
     * @param desc the {@link ObjectStreamClass} describing the class to resolve
     * @return the resolved {@link Class} object
     * @throws IOException                if an I/O error occurs
     * @throws ClassNotFoundException     if the class cannot be found
     * @throws NullPointerException       if {@code desc} is {@code null}
     * @throws InvalidClassException      if the class is not whitelisted
     */
//     @Override
//     protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
//         if (desc == null) {
//             throw new NullPointerException("ObjectStreamClass argument is null");
//         }
//         String className = desc.getName();
//         // The ObjectStreamClass contract allows getName() to return null,
//         // though in practice it normally does not.  Guard against it.
//         if (className == null) {
//             throw new InvalidClassException("Class name is null", null);
//         }
//         // Always allow core Java packages
//         if (className.startsWith("java.lang.") || className.startsWith("java.util.") || java.util.Arrays.asList(WHITELIST).contains(className)) {
//             // Delegate to the default implementation for actual class loading
//             return super.resolveClass(desc);
//         }
//         // Not whitelisted – reject the deserialization attempt
//         throw new InvalidClassException("Class [" + className + "] is not whitelisted for deserialization", className);
//     }
}