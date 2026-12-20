package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_addImport_Test {

    @Mock
    Context mockContext;

    ModelInterpretationContext mic;

    protected Map<String, String> importMap;

    private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        mic = null;
    }

    public void addImport(String stem, String fqcn) {
        importMap.put(stem, fqcn);
    }

    public String getImport(String stem) {
        return importMap.get(stem);
    }

//     public Map<String, String> getImportMapCopy() {
//         return new HashMap<>(importMap);
//     }

    public void createAppenderBags() {
    }

    @Test
    @DisplayName("addImport stores a new stem‑to‑class mapping")
    void addImportStoresMapping() {
        // given
        String stem = "MyClass";
        String fqcn = "com.example.MyClass";
        // when
        mic.addImport(stem, fqcn);
        // then
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(1, copy.size());
        assertEquals(fqcn, copy.get(stem));
    }

    @Test
    @DisplayName("addImport overwrites existing mapping for the same stem")
    void addImportOverridesExisting() {
        // given
        String stem = "Util";
        String first = "org.first.Util";
        String second = "org.second.Util";
        mic.addImport(stem, first);
        assertEquals(first, mic.getImport(stem));
        // when
        mic.addImport(stem, second);
        // then
        assertEquals(second, mic.getImport(stem), "The second call should replace the previous mapping for the same stem");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(1, copy.size(), "Only one entry should exist after overwriting");
        assertEquals(second, copy.get(stem));
    }

    @Test
    @DisplayName("addImport accepts null stem (HashMap permits null keys)")
    void addImportAcceptsNullStem() {
        // given
        String stem = null;
        String fqcn = "com.example.NullStem";
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(fqcn, mic.getImport(stem), "Import map should store a mapping with a null key");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(fqcn, copy.get(null));
    }

    @Test
    @DisplayName("addImport accepts null fully qualified class name")
    void addImportAcceptsNullFqcn() {
        // given
        String stem = "NullClass";
        String fqcn = null;
        // when
        mic.addImport(stem, fqcn);
        // then
        assertNull(mic.getImport(stem), "The value associated with the stem should be null");
        Map<String, String> copy = mic.getImportMapCopy();
        assertNull(copy.get(stem), "The stored value for the stem should be null");
    }

    @Test
    void importMapInitiallyEmpty() {
        // when
        Map<String, String> copy = mic.getImportMapCopy();
        // then
        assertTrue(copy.isEmpty(), "Import map should be empty initially");
    }

    @Test
    @DisplayName("addImport stores multiple distinct entries sequentially")
    void addImportMultipleSequentialInserts() {
        // given three distinct stem‑fqcn pairs
        String stem1 = "stem1";
        String fqcn1 = "com.example.Class1";
        String stem2 = "stem2";
        String fqcn2 = "com.example.Class2";
        String stem3 = "stem3";
        String fqcn3 = "com.example.Class3";
        // when
        mic.addImport(stem1, fqcn1);
        mic.addImport(stem2, fqcn2);
        mic.addImport(stem3, fqcn3);
        // then
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(3, copy.size(), "Map size should be 3 after three distinct inserts");
        assertEquals(fqcn1, mic.getImport(stem1));
        assertEquals(fqcn2, mic.getImport(stem2));
        assertEquals(fqcn3, mic.getImport(stem3));
        assertEquals(fqcn1, copy.get(stem1));
        assertEquals(fqcn2, copy.get(stem2));
        assertEquals(fqcn3, copy.get(stem3));
    }

    @Test
    @DisplayName("addImport accepts an empty string as stem")
    void addImportEmptyStringStem() {
        // given
        String stem = "";
        String fqcn = "com.example.EmptyStemClass";
        // when
        mic.addImport(stem, fqcn);
        // then
        assertEquals(fqcn, mic.getImport(stem), "Empty string stem should be stored and retrievable");
        Map<String, String> copy = mic.getImportMapCopy();
        assertEquals(fqcn, copy.get(stem));
    }

    @Test
    @DisplayName("addImport throws NullPointerException when internal importMap is null")
    void addImportWhenImportMapIsNull() throws Exception {
        // given: force the protected field importMap to null via reflection
        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, null);
        // when / then
        assertThrows(NullPointerException.class, () -> mic.addImport("anyStem", "com.example.AnyClass"), "Calling addImport with a null internal importMap should throw NullPointerException");
    }
}