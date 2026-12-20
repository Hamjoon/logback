package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImportMapCopy_Test {

    @Mock
    Context // Mockito will provide a mock Context instance
    mockContext;

    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ModelInterpretationContext for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the instance will be garbage‑collected
        mic = null;
    }

    @Test
    void getImportMapCopy_ReturnsEmptyMapWhenNoImportsAdded() {
        // Given: a newly created ModelInterpretationContext (no imports added)
        // When
        Map<String, String> copy = mic.getImportMapCopy();
        // Then
        assertNotNull(copy, "The returned map should never be null");
        assertTrue(copy.isEmpty(), "The map should be empty when no imports have been added");
    }

    @Test
    void getImportMapCopy_ReturnsCopyAndIsIndependentOfInternalMap() {
        // Given: add a couple of imports to the context
        mic.addImport("stemA", "com.example.ClassA");
        mic.addImport("stemB", "com.example.ClassB");
        // When: obtain a copy of the import map
        Map<String, String> copy = mic.getImportMapCopy();
        // Then: the copy should contain the same entries
        assertEquals(2, copy.size(), "Copy should contain exactly the added imports");
        assertEquals("com.example.ClassA", copy.get("stemA"));
        assertEquals("com.example.ClassB", copy.get("stemB"));
        // When: modify the returned copy
        copy.put("stemC", "com.example.ClassC");
        // Then: the internal import map must remain unchanged
        Map<String, String> secondCopy = mic.getImportMapCopy();
        assertFalse(secondCopy.containsKey("stemC"), "Modifying the returned map must not affect the internal import map");
        assertEquals(2, secondCopy.size(), "Internal import map size must stay the same after external modification");
    }

    @Test
    void getImportMapCopy_CopyContainsSameEntries_AsAddedViaAddImport() {
        // Group: Copy contains same entries
        // Add two specific imports
        mic.addImport("java.util.List", "java.util.ArrayList");
        mic.addImport("org.example.Foo", "org.example.impl.FooImpl");
        // When
        Map<String, String> copy = mic.getImportMapCopy();
        // Then
        assertEquals(2, copy.size(), "Copy should contain exactly two entries");
        assertEquals("java.util.ArrayList", copy.get("java.util.List"));
        assertEquals("org.example.impl.FooImpl", copy.get("org.example.Foo"));
    }

    @Test
    void getImportMapCopy_CopyIndependence_RemovingFromCopyDoesNotAffectInternalMap() {
        // Group: Copy independence
        // Add a single import
        mic.addImport("com.example.Service", "com.example.impl.ServiceImpl");
        // When: obtain a copy and remove the entry from the copy
        Map<String, String> copy = mic.getImportMapCopy();
        assertTrue(copy.containsKey("com.example.Service"), "Setup sanity check");
        copy.remove("com.example.Service");
        // Then: the internal map should still contain the original entry
        Map<String, String> secondCopy = mic.getImportMapCopy();
        assertTrue(secondCopy.containsKey("com.example.Service"), "Original importMap must still contain the entry after the copy is modified");
        assertEquals("com.example.impl.ServiceImpl", secondCopy.get("com.example.Service"));
    }

    @Test
    void getImportMapCopy_NullImportMap_ThrowsNullPointerException() throws Exception {
        // Group: Null importMap handling
        // Use reflection to force the private field 'importMap' to null
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        // simulate uninitialized state
        importMapField.set(mic, null);
        // When / Then
        assertThrows(NullPointerException.class, () -> mic.getImportMapCopy(), "When importMap is null, getImportMapCopy() should throw NullPointerException");
    }
}
