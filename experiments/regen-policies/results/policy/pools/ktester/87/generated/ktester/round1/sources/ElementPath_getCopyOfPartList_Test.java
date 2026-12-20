package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementPath_getCopyOfPartList_Test {

    // -----------------------------------------------------------------------
    private static Stream<Arguments> emptyPathProvider() {
        return Stream.of(Arguments.of(new ElementPath()));
    }

    private static Stream<Arguments> populatedPathProvider() {
        return Stream.of(Arguments.of(List.of("root", "child", "leaf")), Arguments.of(List.of("a", "a", "b")));
    }

    @Test
    void getCopyOfPartList_returnsIndependentCopy() {
        // given
        ElementPath path = new ElementPath();
        path.push("first");
        path.push("second");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(2, copy.size(), "Copy should contain two elements");
        assertEquals("first", copy.get(0));
        assertEquals("second", copy.get(1));
        // modify the copy and verify the original is unchanged
        copy.add("third");
        assertEquals(2, path.getCopyOfPartList().size(), "Modifying the returned list must not affect the internal list");
    }

    @Test
    void getCopyOfPartList_reflectsListConstructor() {
        // given
        List<String> initial = new ArrayList<>(Arrays.asList("alpha", "beta"));
        ElementPath path = new ElementPath(initial);
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertEquals(initial, copy, "Copy should be equal to the list supplied to the constructor");
        // ensure independence
        copy.remove("alpha");
        assertEquals(2, path.getCopyOfPartList().size(), "Changes to the copy must not affect the original ElementPath");
    }

    @Test
    void getCopyOfPartList_reflectsStringConstructor() {
        // given
        ElementPath path = new ElementPath("one/two/three");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        List<String> expected = Arrays.asList("one", "two", "three");
        assertEquals(expected, copy, "Copy should contain the parts parsed from the constructor string");
    }

    @Test
    void getCopyOfPartList_handlesNullStringConstructor() {
        // given
        ElementPath path = new ElementPath((String) null);
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertTrue(copy.isEmpty(), "Copy should be empty when the ElementPath is created with a null string");
    }

    @Test
    void getCopyOfPartList_returnsNewInstanceOnEachCall() {
        // given
        ElementPath path = new ElementPath();
        path.push("x");
        // when
        List<String> firstCopy = path.getCopyOfPartList();
        List<String> secondCopy = path.getCopyOfPartList();
        // then
        assertNotSame(firstCopy, secondCopy, "Each invocation must return a new List instance");
        assertEquals(firstCopy, secondCopy, "Both copies should contain the same elements");
    }

    /**
     * Group: ElementPath.getCopyOfPartList - empty path **
     */
    @Test
    void emptyPath_returnsEmptyList() {
        // given: a freshly created ElementPath with no pushes
        ElementPath path = new ElementPath();
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        assertTrue(copy.isEmpty(), "When a newly constructed ElementPath has no parts, getCopyOfPartList() should return an empty list.");
    }

    @Test
    void emptyPath_copyIsIndependentFromOriginal() {
        // given
        ElementPath path = new ElementPath();
        // when
        List<String> copy = path.getCopyOfPartList();
        // mutate the copy
        copy.add("newElement");
        // then
        assertTrue(path.getCopyOfPartList().isEmpty(), "Modifying the returned copy must not affect the internal partList of the ElementPath.");
    }

    /**
     * Group: ElementPath.getCopyOfPartList - populated path **
     */
    @Test
    void populatedPath_returnsElementsInInsertionOrder() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        path.push("leaf");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        List<String> expected = Arrays.asList("root", "child", "leaf");
        assertEquals(expected, copy, "After pushing three strings onto the path, getCopyOfPartList() should return a list containing those strings in the same order.");
    }

    @Test
    void populatedPath_copyIsSnapshotWhenModified() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        path.push("leaf");
        // when
        List<String> copy = path.getCopyOfPartList();
        // remove "root" from the copy
        copy.remove(0);
        // then
        List<String> internal = path.getCopyOfPartList();
        List<String> expectedInternal = Arrays.asList("root", "child", "leaf");
        assertEquals(expectedInternal, internal, "Removing an element from the returned copy must not affect the internal partList of the ElementPath.");
    }

    @Test
    void populatedPath_copyDoesNotReflectLaterPushes() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        path.push("child");
        path.push("leaf");
        // obtain a snapshot
        List<String> snapshot = path.getCopyOfPartList();
        // mutate the original after snapshot
        path.push("newNode");
        // then
        List<String> expectedSnapshot = Arrays.asList("root", "child", "leaf");
        assertEquals(expectedSnapshot, snapshot, "A previously obtained copy must not reflect new elements pushed onto the original ElementPath, confirming snapshot semantics.");
    }

    @Test
    void populatedPath_preservesDuplicatesAndOrder() {
        // given
        ElementPath path = new ElementPath();
        path.push("root");
        // duplicate
        path.push("root");
        path.push("child");
        path.push("leaf");
        // when
        List<String> copy = path.getCopyOfPartList();
        // then
        List<String> expected = Arrays.asList("root", "root", "child", "leaf");
        assertEquals(expected, copy, "Push duplicate strings onto the path and verify that the copy preserves duplicates and order exactly as in the internal list.");
    }
}