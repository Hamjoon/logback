package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getCopyOfPropertyMap_Test {

    private Context mockContext;

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – the real Context is not required for the
        // getCopyOfPropertyMap() behaviour.
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance fields to help GC; not strictly required.
        mic = null;
        mockContext = null;
    }

    /**
     * Injects the supplied {@code VariableSubstitutionsHelper} mock into the
     * {@code mic} instance via reflection.
     */
    private void injectHelper(VariableSubstitutionsHelper helper) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        f.setAccessible(true);
        f.set(mic, helper);
    }

    @Test
    void shouldReturnEmptyMapWhenNoPropertiesAdded() {
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull(copy, "The returned map must never be null");
        assertTrue(copy.isEmpty(), "Map should be empty when no substitution properties are added");
    }

    @Test
    void shouldReturnCopyContainingAllAddedProperties() {
        // Arrange – add a couple of substitution properties
        mic.addSubstitutionProperty("key1", "value1");
        mic.addSubstitutionProperty("key2", "value2");
        // Act
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Assert – map reflects the added properties
        assertEquals(2, copy.size(), "Map should contain exactly two entries");
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
    }

    @Test
    void shouldReturnIndependentCopy() {
        // Arrange
        mic.addSubstitutionProperty("originalKey", "originalValue");
        Map<String, String> firstCopy = mic.getCopyOfPropertyMap();
        // Modify the returned copy
        firstCopy.put("newKey", "newValue");
        // Act – obtain a fresh copy from the MIC
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        // Assert – the internal state has not been affected by the modification
        assertFalse(secondCopy.containsKey("newKey"), "Modifying the returned map must not affect the internal property map");
        assertEquals("originalValue", secondCopy.get("originalKey"));
        assertEquals(1, secondCopy.size(), "Only the originally added property should be present in the fresh copy");
    }

    @Test
    @DisplayName("Normal behavior – non‑empty property map")
    void normalNonEmptyPropertyMap() throws Exception {
        // Arrange
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        Map<String, String> internalMap = new HashMap<>();
        internalMap.put("host", "localhost");
        internalMap.put("port", "8080");
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(internalMap);
        injectHelper(mockHelper);
        // Act
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        // Assert – same contents but different instance
        assertEquals(2, copy.size(), "Returned map must contain two entries");
        assertEquals("localhost", copy.get("host"));
        assertEquals("8080", copy.get("port"));
        assertNotSame(internalMap, copy, "Returned map must be a copy, not the original instance");
    }

    @Test
    @DisplayName("Normal behavior – empty property map")
    void normalEmptyPropertyMap() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        Map<String, String> emptyMap = Collections.emptyMap();
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(emptyMap);
        injectHelper(mockHelper);
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull(copy, "Returned map must never be null");
        assertTrue(copy.isEmpty(), "Returned map should be empty");
        assertNotSame(emptyMap, copy, "Even when helper returns an immutable empty map, a new map instance must be returned");
    }

    @Test
    @DisplayName("Edge case – helper is null")
    void helperIsNull() throws Exception {
        // Explicitly set the helper field to null
        injectHelper(null);
        assertThrows(NullPointerException.class, () -> mic.getCopyOfPropertyMap(), "Calling getCopyOfPropertyMap() with a null helper must throw NPE");
    }

    @Test
    @DisplayName("Edge case – helper returns null map")
    void helperReturnsNullMap() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(null);
        injectHelper(mockHelper);
        assertThrows(NullPointerException.class, () -> mic.getCopyOfPropertyMap(), "If the helper returns null, the method should propagate NPE");
    }

    @Test
    @DisplayName("Snapshot consistency after internal map mutation")
    void snapshotConsistencyAfterMutation() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        Map<String, String> mutableMap = new HashMap<>();
        mutableMap.put("key1", "value1");
        mutableMap.put("key2", "value2");
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(mutableMap);
        injectHelper(mockHelper);
        // First snapshot
        Map<String, String> firstCopy = mic.getCopyOfPropertyMap();
        // Mutate the helper's internal map
        mutableMap.put("key3", "value3");
        mutableMap.put("key1", "newValue1");
        // Second snapshot (should reflect mutation)
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        // The first copy must stay unchanged
        assertEquals(2, firstCopy.size(), "First snapshot must retain original size");
        assertEquals("value1", firstCopy.get("key1"));
        assertEquals("value2", firstCopy.get("key2"));
        assertFalse(firstCopy.containsKey("key3"));
        // The second copy reflects the mutation
        assertEquals(3, secondCopy.size(), "Second snapshot must see the mutated map");
        assertEquals("newValue1", secondCopy.get("key1"));
        assertEquals("value3", secondCopy.get("key3"));
    }

    @Test
    @DisplayName("Multiple invocations return distinct map instances")
    void multipleInvocationsDistinctInstances() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        // Return a fresh map on each call
        when(mockHelper.getCopyOfPropertyMap()).thenAnswer(invocation -> {
            Map<String, String> map = new HashMap<>();
            map.put("a", "1");
            return map;
        });
        injectHelper(mockHelper);
        Map<String, String> first = mic.getCopyOfPropertyMap();
        Map<String, String> second = mic.getCopyOfPropertyMap();
        assertEquals(1, first.size());
        assertEquals("1", first.get("a"));
        assertEquals(1, second.size());
        assertEquals("1", second.get("a"));
        assertNotSame(first, second, "Two invocations must return different map instances");
    }

    @Test
    @DisplayName("Helper throws unchecked exception")
    void helperThrowsUncheckedException() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getCopyOfPropertyMap()).thenThrow(new IllegalStateException("boom"));
        injectHelper(mockHelper);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mic.getCopyOfPropertyMap(), "Unchecked exceptions must propagate unchanged");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    @DisplayName("Helper returns immutable empty map")
    void helperReturnsImmutableEmptyMap() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        Map<String, String> immutableEmpty = Collections.emptyMap();
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(immutableEmpty);
        injectHelper(mockHelper);
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertTrue(copy.isEmpty(), "Returned map must be empty");
        assertNotSame(immutableEmpty, copy, "Returned map must be a new mutable instance");
    }

    @Test
    @DisplayName("Helper throws IllegalArgumentException")
    void helperThrowsIllegalArgumentException() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getCopyOfPropertyMap()).thenThrow(new IllegalArgumentException("bad arg"));
        injectHelper(mockHelper);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mic.getCopyOfPropertyMap(), "IllegalArgumentException must propagate unchanged");
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    @DisplayName("Helper throws AssertionError")
    void helperThrowsAssertionError() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        when(mockHelper.getCopyOfPropertyMap()).thenThrow(new AssertionError("assertion failed"));
        injectHelper(mockHelper);
        AssertionError err = assertThrows(AssertionError.class, () -> mic.getCopyOfPropertyMap(), "Errors must propagate without being caught");
        assertEquals("assertion failed", err.getMessage());
    }
}
