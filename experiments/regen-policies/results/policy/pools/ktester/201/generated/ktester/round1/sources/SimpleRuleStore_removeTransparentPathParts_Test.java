package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_removeTransparentPathParts_Test {

    private SimpleRuleStore ruleStore;

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required but keeps the pattern consistent.
        ruleStore = null;
    }

    /**
     * Creates an {@link ElementPath} instance whose internal {@code partList}
     * field is set to the supplied list (which may contain {@code null} values
     * or even be {@code null} itself). This is required for the negative test
     * cases that cannot be built via the public API.
     */
    private static ElementPath createElementPathWithParts(List<String> parts) {
        try {
            Class<?> clazz = ElementPath.class;
            // Assume a no‑arg constructor exists (it does in Logback sources).
            var ctor = clazz.getDeclaredConstructor();
            ctor.setAccessible(true);
            ElementPath ep = (ElementPath) ctor.newInstance();
            Field partListField = clazz.getDeclaredField("partList");
            partListField.setAccessible(true);
            partListField.set(ep, parts);
            return ep;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create ElementPath via reflection", e);
        }
    }

    /**
     * Inserts a {@code null} entry into the {@code transparentPathParts} list of
     * the {@link SimpleRuleStore} instance. Used to provoke the NPE described in
     * the test matrix.
     */
    private static void injectNullTransparentPathPart(SimpleRuleStore store) {
        try {
            Field f = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) f.get(store);
            list.add(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject null transparent path part", e);
        }
    }

    /**
     * Provides arguments for the normal (non‑exceptional) test groups.
     * Each argument contains:
     *   - a description (used only for readability in the test name)
     *   - a list of transparent parts to configure
     *   - the original {@link ElementPath}
     *   - the expected {@link ElementPath} after removal
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// no transparent parts configured
        Arguments.of("noTransparentParts", Collections.emptyList(), // placeholder, will be replaced below
        new ElementPath("alpha/beta/gamma".replace('/', '/')), new ElementPath("alpha/beta/gamma".replace('/', '/'))), // empty original path
        Arguments.of("emptyOriginalPath", Collections.emptyList(), new ElementPath(""), new ElementPath("")), // single transparent part present
        Arguments.of("singleTransparentPart", List.of("beta"), new ElementPath("alpha/beta/gamma"), new ElementPath("alpha/gamma")), // transparent part not present
        Arguments.of("transparentPartAbsent", List.of("delta"), new ElementPath("alpha/beta/gamma"), new ElementPath("alpha/beta/gamma")), // multiple transparent parts, some present
        Arguments.of("multipleTransparentSomePresent", List.of("alpha", "gamma"), new ElementPath("alpha/beta/gamma"), new ElementPath("beta")), // all parts transparent
        Arguments.of("allTransparent", List.of("alpha", "beta", "gamma"), new ElementPath("alpha/beta/gamma"), new ElementPath("")), // duplicate transparent entries
        Arguments.of("duplicateTransparentEntries", List.of("beta", "beta"), new ElementPath("alpha/beta/gamma"), new ElementPath("alpha/gamma")), // case‑insensitive matching
        Arguments.of("caseInsensitive", List.of("BeTa"), new ElementPath("alpha/beta/gamma"), new ElementPath("alpha/gamma")), // repeated transparent part in original path
        Arguments.of("repeatedTransparentInOriginal", List.of("beta"), new ElementPath("beta/alpha/beta/gamma"), new ElementPath("alpha/gamma")));
    }

    @Test
    void whenNoTransparentParts_thenPathIsUnchanged() {
        // given
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        assertEquals(original.partList, cleaned.partList, "Path should be unchanged when no transparent parts are defined");
    }

    @Test
    void transparentPartIsRemoved_caseInsensitive() {
        // given
        // configure transparent part in upper case
        ruleStore.addTransparentPathPart("B");
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = Arrays.asList("a", "c");
        assertEquals(expected, cleaned.partList, "Transparent part should be removed regardless of case");
    }

    @Test
    void multipleTransparentPartsAreRemovedOnlyThoseMatching() {
        // given
        ruleStore.addTransparentPathPart("b");
        // not present in the path
        ruleStore.addTransparentPathPart("X");
        ElementPath original = new ElementPath("a/b/c/d");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = Arrays.asList("a", "c", "d");
        assertEquals(expected, cleaned.partList, "Only the configured transparent parts should be removed");
    }

    @Test
    void originalElementPathIsNotModified() {
        // given
        ruleStore.addTransparentPathPart("b");
        ElementPath original = new ElementPath("a/b/c");
        // snapshot before call
        List<String> originalCopy = List.copyOf(original.partList);
        // when
        ruleStore.removeTransparentPathParts(original);
        // then
        assertEquals(originalCopy, original.partList, "The original ElementPath instance must remain unchanged");
    }

    @Test
    void transparentPartAtStartAndEndAreRemoved() {
        // given
        ruleStore.addTransparentPathPart("a");
        ruleStore.addTransparentPathPart("c");
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = List.of("b");
        assertEquals(expected, cleaned.partList, "Transparent parts at the beginning and end of the path should be removed");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void removeTransparentPathParts_normalScenarios(String description, List<String> transparentParts, ElementPath original, ElementPath expected) {
        // Configure transparent parts
        transparentParts.forEach(ruleStore::addTransparentPathPart);
        // Execute
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // Verify that the resulting part list matches the expectation
        assertEquals(expected.partList, cleaned.partList, () -> "Failed in scenario '" + description + "'");
    }

    @Test
    void removeTransparentPathParts_nullOriginalElementPath_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ruleStore.removeTransparentPathParts(null), "Passing a null ElementPath should result in NPE");
    }

    @Test
    void removeTransparentPathParts_originalWithNullPartList_throwsNPE() {
        // Build an ElementPath whose internal partList is null
        ElementPath malformed = createElementPathWithParts(null);
        assertThrows(NullPointerException.class, () -> ruleStore.removeTransparentPathParts(malformed), "ElementPath with null partList should cause NPE");
    }

    @Test
    void removeTransparentPathParts_transparentPathPartsContainsNull_throwsNPE() {
        // Configure a normal transparent part and then inject a null entry
        ruleStore.addTransparentPathPart("alpha");
        injectNullTransparentPathPart(ruleStore);
        ElementPath original = new ElementPath("alpha/beta");
        assertThrows(NullPointerException.class, () -> ruleStore.removeTransparentPathParts(original), "TransparentPathParts containing null should cause NPE");
    }

    @Test
    void removeTransparentPathParts_originalContainsNullPart_throwsNPE() {
        // Original path list contains a null element
        List<String> partsWithNull = new ArrayList<>(List.of("alpha", null, "beta"));
        ElementPath original = createElementPathWithParts(partsWithNull);
        // No transparent parts needed for this case
        assertThrows(NullPointerException.class, () -> ruleStore.removeTransparentPathParts(original), "Original ElementPath containing null part should cause NPE");
    }
}
