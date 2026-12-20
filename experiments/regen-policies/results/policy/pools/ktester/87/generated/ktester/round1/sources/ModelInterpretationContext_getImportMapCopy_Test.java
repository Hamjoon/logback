package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImportMapCopy_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a lightweight mock of Context – the real implementation is not required
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
        // Populate the internal import map via the public API for the default test scenario
        mic.addImport("stemA", "com.example.Foo");
        mic.addImport("stemB", "com.example.Bar");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the template tidy
        mic = null;
        mockContext = null;
    }

    @Test
    void getImportMapCopy_returnsExactCopyOfInternalMap() {
        Map<String, String> copy = mic.getImportMapCopy();
        // Verify content matches what was added in @BeforeEach
        assertEquals(2, copy.size(), "Copy should contain exactly two entries");
        assertEquals("com.example.Foo", copy.get("stemA"));
        assertEquals("com.example.Bar", copy.get("stemB"));
        // The returned map must be a different instance from the internal map
        assertNotSame(copy, mic.getImportMapCopy(), "Each call should produce a new map instance");
    }

    @Test
    void getImportMapCopy_isIndependentFromReturnedMap() {
        Map<String, String> copy = mic.getImportMapCopy();
        // Mutate the returned map
        copy.put("stemC", "com.example.Baz");
        // The internal importMap must remain unchanged
        Map<String, String> freshCopy = mic.getImportMapCopy();
        assertFalse(freshCopy.containsKey("stemC"), "Modifying the returned map must not affect the internal importMap");
        assertEquals(2, freshCopy.size(), "Internal importMap should still contain only the original entries");
    }

    @Test
    void getImportMapCopy_onEmptyImportMap_returnsEmptyMap() {
        // Create a fresh MIC with no imports
        ModelInterpretationContext emptyMic = new ModelInterpretationContext(mockContext);
        Map<String, String> emptyCopy = emptyMic.getImportMapCopy();
        assertNotNull(emptyCopy, "Returned map should never be null");
        assertTrue(emptyCopy.isEmpty(), "Returned map should be empty when no imports were added");
    }

    @Test
    void getImportMapCopy_afterAddingTwoSpecificImports_containsBothEntries() {
        // Use a fresh instance to avoid the default imports added in @BeforeEach
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        mic2.addImport("java.util.List", "java.util.ArrayList");
        mic2.addImport("org.example.Foo", "org.example.impl.FooImpl");
        Map<String, String> copy = mic2.getImportMapCopy();
        assertEquals(2, copy.size(), "Copy should contain exactly two entries");
        assertEquals("java.util.ArrayList", copy.get("java.util.List"));
        assertEquals("org.example.impl.FooImpl", copy.get("org.example.Foo"));
    }

    @Test
    void getImportMapCopy_modifyingInternalAfterCopyDoesNotAffectPreviousCopy() {
        // Obtain a snapshot of the current import map
        Map<String, String> firstCopy = mic.getImportMapCopy();
        // Add a new import directly to the context
        mic.addImport("stemC", "com.example.Baz");
        // The previously obtained copy must stay unchanged
        assertEquals(2, firstCopy.size(), "First copy should still contain only the original two entries");
        assertFalse(firstCopy.containsKey("stemC"), "First copy must not contain the newly added entry");
        // A fresh copy reflects the new state
        Map<String, String> secondCopy = mic.getImportMapCopy();
        assertEquals(3, secondCopy.size(), "Second copy should see the newly added import");
        assertEquals("com.example.Baz", secondCopy.get("stemC"));
    }

    @Test
    void getImportMapCopy_whenInternalImportMapIsNull_throwsNullPointerException() throws Exception {
        // Use reflection to set the private field 'importMap' to null
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, null);
        // The method should now throw NPE because it tries to copy a null map
        assertThrows(NullPointerException.class, mic::getImportMapCopy, "Calling getImportMapCopy() when importMap is null should throw NullPointerException");
    }
}
