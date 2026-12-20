package ch.qos.logback.core.joran.spi;

import java.util.List;
import java.lang.reflect.Field;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_removeTransparentPathParts_Test {

    private SimpleRuleStore simpleRuleStore;

    /**
     * Parts that should be considered transparent and removed from a path.
     */
    final List<String> transparentPathParts = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh SimpleRuleStore
//         simpleRuleStore = new SimpleRuleStore();
    }

    /**
     * Helper that creates an {@link ElementPath} instance and injects the supplied
     * {@code partList} via reflection. This is required because {@code ElementPath}
     * does not expose a public setter for its internal list.
     *
     * @param partList the list to set (may be {@code null})
     * @return a new {@code ElementPath} whose {@code partList} field equals {@code partList}
     * @throws Exception if reflection fails
     */
    private ElementPath createElementPathWithPartList(List<String> partList) throws Exception {
        // Use the public constructor that accepts a string – the actual content is irrelevant,
        // because we will overwrite the internal list immediately.
        ElementPath ep = new ElementPath("");
        Field f = ElementPath.class.getDeclaredField("partList");
        f.setAccessible(true);
        f.set(ep, partList);
        return ep;
    }

    // -------------------------------------------------------------------------
    private static List<String> getPartList(ElementPath ep) {
        try {
            Field f = ElementPath.class.getDeclaredField("partList");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) f.get(ep);
            return list;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access ElementPath.partList", e);
        }
    }

    private static void setPartList(ElementPath ep, List<String> newList) {
        try {
            Field f = ElementPath.class.getDeclaredField("partList");
            f.setAccessible(true);
            f.set(ep, newList);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to set ElementPath.partList", e);
        }
    }

    @Test
    void removeTransparentPathParts_NoTransparentParts_ReturnsIdenticalPath() {
        // given
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = simpleRuleStore.removeTransparentPathParts(original);
        // then
        assertEquals(original.partList, cleaned.partList, "When no transparent parts are registered the path should stay unchanged");
    }

    @Test
    void removeTransparentPathParts_WithTransparentParts_RemovesMatchingPartsCaseInsensitive() {
        // given
        // exact case
        simpleRuleStore.addTransparentPathPart("b");
        // upper‑case, will be matched case‑insensitively
        simpleRuleStore.addTransparentPathPart("C");
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = simpleRuleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = Arrays.asList("a");
        assertEquals(expected, cleaned.partList, "Transparent parts should be removed irrespective of case");
    }

    @Test
    void removeTransparentPathParts_MultipleOccurrences_AllOccurrencesRemoved() {
        // given
        simpleRuleStore.addTransparentPathPart("x");
        ElementPath original = new ElementPath("x/a/x/b/X");
        // when
        ElementPath cleaned = simpleRuleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = Arrays.asList("a", "b");
        assertEquals(expected, cleaned.partList, "All occurrences of a transparent part must be removed");
    }

    /**
     * Verifies that {@code removeTransparentPathParts} throws {@link NullPointerException}
     * for the four edge‑cases described in the JSON test data:
     *
     * <ol>
     *   <li>the argument itself is {@code null}</li>
     *   <li>the {@code ElementPath} instance has a {@code null} {@code partList}</li>
     *   <li>the {@code partList} contains a {@code null} element</li>
     *   <li>the store's {@code transparentPathParts} list contains a {@code null} entry</li>
     * </ol>
     */
    @Test
    void testRemoveTransparentPathPartsExceptions() throws Exception {
        // -----------------------------------------------------------------
        // 1. originalElementPath == null
        // -----------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> simpleRuleStore.removeTransparentPathParts(null), "Calling removeTransparentPathParts with a null ElementPath should throw NullPointerException");
        // -----------------------------------------------------------------
        // 2. ElementPath with a null partList
        // -----------------------------------------------------------------
        ElementPath epWithNullList = createElementPathWithPartList(null);
        assertThrows(NullPointerException.class, () -> simpleRuleStore.removeTransparentPathParts(epWithNullList), "ElementPath whose internal partList is null should cause NullPointerException");
        // -----------------------------------------------------------------
        // 3. ElementPath whose partList contains a null element
        // -----------------------------------------------------------------
        ElementPath epWithNullElement = createElementPathWithPartList(new ArrayList<>(Arrays.asList("a", null, "b")));
        assertThrows(NullPointerException.class, () -> simpleRuleStore.removeTransparentPathParts(epWithNullElement), "A null entry inside partList must trigger NullPointerException");
        // -----------------------------------------------------------------
        // 4. SimpleRuleStore.transparentPathParts contains a null entry
        // -----------------------------------------------------------------
        // The store is in the same package, therefore we can manipulate the list directly.
        simpleRuleStore.transparentPathParts.add(null);
        ElementPath normalPath = new ElementPath("a/b");
        assertThrows(NullPointerException.class, () -> simpleRuleStore.removeTransparentPathParts(normalPath), "A null entry inside transparentPathParts should cause NullPointerException");
    }
}