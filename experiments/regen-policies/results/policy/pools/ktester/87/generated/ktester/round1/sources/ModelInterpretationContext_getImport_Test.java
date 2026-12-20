package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.AbstractMap;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getImport_Test {

    private ModelInterpretationContext mic;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete ContextBase implementation provided by Logback
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    /* --------------------------------------------------------------
     *  Helper method to replace the internal importMap via reflection
     * -------------------------------------------------------------- */
    private void injectImportMap(Map<String, String> map) throws Exception {
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, map);
    }

    @Test
    void getImport_returnsNullWhenStemIsNull() {
        // Given
        String stem = null;
        // When
        String result = mic.getImport(stem);
        // Then
        Assertions.assertNull(result, "getImport should return null when the supplied stem is null");
    }

    @Test
    void getImport_returnsStemWhenNoImportMappingExists() {
        // Given
        String stem = "com.example.MyClass";
        // No import is added for this stem
        // When
        String result = mic.getImport(stem);
        // Then
        assertEquals(stem, result, "When there is no import mapping, getImport should return the original stem");
    }

    @Test
    void getImport_returnsMappedFqcnWhenImportExists() {
        // Given
        String stem = "MyClass";
        String fqcn = "com.example.MyClass";
        mic.addImport(stem, fqcn);
        // When
        String result = mic.getImport(stem);
        // Then
        Assertions.assertEquals(fqcn, result, "When an import mapping exists, getImport should return the fully qualified class name");
    }

    @Test
    void getImport_isCaseSensitive() {
        // Given
        String stem = "myclass";
        String fqcn = "com.example.MyClass";
        mic.addImport(stem, fqcn);
        // When
        // different case, no mapping
        String result = mic.getImport("MyClass");
        // Then
        Assertions.assertEquals("MyClass", result, "Import lookup should be case‑sensitive and return the original stem if case does not match");
    }

    @Test
    void getImport_emptyStemWithoutMapping_returnsEmptyString() {
        // Given
        String stem = "";
        // When
        String result = mic.getImport(stem);
        // Then
        Assertions.assertEquals("", result, "Empty string stem with no mapping should be returned unchanged");
    }

    @Test
    void getImport_emptyStemMappedToEmptyString_returnsMappedEmptyString() {
        // Given
        String stem = "";
        String fqcn = "";
        mic.addImport(stem, fqcn);
        // When
        String result = mic.getImport(stem);
        // Then
        Assertions.assertEquals("", result, "Empty string stem that is explicitly mapped to an empty string should return the mapped value");
    }

    @Test
    void getImport_stemMappedToNullValue_returnsOriginalStem() throws Exception {
        // Given: directly inject a null value into the importMap
        String stem = "keyWithNullValue";
        // Access the protected importMap field via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) importMapField.get(mic);
        // Ensure the map is instantiated (addImport lazily creates it)
        if (map == null) {
            // trigger lazy creation by adding a dummy entry
            mic.addImport("dummy", "dummy.FQCN");
            map = (Map<String, String>) importMapField.get(mic);
        }
        // explicit null value
        map.put(stem, null);
        // When
        String result = mic.getImport(stem);
        // Then
        Assertions.assertEquals(stem, result, "Stem present with a null value should be treated as 'not found' and return the original stem");
    }

    @Test
    void getImport_importMapIsNull_throwsNullPointerException() throws Exception {
        // Given: set the internal importMap to null via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, null);
        // When / Then
        Assertions.assertThrows(NullPointerException.class, () -> mic.getImport("anyStem"), "When importMap is null, getImport should throw NullPointerException");
    }

    @Test
    void getImport_importMapThrowsIllegalStateException_propagatesException() throws Exception {
        // Given: custom map whose get() always throws IllegalStateException
        Map<String, String> throwingMap = new HashMap<String, String>() {

            @Override
            public String get(Object key) {
                throw new IllegalStateException("forced for test");
            }
        };
        injectImportMap(throwingMap);
        // When / Then
        Assertions.assertThrows(IllegalStateException.class, () -> mic.getImport("anyStem"), "IllegalStateException thrown by importMap.get should be propagated");
    }

    @Test
    void getImport_importMapThrowsNullPointerExceptionForSpecificKey_propagatesException() throws Exception {
        // Given: custom map that throws NPE only for the key "triggerNPE"
        Map<String, String> customMap = new HashMap<String, String>() {

            @Override
            public String get(Object key) {
                if ("triggerNPE".equals(key)) {
                    throw new NullPointerException("forced NPE for key");
                }
                return super.get(key);
            }
        };
        injectImportMap(customMap);
        // When / Then
        Assertions.assertThrows(NullPointerException.class, () -> mic.getImport("triggerNPE"), "NullPointerException thrown by importMap.get for the specific key should be propagated");
    }

    @Test
    void getImport_importMapThrowsUnsupportedOperationException_propagatesException() throws Exception {
        // Given: map whose get() throws UnsupportedOperationException
        Map<String, String> unsupportedMap = new AbstractMap<String, String>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String get(Object key) {
                throw new UnsupportedOperationException("forced for test");
            }
        };
        injectImportMap(unsupportedMap);
        // When / Then
        Assertions.assertThrows(UnsupportedOperationException.class, () -> mic.getImport("anyStem"), "UnsupportedOperationException thrown by importMap.get should be propagated");
    }
}
