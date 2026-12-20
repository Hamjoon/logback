package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added import
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class ElementPath_duplicate_Test {

    private ElementPath original;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise an ElementPath with a known state before each test
        original = new ElementPath();
        original.push("root");
        original.push("child");
        original.push("leaf");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC, not strictly required
        original = null;
    }

    /* --------------------------------------------------------------------- */
    private static Stream<ElementPath> emptyPathProvider() {
        return Stream.of(new ElementPath());
    }

    @Test
    void duplicate_ShouldReturnEqualPathWithDifferentInstance() {
        // given – original is prepared in @BeforeEach
        // when
        ElementPath duplicate = original.duplicate();
        // then
        assertNotNull(duplicate, "duplicate() must not return null");
        assertNotSame(original, duplicate, "duplicate() must return a new instance");
        assertEquals(original, duplicate, "duplicate() must be equal to the original");
        assertEquals(original.getCopyOfPartList(), duplicate.getCopyOfPartList(), "The internal part lists must contain the same elements");
    }

    @Test
    void duplicate_ModifyingOriginalDoesNotAffectDuplicate() {
        // given
        ElementPath duplicate = original.duplicate();
        // when – mutate the original
        // remove "leaf"
        original.pop();
        // add a different element
        original.push("newLeaf");
        // then
        List<String> originalParts = original.getCopyOfPartList();
        List<String> duplicateParts = duplicate.getCopyOfPartList();
        assertNotEquals(originalParts, duplicateParts, "Changes to the original must not be reflected in the duplicate");
        // Ensure duplicate still holds the initial state
        assertEquals(List.of("root", "child", "leaf"), duplicateParts, "Duplicate should retain the state at the time of duplication");
    }

    @Test
    void duplicate_ModifyingDuplicateDoesNotAffectOriginal() {
        // given
        ElementPath duplicate = original.duplicate();
        // when – mutate the duplicate
        // remove "leaf"
        duplicate.pop();
        // add a different element
        duplicate.push("otherLeaf");
        // then
        List<String> originalParts = original.getCopyOfPartList();
        List<String> duplicateParts = duplicate.getCopyOfPartList();
        assertNotEquals(originalParts, duplicateParts, "Changes to the duplicate must not be reflected in the original");
        // Ensure original still holds the initial state
        assertEquals(List.of("root", "child", "leaf"), originalParts, "Original should retain the state at the time of duplication");
    }

    /**
     * duplicate() with empty partList
     */
    @Test
    void duplicate_EmptyPartList_ReturnsNewEmptyInstance() {
        // given – an ElementPath that has never been modified
        // partList is empty
        ElementPath empty = new ElementPath();
        // when
        ElementPath dup = empty.duplicate();
        // then
        assertNotNull(dup);
        assertNotSame(empty, dup, "Duplicate must be a different instance");
        assertEquals(0, dup.size(), "Duplicate's partList must be empty");
        assertEquals(empty.getCopyOfPartList(), dup.getCopyOfPartList(), "Both lists should be empty and equal");
    }

    /**
     * duplicate() with non‑empty partList – basic copy
     */
    @Test
    void duplicate_NonEmptyPartList_BasicCopy() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("a");
        ep.push("b");
        ep.push("c");
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertNotSame(ep, dup);
        assertEquals(List.of("a", "b", "c"), dup.getCopyOfPartList(), "Duplicate must contain the same elements in the same order");
    }

    /**
     * duplicate() with non‑empty partList – original mutation does not affect duplicate
     */
    @Test
    void duplicate_NonEmptyPartList_ModifyOriginalAfterDup_NoEffectOnDuplicate() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("a");
        ep.push("b");
        ep.push("c");
        ElementPath dup = ep.duplicate();
        // when
        // modify original after duplication
        ep.push("d");
        // then
        assertEquals(List.of("a", "b", "c"), dup.getCopyOfPartList(), "Duplicate must remain unchanged after original is mutated");
    }

    /**
     * duplicate() with non‑empty partList – duplicate mutation does not affect original
     */
    @Test
    void duplicate_NonEmptyPartList_ModifyDuplicateAfterDup_NoEffectOnOriginal() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("a");
        ep.push("b");
        ep.push("c");
        ElementPath dup = ep.duplicate();
        // when
        // remove "c" from duplicate
        dup.pop();
        // then
        assertEquals(List.of("a", "b", "c"), ep.getCopyOfPartList(), "Original must remain unchanged after duplicate is mutated");
    }

    /**
     * duplicate() with null element in partList
     */
    @Test
    void duplicate_WithNullElement_PreservesNullAndOrder() {
        // given
        ElementPath ep = new ElementPath();
        ep.push(null);
        ep.push("x");
        // when
        ElementPath dup = ep.duplicate();
        // then
        // use Arrays.asList because List.of does not permit null elements
        assertEquals(Arrays.asList(null, "x"), dup.getCopyOfPartList(), "Duplicate must preserve null entries and order");
    }

    @Test
    void duplicate_WithNullElement_ModifyOriginal_DoesNotAffectDuplicate() {
        // given
        ElementPath ep = new ElementPath();
        ep.push(null);
        ep.push("x");
        ElementPath dup = ep.duplicate();
        // when
        // remove "x"
        ep.pop();
        // original now contains only null
        // then
        // use Arrays.asList for the expected list containing a null
        assertEquals(Arrays.asList(null, "x"), dup.getCopyOfPartList(), "Duplicate must still contain the null entry after original changes");
    }

    /**
     * duplicate() after pop operations
     */
    @Test
    void duplicate_AfterPop_ListsAreIndependent() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("x");
        ep.push("y");
        ep.push("z");
        // remove "z", leaving ["x","y"]
        ep.pop();
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertEquals(List.of("x", "y"), ep.getCopyOfPartList(), "Original should contain ['x','y'] after pop");
        assertEquals(List.of("x", "y"), dup.getCopyOfPartList(), "Duplicate should contain the same two elements");
        assertNotSame(ep, dup, "Instances must be different");
        // further independence check
        dup.push("extra");
        assertEquals(List.of("x", "y"), ep.getCopyOfPartList(), "Original must stay unchanged after duplicate is mutated");
    }

    /**
     * duplicate() with duplicate entries
     */
    @Test
    void duplicate_WithDuplicateEntries_PreservesAllOccurrences() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("a");
        ep.push("a");
        ep.push("b");
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertEquals(List.of("a", "a", "b"), dup.getCopyOfPartList(), "Duplicate must preserve duplicate entries and order");
    }

    @Test
    void duplicate_WithDuplicateEntries_ModifyDuplicate_DoesNotAffectOriginal() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("a");
        ep.push("a");
        ep.push("b");
        ElementPath dup = ep.duplicate();
        // when
        // removes "b"
        dup.pop();
        // removes second "a"
        dup.pop();
        // then
        assertEquals(List.of("a", "a", "b"), ep.getCopyOfPartList(), "Original must retain both 'a' entries after duplicate is changed");
        assertEquals(List.of("a"), dup.getCopyOfPartList(), "Duplicate reflects the removals");
    }

    /**
     * duplicate() with large list (boundary size)
     */
    @Test
    void duplicate_LargeList_SizeAndOrderPreserved() {
        // given
        ElementPath ep = new ElementPath();
        int size = 1000;
        for (int i = 0; i < size; i++) {
            ep.push("elem" + i);
        }
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertEquals(size, dup.size(), "Duplicate must have the same size as original");
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            expected.add("elem" + i);
        }
        assertEquals(expected, dup.getCopyOfPartList(), "Duplicate must preserve order of all elements");
        // ensure independence
        dup.pop();
        assertEquals(size, ep.size(), "Original size must remain unchanged after duplicate is mutated");
    }

    /**
     * duplicate() with special characters and whitespace
     */
    @Test
    void duplicate_SpecialCharactersAndWhitespace_PreservedExactly() {
        // given
        ElementPath ep = new ElementPath();
        ep.push("");
        ep.push(" ");
        ep.push("\t");
        ep.push("\n");
        ep.push("αβγ");
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertEquals(List.of("", " ", "\t", "\n", "αβγ"), dup.getCopyOfPartList(), "Duplicate must preserve special characters and whitespace exactly");
    }

    /**
     * duplicate() shallow copy verification (reference equality)
     */
    @Test
    void duplicate_ShallowCopy_StringReferencesAreIdentical() {
        // given
        ElementPath ep = new ElementPath();
        // ensure a distinct object
        String distinctString = new String("test");
        ep.push(distinctString);
        // when
        ElementPath dup = ep.duplicate();
        // then
        assertSame(distinctString, dup.get(0), "duplicate() should perform a shallow copy – the String reference must be identical");
    }
}
