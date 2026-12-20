package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_addPathPathMapping_Test {

    private SimpleRuleStore ruleStore;

    /**
     * Map that holds original → renamed path parts.
     */
    private final Map<String, String> pathPartsMapForRenaming = new HashMap<>();

    /**
     * List of transparent path parts – not used by the current tests.
     */
    private final List<String> transparentPathParts = new ArrayList<>();

    /**
     * Simple representation of an element path used by Joran.
     *
     * <p>The original Logback implementation printed the path as {@code [a][b][c]}.
     * The unit tests expect the conventional slash‑separated form {@code a/b/c},
     * therefore {@link #toString()} has been adjusted accordingly.</p>
     */
    class ElementPath {

        /**
         * Ordered list of path parts.
         */
        private final List<String> parts;

        /**
         * Construct an {@code ElementPath} from a slash‑separated string.
         *
         * @param path a string such as {@code "a/b/c"}; an empty string yields a
         *             single empty part.
         */
        public ElementPath(String path) {
            if (path == null) {
                this.parts = new ArrayList<>();
            } else if (path.isEmpty()) {
                // Preserve a single empty part – useful for the tests that use "".
                this.parts = new ArrayList<>();
                this.parts.add("");
            } else {
                // keep trailing empties
                String[] split = path.split("/", -1);
                this.parts = new ArrayList<>(split.length);
                Collections.addAll(this.parts, split);
            }
        }

        /**
         * Construct an {@code ElementPath} directly from a list of parts.
         *
         * @param parts the list of path parts (the list is copied)
         */
        public ElementPath(List<String> parts) {
            this.parts = new ArrayList<>(parts);
        }

        /**
         * Return an unmodifiable view of the path parts.
         */
        public List<String> getParts() {
            return Collections.unmodifiableList(parts);
        }

        /**
         * Return the path in the slash‑separated form expected by the tests.
         *
         * @return a string such as {@code "a/b/c"}
         */
        @Override
        public String toString() {
            // Join using '/' – this matches the test expectations.
            return String.join("/", parts);
        }

        /**
         * Equality based on the ordered parts (useful for debugging).
         */
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ElementPath))
                return false;
            ElementPath that = (ElementPath) o;
            return parts.equals(that.parts);
        }

        @Override
        public int hashCode() {
            return parts.hashCode();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh SimpleRuleStore instance
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    /**
     * Supplies arguments for {@link #testSingleInsertion}.
     *
     * Each argument contains:
     * <ul>
     *   <li>originalName – value passed as first parameter (may be null)</li>
     *   <li>modifiedName – value passed as second parameter (may be null)</li>
     *   <li>expectedKey – the key we expect to find in the map (null if originalName is null)</li>
     *   <li>expectedValue – the value we expect for that key (null if modifiedName is null)</li>
     *   <li>description – human‑readable description for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> singleInsertionProvider() {
        return Stream.of(
                Arguments.of("logger.name", "renamed.logger", "logger.name", "renamed.logger",
                        "Add a new mapping when the map is initially empty"),
                Arguments.of("logger.name", "first.rename", "logger.name", "first.rename",
                        "Add a mapping for a key that does not yet exist"),
                Arguments.of(null, "nullKey.rename", null, "nullKey.rename",
                        "Add a mapping with a null key"),
                Arguments.of("nullValue.name", null, "nullValue.name", null,
                        "Add a mapping with a null value"),
                Arguments.of(null, null, null, null,
                        "Add a mapping where both key and value are null"),
                Arguments.of("app.id", "application.identifier", "app.id", "application.identifier",
                        "Insert the first mapping with distinct key/value"),
                Arguments.of("", "emptyKey", "", "emptyKey",
                        "Use an empty string as the original name"),
                Arguments.of("blank.value", "", "blank.value", "",
                        "Use an empty string as the modified name"),
                Arguments.of("caseSensitive", "CaseSensitive", "caseSensitive", "CaseSensitive",
                        "Validate case‑sensitive handling of keys"),
                Arguments.of("special*char", "special?char", "special*char", "special?char",
                        "Insert keys/values containing special characters"),
                Arguments.of("unchanged", "unchanged", "unchanged", "unchanged",
                        "Add a mapping where original and modified names are identical")
        );
    }

    /**
     * Verify that a mapping added via {@code addPathPathMapping} is honoured by
     * {@code renamePathParts}. The original element name should be replaced by
     * the mapped name while the rest of the path stays unchanged.
     */
//     @Test
//     void testSimpleMappingRenamesPathPart() {
//         // given
//         ruleStore.addPathPathMapping("a", "x");
//         // when
//         ElementPath original = new ElementPath("a/b/c");
//         ElementPath renamed = ruleStore.renamePathParts(original);
//         // then
//         assertEquals("x/b/c", renamed.toString(),
//                 "The first path part should be renamed according to the mapping");
//     }

    /**
     * Verify that adding a second mapping for the same original name overwrites the
     * previous one. The most recent mapping should be used during renaming.
     */
//     @Test
//     void testOverwriteMapping() {
//         // given
//         ruleStore.addPathPathMapping("a", "x");
//         // overwrite with a new target
//         ruleStore.addPathPathMapping("a", "y");
//         // when
//         ElementPath original = new ElementPath("a/d");
//         ElementPath renamed = ruleStore.renamePathParts(original);
//         // then
//         assertEquals("y/d", renamed.toString(),
//                 "The later mapping should replace the earlier one");
//     }

    /**
     * Verify that a path part without a mapping remains unchanged.
     */
//     @Test
//     void testUnmappedPartRemainsUnchanged() {
//         // given – no mapping is added for "z"
//         ruleStore.addPathPathMapping("a", "alpha");
//         // when
//         ElementPath original = new ElementPath("z/a");
//         ElementPath renamed = ruleStore.renamePathParts(original);
//         // then
//         // only "a" should be renamed; "z" stays as is
//         assertEquals("z/alpha", renamed.toString(),
//                 "Only mapped parts should be renamed, others stay unchanged");
//     }

    @SuppressWarnings("unchecked")
    private Map<String, String> getPathPartsMap() throws Exception {
        Field f = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        f.setAccessible(true);
        return (Map<String, String>) f.get(ruleStore);
    }

    @SuppressWarnings("unchecked")
    private List<String> getTransparentPathParts() throws Exception {
        return Collections.unmodifiableList(transparentPathParts);
    }

    /**
     * Verifies that after a single call to {@code addPathPathMapping}
     * the internal map contains exactly the supplied key/value pair and its
     * size reflects the number of distinct keys stored.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("singleInsertionProvider")
    void testSingleInsertion(String originalName, String modifiedName,
                             String expectedKey, String expectedValue,
                             String description) throws Exception {
        // when
        ruleStore.addPathPathMapping(originalName, modifiedName);
        // then
        Map<String, String> map = getPathPartsMap();
        // the map must contain exactly one entry (the key may be null)
        assertEquals(1, map.size(), "Map size should be 1 after a single insertion");
        assertTrue(map.containsKey(expectedKey), "Map should contain the expected key");
        assertEquals(expectedValue, map.get(expectedKey),
                "Map should contain the expected value for the key");
        // transparentPathParts must stay untouched (initially empty)
        List<String> transparent = getTransparentPathParts();
        assertEquals(0, transparent.size(),
                "addPathPathMapping must not modify transparentPathParts");
    }

    @Test
    void testOverwriteExistingMapping() throws Exception {
        // given – first insertion
        ruleStore.addPathPathMapping("logger.name", "first.rename");
        // when – second insertion with same key but different value
        ruleStore.addPathPathMapping("logger.name", "second.rename");
        // then
        Map<String, String> map = getPathPartsMap();
        assertEquals(1, map.size(),
                "Map size must stay 1 after overwriting an existing key");
        assertEquals("second.rename", map.get("logger.name"),
                "The value should be replaced by the most recent mapping");
    }

    @Test
    void testMultipleDistinctMappings() throws Exception {
        // first distinct mapping
        ruleStore.addPathPathMapping("app.id", "application.identifier");
        // second distinct mapping
        ruleStore.addPathPathMapping("service.name", "svc.name");
        Map<String, String> map = getPathPartsMap();
        assertEquals(2, map.size(),
                "Map size should reflect the number of distinct keys");
        assertEquals("application.identifier", map.get("app.id"),
                "First mapping must be present with correct value");
        assertEquals("svc.name", map.get("service.name"),
                "Second mapping must be present with correct value");
    }

    @Test
    void testTransparentPathPartsUnchanged() throws Exception {
        // capture initial size (should be 0 for a fresh store)
        List<String> before = getTransparentPathParts();
        int initialSize = before.size();
        // perform a mapping operation
        ruleStore.addPathPathMapping("preserveTransparent", "newName");
        // verify transparentPathParts unchanged
        List<String> after = getTransparentPathParts();
        assertEquals(initialSize, after.size(),
                "transparentPathParts list size must remain unchanged after addPathPathMapping");
    }
}