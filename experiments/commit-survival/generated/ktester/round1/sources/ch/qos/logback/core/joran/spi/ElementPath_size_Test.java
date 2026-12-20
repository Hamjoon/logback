package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class ElementPath_size_Test {

    /**
     * Instance used for tests that need a fresh, empty path.
     */
    private ElementPath emptyPath;

    /**
     * Sample list used for the List‑based constructor test.
     */
    private List<String> sampleList;

    @BeforeEach
    void setupBeforeEach() {
        // starts with an empty partList
        emptyPath = new ElementPath();
        sampleList = new ArrayList<>();
        sampleList.add("first");
        sampleList.add("second");
        sampleList.add("third");
    }

    /**
     * Provides a stream of arguments: number of pushes, optional pop count,
     * and the expected final size.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> pushPopProvider() {
        return Stream.of(// description: newly created → size 0
        org.junit.jupiter.params.provider.Arguments.of(0, 0, 0), // push a single element → size 1
        org.junit.jupiter.params.provider.Arguments.of(1, 0, 1), // push three distinct elements → size 3
        org.junit.jupiter.params.provider.Arguments.of(3, 0, 3), // push three then pop one → size 2
        org.junit.jupiter.params.provider.Arguments.of(3, 1, 2), // push two then pop both → size 0
        org.junit.jupiter.params.provider.Arguments.of(2, 2, 0));
    }

    @Test
    void size_ShouldBeZero_ForNewEmptyElementPath() {
        // given – emptyPath is created in @BeforeEach
        // when
        int actualSize = emptyPath.size();
        // then
        assertEquals(0, actualSize, "A newly created ElementPath should have size 0");
    }

    @Test
    void size_ShouldReflectNumberOfElements_UsingListConstructor() {
        // given
        ElementPath pathFromList = new ElementPath(sampleList);
        // when
        int actualSize = pathFromList.size();
        // then
        assertEquals(sampleList.size(), actualSize, "size() should return the number of elements supplied via the List constructor");
    }

    @Test
    void size_ShouldIgnoreEmptySegments_UsingStringConstructor() {
        // given – the string contains empty segments caused by consecutive slashes
        String pathString = "alpha//beta///gamma/";
        ElementPath pathFromString = new ElementPath(pathString);
        // when
        int actualSize = pathFromString.size();
        // then
        // Expected parts are "alpha", "beta", "gamma" → 3 parts
        assertEquals(3, actualSize, "size() should count only non‑empty path parts when constructed from a String");
    }

    @Test
    void size_ShouldUpdateAfterPushAndPop() {
        // given – start with an empty path
        assertEquals(0, emptyPath.size(), "Pre‑condition: empty path should have size 0");
        // when – push two elements
        emptyPath.push("node1");
        emptyPath.push("node2");
        // then
        assertEquals(2, emptyPath.size(), "After pushing two elements, size should be 2");
        // when – pop one element
        emptyPath.pop();
        // then
        assertEquals(1, emptyPath.size(), "After popping once, size should be 1");
    }

    @ParameterizedTest(name = "[{index}] pushes={0}, pops={1} → expectedSize={2}")
    @MethodSource("pushPopProvider")
    void size_VariousPushPopScenarios(int pushes, int pops, int expectedSize) {
        // given – a fresh empty path
        for (int i = 0; i < pushes; i++) {
            emptyPath.push("elem-" + i);
        }
        for (int i = 0; i < pops; i++) {
            emptyPath.pop();
        }
        // when
        int actualSize = emptyPath.size();
        // then
        assertEquals(expectedSize, actualSize, () -> String.format("After %d pushes and %d pops, size() should be %d", pushes, pops, expectedSize));
    }

    @Test
    void size_Duplicate_ShouldMatchOriginalSize() {
        // given – push four elements onto the original path
        for (int i = 0; i < 4; i++) {
            emptyPath.push("item-" + i);
        }
        // when – duplicate the path
        ElementPath duplicate = emptyPath.duplicate();
        // then – both should report size 4
        assertEquals(4, emptyPath.size(), "Original path should still have size 4");
        assertEquals(4, duplicate.size(), "Duplicate path should report the same size as the original (4)");
    }

    @Test
    void size_Duplicate_IndependenceAfterPush() {
        // given – original with three elements
        for (int i = 0; i < 3; i++) {
            emptyPath.push("orig-" + i);
        }
        ElementPath duplicate = emptyPath.duplicate();
        // when – push an extra element onto the duplicate only
        duplicate.push("extra");
        // then – original stays at 3, duplicate becomes 4
        assertEquals(3, emptyPath.size(), "Original path size must remain unchanged after mutating the duplicate");
        assertEquals(4, duplicate.size(), "Duplicate path should reflect its own additional push");
    }

    @Test
    void size_Duplicate_IndependenceAfterPop() {
        // given – original with three elements
        for (int i = 0; i < 3; i++) {
            emptyPath.push("orig-" + i);
        }
        ElementPath duplicate = emptyPath.duplicate();
        // when – pop one element from the duplicate
        duplicate.pop();
        // then – original stays at 3, duplicate becomes 2
        assertEquals(3, emptyPath.size(), "Original path size must remain unchanged after popping from the duplicate");
        assertEquals(2, duplicate.size(), "Duplicate path should reflect its own pop operation");
    }

    @Test
    void size_PushNull_ShouldCountAsElement() {
        // given – a fresh path
        // assuming push accepts null (adds to list)
        emptyPath.push(null);
        // when
        int actualSize = emptyPath.size();
        // then
        assertEquals(1, actualSize, "Pushing a null element should increase size and be counted as a part");
    }

    @Test
    void size_PushEmptyString_ShouldCountAsElement() {
        // given – a fresh path
        emptyPath.push("");
        // when
        int actualSize = emptyPath.size();
        // then
        assertEquals(1, actualSize, "Pushing an empty string should be treated as a regular part and increase size");
    }

    @Test
    void size_PushHundredElements_ShouldReturnHundred() {
        // given – push 100 distinct strings
        for (int i = 0; i < 100; i++) {
            emptyPath.push("elem-" + i);
        }
        // when
        int actualSize = emptyPath.size();
        // then
        assertEquals(100, actualSize, "After pushing 100 distinct elements, size() should return 100");
    }
}
