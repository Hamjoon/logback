package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HardenedObjectInputStream_resolveClass_Test {

    private static final String[] EMPTY_WHITELIST = new String[0];

    private static final String[] INNOCENT_WHITELIST = new String[] { Innocent.class.getName() };

    private TestableHardenedObjectInputStream stream;

    /**
     * A thin wrapper that makes the protected {@code resolveClass} and {@code addToWhitelist}
     *  methods accessible for unit‑testing.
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
    class Innocent implements Serializable {

        private static final long serialVersionUID = 1L;
    }

    @BeforeEach
    void setupBeforeEach() {
        // A dummy InputStream – resolveClass does not read from it.
        InputStream dummy = new ByteArrayInputStream(new byte[0]);
        // The concrete instance will be created inside each test method
        // because the whitelist differs per test.
        stream = null;
        // because the whitelist differs per test.
        stream = null;
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (stream != null) {
            stream.close();
        }
        if (stream != null) {
            stream.close();
        }
    }

    @Test
    void resolveClass_WhitelistedClass_ReturnsClass() throws Exception {
        // GIVEN a HardenedObjectInputStream that whitelists Innocent
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), INNOCENT_WHITELIST);
        ObjectStreamClass osc = ObjectStreamClass.lookup(Innocent.class);
        // WHEN resolveClass is invoked
        Class<?> result = stream.callResolveClass(osc);
        // THEN the returned class is the expected one
        assertEquals(Innocent.class, result);
    }

    @Test
    void resolveClass_NotWhitelisted_ThrowsInvalidClassException() throws Exception {
        // GIVEN a HardenedObjectInputStream with an empty whitelist
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
        ObjectStreamClass osc = ObjectStreamClass.lookup(Innocent.class);
        // WHEN resolveClass is invoked
        // THEN an InvalidClassException is thrown
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
    }

    @Test
    void resolveClass_AlwaysAllowedJavaUtilClass_PassesEvenIfNotInWhitelist() throws Exception {
        // GIVEN a HardenedObjectInputStream with an empty whitelist
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
        // java.util class
        ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
        // WHEN resolveClass is invoked
        Class<?> result = stream.callResolveClass(osc);
        // THEN the class is resolved successfully (no exception)
        assertEquals(ArrayList.class, result);
    }

    @Test
    void resolveClass_AlwaysAllowedJavaLangClass_PassesEvenIfNotInWhitelist() throws Exception {
        // GIVEN a HardenedObjectInputStream with an empty whitelist
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
        // java.lang class
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        // WHEN resolveClass is invoked
        Class<?> result = stream.callResolveClass(osc);
        // THEN the class is resolved successfully (no exception)
        assertEquals(String.class, result);
    }

    @Test
    void resolveClass_WhitelistedString_ReturnsStringClass() throws Exception {
        // whitelist contains java.lang.String (added via constructor)
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String" });
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(String.class, result);
    }

    @Test
    void resolveClass_WhitelistedArrayList_ReturnsArrayListClass() throws Exception {
        // whitelist contains java.util.ArrayList and java.lang.Integer
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.ArrayList", "java.lang.Integer" });
        ObjectStreamClass osc = ObjectStreamClass.lookup(ArrayList.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(ArrayList.class, result);
    }

    @Test
    void resolveClass_WildcardJavaUtil_AuthorizesDate() throws Exception {
        // whitelist contains wildcard "java.util.*"
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.*" });
        ObjectStreamClass osc = ObjectStreamClass.lookup(Date.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(Date.class, result);
    }

    @Test
    void resolveClass_WildcardJavaUtil_AuthorizesHashMap() throws Exception {
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.util.*" });
        ObjectStreamClass osc = ObjectStreamClass.lookup(HashMap.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(HashMap.class, result);
    }

    @Test
    void resolveClass_DuplicateWhitelistEntries_DoesNotFail() throws Exception {
        // same entry twice – should be harmless
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String", "java.lang.String" });
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(String.class, result);
    }

    @Test
    void resolveClass_MultipleAddCalls_AccumulatesEntries() throws Exception {
        // start with empty whitelist, then add Integer and Boolean via addToWhitelist
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST);
        stream.addWhitelist(Collections.singletonList("java.lang.Integer"));
        stream.addWhitelist(Collections.singletonList("java.lang.Boolean"));
        ObjectStreamClass osc = ObjectStreamClass.lookup(Boolean.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(Boolean.class, result);
    }

    @Test
    void resolveClass_InvalidWhitelistContainsNull_IgnoresNullAndAuthorizesValid() throws Exception {
        // whitelist contains a valid entry and a null entry
        stream = new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String", null });
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        Class<?> result = stream.callResolveClass(osc);
        assertEquals(String.class, result);
    }

    @Test
    void resolveClass_EmptyWhitelist_UnauthorizedString() {
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
    }

    @Test
    void resolveClass_EmptyWhitelist_UnauthorizedInteger() {
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
        ObjectStreamClass osc = ObjectStreamClass.lookup(Integer.class);
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
    }

    @Test
    void resolveClass_WhitelistOnlyString_UnauthorizedInteger() {
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "java.lang.String" }));
        ObjectStreamClass osc = ObjectStreamClass.lookup(Integer.class);
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
    }

    @Test
    void resolveClass_WhitelistOnlyNull_UnauthorizedAnyClass() {
        // whitelist contains only null – should not authorize anything
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { null }));
        ObjectStreamClass osc = ObjectStreamClass.lookup(String.class);
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(osc));
    }

    @Test
    void resolveClass_ObjectStreamClassReturnsNullName_ThrowsInvalidClassException() {
        // Mock ObjectStreamClass whose getName() returns null
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn(null);
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc));
    }

    @Test
    void resolveClass_ObjectStreamClassReturnsEmptyString_ThrowsInvalidClassException() {
        // Mock ObjectStreamClass whose getName() returns empty string
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn("");
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
        assertThrows(InvalidClassException.class, () -> stream.callResolveClass(mockOsc));
    }

    @Test
    void resolveClass_NullObjectStreamClass_ThrowsNullPointerException() {
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), EMPTY_WHITELIST));
        assertThrows(NullPointerException.class, () -> stream.callResolveClass(null));
    }

    @Test
    void resolveClass_WhitelistedButClassNotOnClasspath_PropagatesClassNotFoundException() {
        // Mock ObjectStreamClass that reports a non‑existent class name
        ObjectStreamClass mockOsc = mock(ObjectStreamClass.class);
        when(mockOsc.getName()).thenReturn("com.nonexistent.Foo");
        stream = assertDoesNotThrow(() -> new TestableHardenedObjectInputStream(new ByteArrayInputStream(new byte[0]), new String[] { "com.nonexistent.Foo" }));
        assertThrows(ClassNotFoundException.class, () -> stream.callResolveClass(mockOsc));
    }
}
