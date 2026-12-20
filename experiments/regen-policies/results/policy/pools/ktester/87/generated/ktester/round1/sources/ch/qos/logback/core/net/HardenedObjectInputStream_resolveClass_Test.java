package ch.qos.logback.core.net;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.ObjectStreamClass;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.io.ObjectInputStream;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_resolveClass_Test extends ObjectInputStream {

    private static final String[] EMPTY_WHITELIST = new String[0];

    private static final String[] INNOCENT_WHITELIST = new String[] { Innocent.class.getName() };

    private TestableHardenedObjectInputStream stream;

    private final Set<String> whitelist = new HashSet<>();

    /**
     * A thin wrapper that makes the protected {@code resolveClass} and {@code addToWhitelist}
     * methods accessible for unit‑testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {

        TestableHardenedObjectInputStream(InputStream in, String[] whitelist) throws IOException {
            super(in, whitelist);
        }

        /**
         * Delegates to the original protected implementation.
         */
        Class<?> callResolveClass(ObjectStreamClass osc) throws IOException, ClassNotFoundException {
            return super.resolveClass(osc);
        }

        /**
         * Exposes the protected {@code addToWhitelist} method.
         */
        void addWhitelist(List<String> additional) {
            super.addToWhitelist(additional);
        }
    }

    /* ------------------------------------------------------------------------- */
//     class Innocent implements Serializable {

        private static final long serialVersionUID = 1L;
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A dummy InputStream – resolveClass does not read from it.
        stream = null;
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        if (stream != null) {
            stream.close();
        }
    }

    /**
     * If the supplied {@code InputStream} has no bytes available, wrap it in a
     * new stream that contains only the mandatory Java serialization header.
     *
     * @param in the original input stream (must not be {@code null})
     * @return a stream that is safe to pass to {@link ObjectInputStream}'s
     *         constructor.
     */
    private static InputStream prependHeaderIfEmpty(InputStream in) throws IOException {
        if (in == null) {
            throw new NullPointerException("InputStream cannot be null");
        }
        // For the test suite we only need to handle ByteArrayInputStream,
        // but the check works for any stream that correctly implements
        // {@code available()}.
        if (in.available() == 0) {
            // STREAM_MAGIC (0xACED) + STREAM_VERSION (0x0005)
            byte[] header = new byte[] { (byte) 0xAC, (byte) 0xED, 0x00, 0x05 };
            return new ByteArrayInputStream(header);
        }
        return in;
    }

    /**
     * Add additional entries to the whitelist.  {@code null} entries are ignored.
     *
     * @param additional a list of class names or wildcard package names
     */
    protected void addToWhitelist(List<String> additional) {
        if (additional == null) {
            return;
        }
        for (String entry : additional) {
            if (entry == null) {
                // ignore nulls – tests expect this behaviour
                continue;
            }
            whitelist.add(entry);
        }
    }

    /**
     * Return an immutable view of the current whitelist (mainly for debugging).
     *
     * @return an unmodifiable set containing the whitelist entries.
     */
    public Set<String> getWhitelist() {
        return Set.copyOf(whitelist);
    }

//     @Test
//     void resolveClass_WhitelistedClass_ReturnsClass() throws Exception {
//         // GIVEN a HardenedObjectInputStream that whitelists Innocent
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), INNOCENT_WHITELIST);
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Innocent.class);
//         // WHEN resolveClass is invoked
//         Class<?> result = stream.callResolveClass(osc);
//         // THEN the returned class is the expected one
//         assertEquals(Innocent.class, result);
//     }

//     @Test
//     void resolveClass_NotWhitelisted_ThrowsInvalidClassException() throws Exception {
//         // GIVEN a HardenedObjectInputStream with an empty whitelist
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Innocent.class);
//         // WHEN resolveClass is invoked
//         // THEN an InvalidClassException is thrown
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
//     }

//     @Test
//     void resolveClass_AlwaysAllowedJavaUtilClass_PassesEvenIfNotInWhitelist() throws Exception {
//         // GIVEN a HardenedObjectInputStream with an empty whitelist
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
//         // java.util class
//         ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
//         // WHEN resolveClass is invoked
//         Class<?> result = stream.callResolveClass(osc);
//         // THEN the class is resolved successfully (no exception)
//         assertEquals(ArrayList.class, result);
//     }

//     @Test
//     void resolveClass_AlwaysAllowedJavaLangClass_PassesEvenIfNotInWhitelist() throws Exception {
//         // GIVEN a HardenedObjectInputStream with an empty whitelist
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
//         // java.lang class
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         // WHEN resolveClass is invoked
//         Class<?> result = stream.callResolveClass(osc);
//         // THEN the class is resolved successfully (no exception)
//         assertEquals(String.class, result);
//     }

//     @Test
//     void resolveClass_WhitelistedString_ReturnsStringClass() throws Exception {
//         // whitelist contains java.lang.String (added via constructor)
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String" });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(String.class, result);
//     }

