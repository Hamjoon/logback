package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_renamePathParts_Test {

    private SimpleRuleStore simpleRuleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        simpleRuleStore = new SimpleRuleStore(new ContextBase());
        // SimpleRuleStore needs a Context; ContextBase is a concrete implementation.
        simpleRuleStore = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Utility method to extract the internal {@code partList} from an {@link ElementPath}
     * using reflection. The test class resides in the same package, but the field is
     * package‑private, so reflection is the safest way to access it without relying on
     * any public API (which does not exist).
     */
    @SuppressWarnings("unchecked")
    private List<String> getParts(ElementPath elementPath) {
        try {
            Field f = ElementPath.class.getDeclaredField("partList");
            f.setAccessible(true);
            return (List<String>) f.get(elementPath);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void renamePathParts_withoutAnyMapping_returnsOriginalPath() {
        // Given
        List<String> originalParts = List.of("alpha", "beta", "gamma");
        ElementPath originalPath = new ElementPath(originalParts);
        // When
        ElementPath renamedPath = simpleRuleStore.renamePathParts(originalPath);
        // Then
        assertEquals(originalParts, getParts(renamedPath), "When no mapping is defined, renamePathParts should return the same parts");
    }

    @Test
    void renamePathParts_withPartialMapping_renamesOnlyMappedParts() {
        // Given
        simpleRuleStore.addPathPathMapping("beta", "BETA");
        simpleRuleStore.addPathPathMapping("gamma", "GAMMA");
        List<String> originalParts = List.of("alpha", "beta", "gamma", "delta");
        ElementPath originalPath = new ElementPath(originalParts);
        // When
        ElementPath renamedPath = simpleRuleStore.renamePathParts(originalPath);
        // Then
        List<String> expected = List.of("alpha", "BETA", "GAMMA", "delta");
        assertEquals(expected, getParts(renamedPath), "Only the parts that have a mapping should be renamed");
    }

    @Test
    void renamePathParts_withFullMapping_renamesAllParts() {
        // Given
        simpleRuleStore.addPathPathMapping("a", "A");
        simpleRuleStore.addPathPathMapping("b", "B");
        simpleRuleStore.addPathPathMapping("c", "C");
        ElementPath originalPath = new ElementPath(List.of("a", "b", "c"));
        // When
        ElementPath renamedPath = simpleRuleStore.renamePathParts(originalPath);
        // Then
        List<String> expected = List.of("A", "B", "C");
        assertEquals(expected, getParts(renamedPath), "All parts should be renamed according to the map");
    }

    @Test
    void renamePathParts_doesNotModifyOriginalElementPath() {
        // Given
        simpleRuleStore.addPathPathMapping("x", "X");
        List<String> originalParts = new ArrayList<>(List.of("x", "y"));
        ElementPath originalPath = new ElementPath(originalParts);
        // When
        ElementPath renamedPath = simpleRuleStore.renamePathParts(originalPath);
        // Then
        // The original ElementPath must stay unchanged.
        assertEquals(List.of("x", "y"), getParts(originalPath), "Original ElementPath must not be altered by renamePathParts");
        // The returned ElementPath reflects the mapping.
        assertEquals(List.of("X", "y"), getParts(renamedPath));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_mappingPresentSinglePart() {
        // map "logger" → "log"
        simpleRuleStore.addPathPathMapping("logger", "log");
        ElementPath original = new ElementPath(List.of("logger"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("log"), getParts(renamed), "The single part should be renamed according to the map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_noMappingPartsUnchanged() {
        // No mappings are added.
        ElementPath original = new ElementPath(List.of("appender", "file"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("appender", "file"), getParts(renamed), "When the map is empty, parts must stay unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_multipleMappingsMixedPresence() {
        simpleRuleStore.addPathPathMapping("logger", "log");
        simpleRuleStore.addPathPathMapping("level", "severity");
        ElementPath original = new ElementPath(List.of("root", "logger", "level", "appender"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("root", "log", "severity", "appender"), getParts(renamed), "Only parts with a mapping should be renamed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_emptyPathList() {
        ElementPath original = new ElementPath(List.of());
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of(), getParts(renamed), "An empty original path must result in an empty renamed path");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_originalPathImmutability() {
        simpleRuleStore.addPathPathMapping("a", "x");
        List<String> originalParts = new ArrayList<>(List.of("a", "b"));
        ElementPath original = new ElementPath(originalParts);
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        // original must stay unchanged
        assertEquals(List.of("a", "b"), getParts(original), "Original ElementPath must not be altered");
        // renamed reflects the mapping
        assertEquals(List.of("x", "b"), getParts(renamed));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_mappingWithNullOrEmptyStrings() {
        // map empty string → empty string (no real change) and "nullPart" → "renamed"
        simpleRuleStore.addPathPathMapping("", "");
        simpleRuleStore.addPathPathMapping("nullPart", "renamed");
        ElementPath original = new ElementPath(List.of("", "nullPart"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("", "renamed"), getParts(renamed), "Empty and special string keys must be handled like any other key");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_multipleOccurrencesAllRenamed() {
        simpleRuleStore.addPathPathMapping("node", "n");
        ElementPath original = new ElementPath(List.of("node", "child", "node", "node"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("n", "child", "n", "n"), getParts(renamed), "Every occurrence of a mapped part must be renamed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_mappingToSameNameNoChange() {
        simpleRuleStore.addPathPathMapping("same", "same");
        ElementPath original = new ElementPath(List.of("same", "other"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("same", "other"), getParts(renamed), "Mapping a part to itself must leave the part unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_mapEntryWithNullValueResultsInNullPart() throws Exception {
        // Directly inject a null value into the map via reflection (addPathPathMapping may reject null)
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) mapField.get(simpleRuleStore);
        // key → null
        map.put("key", null);
        ElementPath original = new ElementPath(List.of("key", "other"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        List<String> result = getParts(renamed);
        assertNull(result.get(0), "The mapped part should become null in the result");
        assertEquals("other", result.get(1));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_specialCharactersRenamingWorks() {
        simpleRuleStore.addPathPathMapping("*", "wildcard");
        simpleRuleStore.addPathPathMapping(" ", "space");
        ElementPath original = new ElementPath(List.of("*", " ", "normal"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertEquals(List.of("wildcard", "space", "normal"), getParts(renamed), "Special‑character keys must be renamed correctly");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_nullOriginalElementPath_throwsNPE() {
        Executable call = () -> simpleRuleStore.renamePathParts(null);
        assertThrows(NullPointerException.class, call, "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_returnedInstanceDiffersFromOriginal() {
        ElementPath original = new ElementPath(List.of("a", "b"));
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        assertNotSame(original, renamed, "The method must return a new ElementPath instance, not the original");
        // Even when no mapping occurs, the content should be equal.
        assertEquals(getParts(original), getParts(renamed));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_largePathListAllRenamed() {
        simpleRuleStore.addPathPathMapping("x", "y");
        // 100 occurrences of "x"
        List<String> manyXs = Collections.nCopies(100, "x");
        ElementPath original = new ElementPath(manyXs);
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        List<String> expected = Collections.nCopies(100, "y");
        assertEquals(expected, getParts(renamed), "All 100 parts must be renamed from x → y");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void renamePathParts_nullPartListInElementPath_throwsNPE() throws Exception {
        // Create a normal ElementPath then force its internal list to null via reflection.
        ElementPath malformed = new ElementPath(List.of("any"));
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        // now partList == null
        f.set(malformed, null);
        Executable call = () -> simpleRuleStore.renamePathParts(malformed);
        assertThrows(NullPointerException.class, call, "A null partList inside ElementPath should cause NPE");
    }
}
