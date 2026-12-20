package ch.qos.logback.core.joran.spi;

import java.util.Map;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addPathPathMapping_Test {

    private SimpleRuleStore simpleRuleStore;

    /**
     * Map used by {@link #renamePathParts(ElementPath)}.
     */
//     private final Map<String, String> pathPartsMapForRenaming = new HashMap<>();

//     private final Context context = new ContextBase();

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
//         simpleRuleStore = new SimpleRuleStore(new ContextBase());
    }

    // --------------------------------------------------------------------
    private static Stream<Arguments> simpleMappings() {
        return Stream.of(Arguments.of("a", "x"), Arguments.of("b", "y"), Arguments.of("", ""), Arguments.of("   spaced   ", "   trimmed   "));
    }

    /**
     * Register a mapping that will be used by {@link #renamePathParts(ElementPath)}.
     *
     * @param originalName the name before renaming; must not be {@code null}
     * @param modifiedName the name after renaming; must not be {@code null}
     * @throws NullPointerException if either argument is {@code null}
     */
    public void addPathPathMapping(String originalName, String modifiedName) {
        if (originalName == null) {
            throw new NullPointerException("originalName is null");
        }
        if (modifiedName == null) {
            throw new NullPointerException("modifiedName is null");
        }
        // later calls overwrite earlier ones – the semantics required by the tests
        pathPartsMapForRenaming.put(originalName, modifiedName);
    }

    /**
     * Rename the individual parts of the supplied {@link ElementPath} according to
     * the mappings previously registered via {@link #addPathPathMapping(String, String)}.
     *
     * @param original the original path
     * @return a new {@link ElementPath} whose parts have been renamed where a
     *         mapping exists; parts without a mapping are left unchanged.
     */
