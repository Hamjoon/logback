package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_resolveClass_Test extends ObjectInputStream {

//     private ByteArrayInputStream dummyInput;

    private TestableHardenedObjectInputStream stream;

    /**
     * Set of fully‑qualified class names that are allowed to be deserialized.
     */
    private final Set<String> whitelist = new HashSet<>();

    /**
     * Subclass that makes the protected methods of {@link HardenedObjectInputStream}
     * accessible for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

//         TestableHardenedObjectInputStream(ByteArrayInputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        /**
         * Expose {@code resolveClass} for the tests.
         */
        Class<?> callResolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }

        /**
         * Expose {@code addToWhitelist} for the tests.
         */
        void addWhitelist(List<String> additionalAuthorizedClasses) {
            super.addToWhitelist(additionalAuthorizedClasses);
        }

        /**
         * Suppress the mandatory stream header – the tests use an empty stream.
         */
        @Override
        protected void readStreamHeader() throws IOException {
            // No‑op.
        }
    }

    /**
     * Simple POJO used in a whitelist test.
     */
//     static class Innocent implements Serializable {

        private static final long serialVersionUID = 1L;
    }

//     @BeforeEach
    void setupBeforeEach() {
        // an empty stream is sufficient – we never actually read from it in these tests
//         dummyInput = new ByteArrayInputStream(new byte[0]);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        if (stream != null) {
            stream.close();
        }
    }

//     private static Stream<Arguments> whitelistedResolutionProvider() {
//         // java.util.ArrayList added via addToWhitelist()
//         return Stream.of(Arguments.of("java.util.ArrayList", List.of("java.util.ArrayList"), ArrayList.class), Arguments.of("java.lang.String", Collections.emptyList(), String.class));
//     }

//     private static Stream<Arguments> nonWhitelistedRejectionProvider() {
//         // HashMap not added to whitelist
//         return Stream.of(Arguments.of("java.util.HashMap", Collections.emptyList()), Arguments.of("", Collections.emptyList()));
//     }

//     private static Stream<Arguments> multipleWhitelistProvider() {
//         List<String> whitelist = List.of("java.time.LocalDate", "java.time.LocalTime");
//         return Stream.of(Arguments.of("java.time.LocalDate", whitelist, LocalDate.class), Arguments.of("java.time.LocalTime", whitelist, LocalTime.class));
//     }

    /**
     * Adds additional class names to the whitelist. Duplicate entries are ignored.
     *
     * @param additionalAuthorizedClasses list of class names to be added; may be {@code null}
     */
    protected void addToWhitelist(List<String> additionalAuthorizedClasses) {
        if (additionalAuthorizedClasses != null) {
            whitelist.addAll(additionalAuthorizedClasses);
        }
    }

//     @Test
//     void resolveClass_WhitelistedClass_ShouldResolveSuccessfully() throws Exception {
//         String[] whitelist = new String[] { Innocent.class.getName() };
//         stream = new TestableHardenedObjectInputStream(dummyInput, whitelist);
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Innocent.class);
//         assertNotNull(osc, "ObjectStreamClass for Innocent should not be null");
//         Class<?> resolved = stream.callResolveClass(osc);
//         assertEquals(Innocent.class, resolved);
//     }

//     @Test
//     void resolveClass_NonWhitelistedClass_ShouldThrowInvalidClassException() throws Exception {
//         String[] whitelist = new String[0];
//         stream = new TestableHardenedObjectInputStream(dummyInput, whitelist);
//         ObjectStreamClass osc = ObjectStreamClass.lookup(LocalDate.class);
//         assertNotNull(osc, "ObjectStreamClass for LocalDate should not be null");
//         InvalidClassException thrown = assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc), "Expected resolveClass to reject non‑whitelisted class");
//         assertTrue(thrown.getMessage().contains(LocalDate.class.getName()));
//     }

//     @Test
//     void resolveClass_AutomaticallyAllowedJavaUtilClass_ShouldResolveSuccessfully() throws Exception {
//         String[] whitelist = new String[0];
//         stream = new TestableHardenedObjectInputStream(dummyInput, whitelist);
//         ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
//         assertNotNull(osc, "ObjectStreamClass for ArrayList should not be null");
//         Class<?> resolved = stream.callResolveClass(osc);
//         assertEquals(ArrayList.class, resolved);
//     }