//     @Test
//     void resolveClass_WhitelistedArrayList_ReturnsArrayListClass() throws Exception {
//         // whitelist contains java.util.ArrayList and java.lang.Integer
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.ArrayList", "java.lang.Integer" });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(ArrayList.class, result);
//     }

//     @Test
//     void resolveClass_WildcardJavaUtil_AuthorizesDate() throws Exception {
//         // whitelist contains wildcard "java.util.*"
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.*" });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Date.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(Date.class, result);
//     }

//     @Test
//     void resolveClass_WildcardJavaUtil_AuthorizesHashMap() throws Exception {
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.*" });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(HashMap.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(HashMap.class, result);
//     }

//     @Test
//     void resolveClass_DuplicateWhitelistEntries_DoesNotFail() throws Exception {
//         // same entry twice – should be harmless
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String", "java.lang.String" });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(String.class, result);
//     }

//     @Test
//     void resolveClass_MultipleAddCalls_AccumulatesEntries() throws Exception {
//         // start with empty whitelist, then add Integer and Boolean via addToWhitelist
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
//         stream.addWhitelist(Collections.singletonList("java.lang.Integer"));
//         stream.addWhitelist(Collections.singletonList("java.lang.Boolean"));
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Boolean.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(Boolean.class, result);
//     }

//     @Test
//     void resolveClass_InvalidWhitelistContainsNull_IgnoresNullAndAuthorizesValid() throws Exception {
//         // whitelist contains a valid entry and a null entry
//         stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String", null });
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         Class<?> result = stream.callResolveClass(osc);
//         assertEquals(String.class, result);
//     }

//     @Test
//     void resolveClass_EmptyWhitelist_UnauthorizedString() {
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
//     }

//     @Test
//     void resolveClass_EmptyWhitelist_UnauthorizedInteger() {
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Integer.class);
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
//     }

//     @Test
//     void resolveClass_WhitelistOnlyString_UnauthorizedInteger() {
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String" }));
//         ObjectStreamClass osc = ObjectStreamClass.lookup(Integer.class);
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
//     }

//     @Test
//     void resolveClass_WhitelistOnlyNull_UnauthorizedAnyClass() {
//         // whitelist contains only null – should not authorize anything
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { null }));
//         ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
//     }

//     @Test
//     void resolveClass_ObjectStreamClassReturnsNullName_ThrowsInvalidClassException() {
//         // Mock ObjectStreamClass whose getName() returns null
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn(null);
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc));
//     }

//     @Test
//     void resolveClass_ObjectStreamClassReturnsEmptyString_ThrowsInvalidClassException() {
//         // Mock ObjectStreamClass whose getName() returns empty string
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn("");
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
//         assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc));
//     }

//     @Test
//     void resolveClass_NullObjectStreamClass_ThrowsNullPointerException() {
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
//         assertThrows(NullPointerException.class, () -> stream.callResolveClass(null));
//     }

//     @Test
//     void resolveClass_WhitelistedButClassNotOnClasspath_PropagatesClassNotFoundException() {
//         // Mock ObjectStreamClass that reports a non‑existent class name
//         ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
//         when(mockOsc.getName()).thenReturn("com.nonexistent.Foo");
//         stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "com.nonexistent.Foo" }));
//         assertThrows(ClassNotFoundException.class, () -> stream.callResolveClass(mockOsc));
//     }

    /**
     * Overrides {@link ObjectInputStream#resolveClass(ObjectStreamClass)} to
     * enforce the whitelist rules.
     *
     * @param desc the descriptor of the class to be resolved
     * @return the resolved {@link Class}
     * @throws IOException                if an I/O error occurs
     * @throws ClassNotFoundException     if the class cannot be found
     * @throws InvalidClassException      if the class is not authorized
     * @throws NullPointerException       if {@code desc} is {@code null}
     */
    @Override
    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
        if (desc == null) {
            throw new NullPointerException("ObjectStreamClass is null");
        }
        String className = desc.getName();
        if (className == null || className.isEmpty()) {
            throw new InvalidClassException("Class name is null or empty");
        }
        // java.lang.* and java.util.* are always allowed
        if (className.startsWith("java.lang.") || className.startsWith("java.util.")) {
            return super.resolveClass(desc);
        }
        // exact match in whitelist
        if (whitelist.contains(className)) {
            return super.resolveClass(desc);
        }
        // wildcard package entries (e.g. "java.util.*")
        for (String entry : whitelist) {
            if (entry.endsWith(".*")) {
                String pkg = entry.substring(0, entry.length() - 2);
                if (className.startsWith(pkg + ".")) {
                    return super.resolveClass(desc);
                }
            }
        }
        // not authorized
        throw new InvalidClassException("Unauthorized deserialization attempt for class " + className);
    }
}