//     public ElementPath renamePathParts(ElementPath original) {
//         List<String> originalParts = original.getParts();
//         List<String> renamedParts = new ArrayList<>(originalParts.size());
//         for (String part : originalParts) {
//             String mapped = pathPartsMapForRenaming.get(part);
//             renamedParts.add(mapped != null ? mapped : part);
//         }
//         String rebuilt = String.join("/", renamedParts);
//         return new ElementPath(rebuilt);
//     }

    // easier).
    Map<String, String> getPathPartsMapForRenaming() {
        return pathPartsMapForRenaming;
    }

    @Test
    void addsMappingAndRenamesSinglePart() {
        // given
        simpleRuleStore.addPathPathMapping("foo", "bar");
        // when
        ElementPath original = new ElementPath("foo/baz");
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        // then
        assertEquals("bar/baz", renamed.toString(), "The first part should be renamed according to the mapping");
    }

    @Test
    void addsMultipleMappingsAndRenamesAllMatchingParts() {
        // given
        simpleRuleStore.addPathPathMapping("a", "x");
        simpleRuleStore.addPathPathMapping("b", "y");
        // when
        ElementPath original = new ElementPath("a/b/c");
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        // then
        assertEquals("x/y/c", renamed.toString(), "All mapped parts should be renamed, unmapped parts stay unchanged");
    }

    @Test
    void laterMappingOverridesEarlierOne() {
        // given
        simpleRuleStore.addPathPathMapping("a", "x");
        // override
        simpleRuleStore.addPathPathMapping("a", "z");
        // when
        ElementPath original = new ElementPath("a/b");
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        // then
        assertEquals("z/b", renamed.toString(), "The later mapping should replace the earlier one");
    }

    @Test
    void unmappedPartsRemainUnchanged() {
        // given
        simpleRuleStore.addPathPathMapping("a", "x");
        // when
        ElementPath original = new ElementPath("b/c");
        ElementPath renamed = simpleRuleStore.renamePathParts(original);
        // then
        assertEquals("b/c", renamed.toString(), "Path parts without a mapping must stay the same");
    }

    @Test
    void addPathPathMappingRejectsNullOriginalName() {
        // when / then
        assertThrows(NullPointerException.class, () -> simpleRuleStore.addPathPathMapping(null, "something"));
    }

    @Test
    void addPathPathMappingRejectsNullModifiedName() {
        // when / then
        assertThrows(NullPointerException.class, () -> simpleRuleStore.addPathPathMapping("something", null));
    }

    /**
     * Helper that returns the private {@code pathPartsMapForRenaming}
     * field via reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<String, String> getPathPartsMap() throws Exception {
        Field field = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        field.setAccessible(true);
        return (Map<String, String>) field.get(simpleRuleStore);
    }

    @Test
    void addNormalMapping_isStoredInMap() throws Exception {
        simpleRuleStore.addPathPathMapping("logger.name", "logger.id");
        Map<String, String> map = getPathPartsMap();
        assertEquals("logger.id", map.get("logger.name"));
    }

    @Test
    void addMappingOverridesExistingValue() throws Exception {
        simpleRuleStore.addPathPathMapping("logger.name", "logger.id");
        simpleRuleStore.addPathPathMapping("logger.name", "logger.uuid");
        Map<String, String> map = getPathPartsMap();
        assertEquals("logger.uuid", map.get("logger.name"));
    }

    @Test
    void allowNullOriginalName() throws Exception {
        simpleRuleStore.addPathPathMapping(null, "nullKey");
        Map<String, String> map = getPathPartsMap();
        assertTrue(map.containsKey(null));
        assertEquals("nullKey", map.get(null));
    }

    @Test
    void allowNullModifiedName() throws Exception {
        simpleRuleStore.addPathPathMapping("nullValue", null);
        Map<String, String> map = getPathPartsMap();
        assertTrue(map.containsKey("nullValue"));
        assertNull(map.get("nullValue"));
    }

    @Test
    void allowBothNullNames() throws Exception {
        simpleRuleStore.addPathPathMapping(null, null);
        Map<String, String> map = getPathPartsMap();
        assertTrue(map.containsKey(null));
        assertNull(map.get(null));
    }

    @Test
    void emptyStringMapping() throws Exception {
        simpleRuleStore.addPathPathMapping("", "");
        Map<String, String> map = getPathPartsMap();
        assertEquals("", map.get(""));
    }

    @Test
    void emptyOriginalNonEmptyModified() throws Exception {
        simpleRuleStore.addPathPathMapping("", "nonEmpty");
        Map<String, String> map = getPathPartsMap();
        assertEquals("nonEmpty", map.get(""));
    }

    @Test
    void nonEmptyOriginalEmptyModified() throws Exception {
        simpleRuleStore.addPathPathMapping("nonEmpty", "");
        Map<String, String> map = getPathPartsMap();
        assertEquals("", map.get("nonEmpty"));
    }

    @Test
    void whitespacePreserved() throws Exception {
        simpleRuleStore.addPathPathMapping("   spaced   ", "   trimmed   ");
        Map<String, String> map = getPathPartsMap();
        assertEquals("   trimmed   ", map.get("   spaced   "));
    }

    @Test
    void specialCharactersPreserved() throws Exception {
        simpleRuleStore.addPathPathMapping("path/part*?", "renamed!@#");
        Map<String, String> map = getPathPartsMap();
        assertEquals("renamed!@#", map.get("path/part*?"));
    }

    @Test
    void duplicateKeyFirstInsertion() throws Exception {
        simpleRuleStore.addPathPathMapping("duplicateKey", "firstValue");
        Map<String, String> map = getPathPartsMap();
        assertEquals("firstValue", map.get("duplicateKey"));
    }

    @Test
    void duplicateKeySameValueNoChange() throws Exception {
        simpleRuleStore.addPathPathMapping("duplicateKey", "firstValue");
        Map<String, String> before = getPathPartsMap();
        int sizeBefore = before.size();
        simpleRuleStore.addPathPathMapping("duplicateKey", "firstValue");
        Map<String, String> after = getPathPartsMap();
        int sizeAfter = after.size();
        assertEquals(sizeBefore, sizeAfter, "Map size should stay the same when the same value is put again");
        assertEquals("firstValue", after.get("duplicateKey"));
    }

    @Test
    void duplicateKeyOverwriteDifferentValue() throws Exception {
        simpleRuleStore.addPathPathMapping("duplicateKey", "firstValue");
        simpleRuleStore.addPathPathMapping("duplicateKey", "secondValue");
        Map<String, String> map = getPathPartsMap();
        assertEquals("secondValue", map.get("duplicateKey"));
    }

    @Test
    void caseSensitivity() throws Exception {
        simpleRuleStore.addPathPathMapping("CaseSensitive", "value1");
        simpleRuleStore.addPathPathMapping("casesensitive", "value2");
        Map<String, String> map = getPathPartsMap();
        assertEquals("value1", map.get("CaseSensitive"));
        assertEquals("value2", map.get("casesensitive"));
        assertNotEquals(map.get("CaseSensitive"), map.get("casesensitive"));
    }

    @Test
    void nullKeyOverwriteExisting() throws Exception {
        simpleRuleStore.addPathPathMapping(null, "nullKey");
        simpleRuleStore.addPathPathMapping(null, "nullKeyExisting");
        Map<String, String> map = getPathPartsMap();
        assertEquals("nullKeyExisting", map.get(null));
    }

    @Test
    void veryLongStringsAreStored() throws Exception {
        String longKey = "k".repeat(2000);
        String longValue = "v".repeat(2000);
        simpleRuleStore.addPathPathMapping(longKey, longValue);
        Map<String, String> map = getPathPartsMap();
        assertEquals(longValue, map.get(longKey));
    }

    @Test
    void thirdOverwriteKeepsLatestValue() throws Exception {
        simpleRuleStore.addPathPathMapping("duplicateKey", "firstValue");
        simpleRuleStore.addPathPathMapping("duplicateKey", "secondValue");
        simpleRuleStore.addPathPathMapping("duplicateKey", "thirdValue");
        Map<String, String> map = getPathPartsMap();
        assertEquals("thirdValue", map.get("duplicateKey"));
    }

    @Test
    void leadingSpaceInModifiedValueIsPreserved() throws Exception {
        simpleRuleStore.addPathPathMapping("keyWithSpaces", " valueWithLeadingSpace");
        Map<String, String> map = getPathPartsMap();
        assertEquals(" valueWithLeadingSpace", map.get("keyWithSpaces"));
    }

    @Test
    void tabCharactersArePreserved() throws Exception {
        simpleRuleStore.addPathPathMapping("keyWithTabs\t", "\tvalueWithTabs");
        Map<String, String> map = getPathPartsMap();
        assertEquals("\tvalueWithTabs", map.get("keyWithTabs\t"));
    }

    @Test
    void alphanumericNamesAreHandled() throws Exception {
        simpleRuleStore.addPathPathMapping("numeric123", "456numeric");
        Map<String, String> map = getPathPartsMap();
        assertEquals("456numeric", map.get("numeric123"));
    }

    @Test
    void unicodeCharactersAreStoredCorrectly() throws Exception {
        simpleRuleStore.addPathPathMapping("unicode-ß-Δ", "unicode-Ω-π");
        Map<String, String> map = getPathPartsMap();
        assertEquals("unicode-Ω-π", map.get("unicode-ß-Δ"));
    }

    @Test
    void multipleDistinctMappingsAreAllPresent() throws Exception {
        simpleRuleStore.addPathPathMapping("key1", "value1");
        simpleRuleStore.addPathPathMapping("key2", "value2");
        simpleRuleStore.addPathPathMapping("key3", "value3");
        Map<String, String> map = getPathPartsMap();
        assertEquals(3, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
        assertEquals("value3", map.get("key3"));
    }

    @ParameterizedTest
    @MethodSource("simpleMappings")
    void parameterizedMappingIsStored(String original, String modified) throws Exception {
        simpleRuleStore.addPathPathMapping(original, modified);
        Map<String, String> map = getPathPartsMap();
        assertEquals(modified, map.get(original));
    }

//     @Override
//     public void addRule(String pattern, Rule rule) {
//         // No‑op for this simplified version.
//     }

//     @Override
//     public Rule getRule(String elementPath) {
//         return null;
//     }

//     @Override
//     public void clear() {
//         // Clear any stored rules and mappings.
//         pathPartsMapForRenaming.clear();
//     }
}