//     @ParameterizedTest(name = "[{index}] resolveClass should accept whitelisted class ''{0}''")
//     @MethodSource("whitelistedResolutionProvider")
//     void resolveClass_WhitelistedClasses(String className, List<String> extraWhitelist, Class<?> expectedClass) throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         if (!extraWhitelist.isEmpty()) {
//             stream.addWhitelist(extraWhitelist);
//         }
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn(className);
//         Class<?> resolved = stream.callResolveClass(mockOsc);
//         assertEquals(expectedClass, resolved);
//     }

//     @ParameterizedTest(name = "[{index}] resolveClass should reject non‑whitelisted class ''{0}''")
//     @MethodSource("nonWhitelistedRejectionProvider")
//     void resolveClass_NonWhitelistedClasses(String className, List<String> extraWhitelist) throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         if (!extraWhitelist.isEmpty()) {
//             stream.addWhitelist(extraWhitelist);
//         }
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn(className);
//         InvalidClassException thrown = assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc), "Expected InvalidClassException for non‑whitelisted class");
//         assertTrue(thrown.getMessage().contains(className));
//     }

//     @Test
//     void resolveClass_NullObjectStreamClass_ShouldThrowNullPointerException() throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         assertThrows(NullPointerException.class, () -> stream.callResolveClass(null), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void resolveClass_CaseSensitiveWhitelistCheck() throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         stream.addWhitelist(List.of("java.util.ArrayList"));
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn("java.util.arraylist");
//         InvalidClassException thrown = assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc));
//         assertTrue(thrown.getMessage().contains("java.util.arraylist"));
//     }

//     @ParameterizedTest(name = "[{index}] resolveClass should accept class ''{0}'' when multiple entries are whitelisted")
//     @MethodSource("multipleWhitelistProvider")
//     void resolveClass_MultipleWhitelistEntries(String className, List<String> extraWhitelist, Class<?> expectedClass) throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         stream.addWhitelist(extraWhitelist);
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn(className);
//         Class<?> resolved = stream.callResolveClass(mockOsc);
//         assertEquals(expectedClass, resolved);
//     }

//     @Test
//     void resolveClass_WhitelistedButNonExistentClass_ShouldPropagateClassNotFoundException() throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         stream.addWhitelist(List.of("com.example.DoesNotExist"));
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn("com.example.DoesNotExist");
//         assertThrows(ClassNotFoundException.class, () -> stream.callResolveClass(mockOsc), "Expected ClassNotFoundException when whitelisted class cannot be loaded");
//     }

//     @Test
//     void resolveClass_DuplicateWhitelistAddition_ShouldResolveSuccessfully() throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         stream.addWhitelist(List.of("java.math.BigDecimal", "java.math.BigDecimal"));
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn("java.math.BigDecimal");
//         Class<?> resolved = stream.callResolveClass(mockOsc);
//         assertEquals(java.math.BigDecimal.class, resolved);
//     }

//     @Test
//     void resolveClass_ObjectStreamClassNameReturnsNull_ShouldThrowNullPointerException() throws Exception {
//         stream = new TestableHardenedObjectInputStream(dummyInput, new String[0]);
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> stream.callResolveClass(mockOsc), "Null class name should trigger NullPointerException");
//     }

    /**
     * Resolves a class during deserialization, enforcing the whitelist rules.
     *
     * @param desc the {@link ObjectStreamClass} descriptor
     * @return the resolved {@link Class}
     * @throws IOException               if an I/O error occurs
     * @throws ClassNotFoundException    if the class cannot be found (and is whitelisted)
     * @throws InvalidClassException    if the class is not authorized
     * @throws NullPointerException      if {@code desc} or its name is {@code null}
     */
    @Override
    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
        if (desc == null) {
            throw new NullPointerException("ObjectStreamClass cannot be null");
        }
        String className = desc.getName();
        if (className == null) {
            throw new NullPointerException("Class name cannot be null");
        }
        // 1. Automatically allowed packages / classes
        if (className.startsWith("java.lang.")) {
            return Class.forName(className);
        }
        if ("java.util.ArrayList".equals(className)) {
            return Class.forName(className);
        }
        // 2. Whitelisted classes (case‑sensitive match)
        if (whitelist.contains(className)) {
            return Class.forName(className);
        }
        // 3. Not authorized – throw the expected exception without attempting to load the class
        throw new InvalidClassException("Unauthorized deserialization attempt for class " + className);
    }
}