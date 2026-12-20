package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Map;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import java.util.HashMap;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getCopyOfPropertyMap_Test {

    private Context mockContext;

    private ModelInterpretationContext mic;

    /**
     * The Logback {@link Context} associated with this interpreter.
     */
    private final Context context;

    /**
     * Helper that stores substitution properties.  It may be replaced in tests
     * via reflection, therefore it must never be assumed to be non‑null.
     */
//     VariableSubstitutionsHelper variableSubstitutionsHelper = new VariableSubstitutionsHelper();

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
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

    /**
     * Adds a substitution property that will later be available via
     * {@link #getCopyOfPropertyMap()}.
     *
     * @param key   the property name
     * @param value the property value
     */
    public void addSubstitutionProperty(String key, String value) {
        variableSubstitutionsHelper.addSubstitutionProperty(key, value);
    }

    /**
     * Returns a **new mutable copy** of the current substitution property map.
     *
     * <p>The method now guarantees:
     * <ul>
     *   <li>a {@link NullPointerException} is thrown if the helper is {@code null}</li>
     *   <li>a {@link NullPointerException} is thrown if the helper returns {@code null}</li>
     *   <li>the returned map is a fresh {@link HashMap} instance, never the original map</li>
     * </ul>
     *
     * @return a mutable copy of the substitution property map
     * @throws NullPointerException if the helper or the map returned by the helper is {@code null}
     */
    public Map<String, String> getCopyOfPropertyMap() {
        VariableSubstitutionsHelper helper = this.variableSubstitutionsHelper;
        if (helper == null) {
            throw new NullPointerException("VariableSubstitutionsHelper is null");
        }
        Map<String, String> originalMap = helper.getCopyOfPropertyMap();
        if (originalMap == null) {
            throw new NullPointerException("VariableSubstitutionsHelper returned null map");
        }
        return new HashMap<>(originalMap);
    }

    /**
     * Performs variable substitution on the supplied string using the stored helper.
     *
     * @param input the string to be processed
     * @return the substituted string
     */
    public String subst(String input) {
        return variableSubstitutionsHelper.subst(input);
    }

    @Test
    void shouldReturnEmptyMapWhenNoPropertiesAdded() {
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertNotNull(copy, "The returned map must never be null");
        assertTrue(copy.isEmpty(), "Map should be empty when no substitution properties are added");
    }

    @Test
    void shouldReturnCopyContainingAllAddedProperties() {
        mic.addSubstitutionProperty("key1", "value1");
        mic.addSubstitutionProperty("key2", "value2");
        Map<String, String> copy = mic.getCopyOfPropertyMap();
        assertEquals(2, copy.size(), "Map should contain exactly two entries");
        assertEquals("value1", copy.get("key1"));
        assertEquals("value2", copy.get("key2"));
    }

    @Test
    void shouldReturnIndependentCopy() {
        mic.addSubstitutionProperty("originalKey", "originalValue");
        Map<String, String> firstCopy = mic.getCopyOfPropertyMap();
        firstCopy.put("newKey", "newValue");
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        assertFalse(secondCopy.containsKey("newKey"), "Modifying the returned map must not affect the internal property map");
        assertEquals("originalValue", secondCopy.get("originalKey"));
        assertEquals(1, secondCopy.size(), "Only the originally added property should be present in the fresh copy");
    }

    @Test
    @DisplayName("Normal behavior – non‑empty property map")
    void normalNonEmptyPropertyMap() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
        Map<String, String> internalMap = new HashMap<>();
        internalMap.put("host", "localhost");
        internalMap.put("port", "8080");
        when(mockHelper.getCopyOfPropertyMap()).thenReturn(internalMap);
        injectHelper(mockHelper);
        Map<String, String> copy = mic.getCopyOfPropertyMap();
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
        Map<String, String> firstCopy = mic.getCopyOfPropertyMap();
        mutableMap.put("key3", "value3");
        mutableMap.put("key1", "newValue1");
        Map<String, String> secondCopy = mic.getCopyOfPropertyMap();
        assertEquals(2, firstCopy.size(), "First snapshot must retain original size");
        assertEquals("value1", firstCopy.get("key1"));
        assertEquals("value2", firstCopy.get("key2"));
        assertFalse(firstCopy.containsKey("key3"));
        assertEquals(3, secondCopy.size(), "Second snapshot must see the mutated map");
        assertEquals("newValue1", secondCopy.get("key1"));
        assertEquals("value3", secondCopy.get("key3"));
    }

    @Test
    @DisplayName("Multiple invocations return distinct map instances")
    void multipleInvocationsDistinctInstances() throws Exception {
        VariableSubstitutionsHelper mockHelper = mock(VariableSubstitutionsHelper.class);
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