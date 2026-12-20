package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_renamePathParts_Test {

    private SimpleRuleStore ruleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    private static Stream<Arguments> provideRenamePathPartsMappingCases() {
        return Stream.of(// case 1 – no mapping
        Arguments.of(new ElementPath(Arrays.asList("alpha", "beta")), Collections.emptyMap(), Arrays.asList("alpha", "beta"), "When no renaming mappings are defined, each part should remain unchanged."), // case 2 – single entry
        Arguments.of(new ElementPath(Arrays.asList("alpha", "beta")), Collections.singletonMap("alpha", "ALPHA"), Arrays.asList("ALPHA", "beta"), "A single entry in the renaming map should replace only the matching part."), // case 3 – full mapping
        Arguments.of(new ElementPath(Arrays.asList("alpha", "beta")), Map.of("alpha", "ALPHA", "beta", "BETA"), Arrays.asList("ALPHA", "BETA"), "All parts have corresponding entries in the map; every part must be renamed."), // case 4 – empty path
        Arguments.of(new ElementPath(Collections.emptyList()), Collections.emptyMap(), Collections.emptyList(), "An empty ElementPath should result in an empty ElementPath after renaming."), // case 5 – partial mapping with extra map entry
        Arguments.of(new ElementPath(Arrays.asList("alpha", "beta", "gamma")), Map.of("beta", "BETA", "delta", "DELTA"), Arrays.asList("alpha", "BETA", "gamma"), "Only the parts present in the map are renamed; unrelated parts and extra map entries are ignored."));
    }

    @Test
    void renamePathParts_withoutMapping_returnsIdenticalPath() {
        // GIVEN
        List<String> parts = Arrays.asList("a", "b", "c");
        ElementPath original = new ElementPath(parts);
        // WHEN
        ElementPath renamed = ruleStore.renamePathParts(original);
        // THEN
        assertNotNull(renamed);
        assertEquals(parts, renamed.partList, "Path parts should be unchanged when no mapping is defined");
        // Ensure a new instance is returned
        assertNotSame(original, renamed, "Returned ElementPath should be a different instance");
    }

    @Test
    void renamePathParts_withPartialMapping_renamesOnlyMappedParts() {
        // GIVEN
        ruleStore.addPathPathMapping("b", "B_RENAMED");
        ruleStore.addPathPathMapping("c", "C_RENAMED");
        List<String> originalParts = Arrays.asList("a", "b", "c", "d");
        ElementPath original = new ElementPath(originalParts);
        // WHEN
        ElementPath renamed = ruleStore.renamePathParts(original);
        // THEN
        List<String> expected = Arrays.asList("a", "B_RENAMED", "C_RENAMED", "d");
        assertEquals(expected, renamed.partList, "Only mapped parts should be renamed");
        assertNotSame(original, renamed, "Returned ElementPath should be a different instance");
    }

    @Test
    void renamePathParts_withFullMapping_allPartsRenamed() {
        // GIVEN
        ruleStore.addPathPathMapping("x", "X1");
        ruleStore.addPathPathMapping("y", "Y1");
        ruleStore.addPathPathMapping("z", "Z1");
        ElementPath original = new ElementPath(Arrays.asList("x", "y", "z"));
        // WHEN
        ElementPath renamed = ruleStore.renamePathParts(original);
        // THEN
        List<String> expected = Arrays.asList("X1", "Y1", "Z1");
        assertEquals(expected, renamed.partList);
    }

    @Test
    void renamePathParts_withEmptyPath_returnsEmptyPath() {
        // GIVEN
        ElementPath empty = new ElementPath(Collections.emptyList());
        // WHEN
        ElementPath renamed = ruleStore.renamePathParts(empty);
        // THEN
        assertNotNull(renamed);
        assertTrue(renamed.partList.isEmpty(), "Renamed path of an empty original should also be empty");
    }

    @Test
    void renamePathParts_isIdempotent_whenCalledMultipleTimes() {
        // GIVEN
        ruleStore.addPathPathMapping("foo", "FOO");
        ElementPath original = new ElementPath(Arrays.asList("foo", "bar"));
        // WHEN
        ElementPath firstPass = ruleStore.renamePathParts(original);
        ElementPath secondPass = ruleStore.renamePathParts(firstPass);
        // THEN
        List<String> expected = Arrays.asList("FOO", "bar");
        assertEquals(expected, firstPass.partList);
        // Second pass should not change anything further
        assertEquals(expected, secondPass.partList);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideRenamePathPartsMappingCases")
    void renamePathParts_mappingScenarios(ElementPath original, java.util.Map<String, String> map, List<String> expected, String description) {
        // Arrange: inject the supplied map into the private field via reflection
        try {
            Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
            mapField.setAccessible(true);
            mapField.set(ruleStore, map);
        } catch (Exception e) {
            fail("Failed to set up pathPartsMapForRenaming via reflection", e);
        }
        // Act
        ElementPath result = ruleStore.renamePathParts(original);
        // Assert
        assertEquals(expected, result.partList, description);
    }

    @Test
    void renamePathParts_nullOriginal_throwsNullPointerException() {
        // GIVEN
        ElementPath nullPath = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ruleStore.renamePathParts(nullPath), "Calling renamePathParts with a null ElementPath must throw NPE");
    }

    @Test
    void renamePathParts_originalWithNullPartList_throwsNullPointerException() {
        // GIVEN: ElementPath constructed with a null internal list
        // disambiguated constructor
        ElementPath brokenPath = new ElementPath((List<String>) null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ruleStore.renamePathParts(brokenPath), "If the ElementPath's partList is null, renamePathParts should throw NPE");
    }

    @Test
    void renamePathParts_nullInternalMap_throwsNullPointerException() throws Exception {
        // GIVEN: force the internal map to be null via reflection
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        mapField.set(ruleStore, null);
        ElementPath somePath = new ElementPath(Arrays.asList("alpha"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ruleStore.renamePathParts(somePath), "If pathPartsMapForRenaming is null, renamePathParts should throw NPE");
    }
}
