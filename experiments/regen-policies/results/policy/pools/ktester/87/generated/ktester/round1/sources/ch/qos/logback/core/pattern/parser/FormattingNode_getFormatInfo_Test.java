package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FormattingNode_getFormatInfo_Test {

    /**
     * A {@link FormattingNode} instance used in the tests.
     */
    private FormattingNode formattingNode;

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple, valid node type (e.g., Node.LITERAL = 0) for construction.
        formattingNode = new FormattingNode(Node.LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC and avoid accidental reuse.
        formattingNode = null;
    }

    /* ---------- argument providers ---------- */

    static Stream<Arguments> provideDefaultNull() {
        // initialFormatInfo = null, setFormatInfoValue = null, expected = null
        return Stream.of(Arguments.of(null, null, null));
    }

    static Stream<Arguments> provideAfterSetNonNull() {
        // initial = null, set = new FormatInfo(5,10), expected = same instance
        return Stream.of(Arguments.of(null, new FormatInfo(5, 10), new FormatInfo(5, 10)));
    }

    static Stream<Arguments> provideSetNullExplicitly() {
        // initial = FormatInfo(1,2), set = null, expected = null
        return Stream.of(Arguments.of(new FormatInfo(1, 2), null, null));
    }

    static Stream<Arguments> provideReplaceWithAnotherInstance() {
        // initial = FormatInfo(3,6), set = FormatInfo(7,14), expected = set
        return Stream.of(Arguments.of(new FormatInfo(3, 6), new FormatInfo(7, 14), new FormatInfo(7, 14)));
    }

    static Stream<Arguments> provideSameReference() {
        // initial = null, set = FormatInfo(0,0)
        return Stream.of(Arguments.of(null, new FormatInfo(0, 0)));
    }

    static Stream<Arguments> provideMultipleSequentialSets() {
        // initial = null, then a sequence of FormatInfo objects, expected = last one
        return Stream.of(
                Arguments.of(
                        null,
                        List.of(
                                new FormatInfo(2, 4),
                                new FormatInfo(8, 16),
                                new FormatInfo(1, 1)
                        ),
                        new FormatInfo(1, 1)
                )
        );
    }

    /* ---------- tests ---------- */

    @Test
    @DisplayName("getFormatInfo() returns null when no FormatInfo has been set")
    void getFormatInfo_ReturnsNull_ByDefault() {
        // When
        FormatInfo result = formattingNode.getFormatInfo();
        // Then
        assertNull(result, "Expected getFormatInfo() to return null when no FormatInfo is set");
    }

    @Test
    @DisplayName("getFormatInfo() returns the same instance that was set via setFormatInfo")
    void getFormatInfo_ReturnsSetInstance() {
        // Given
        FormatInfo expected = new FormatInfo(1, 2);
        formattingNode.setFormatInfo(expected);
        // When
        FormatInfo actual = formattingNode.getFormatInfo();
        // Then
        assertSame(expected, actual, "getFormatInfo() should return the exact FormatInfo instance that was set");
    }

    @Test
    @DisplayName("setFormatInfo(null) results in getFormatInfo() returning null")
    void setFormatInfo_NullResultsInNullReturn() {
        // Given
        formattingNode.setFormatInfo(null);
        // When
        FormatInfo result = formattingNode.getFormatInfo();
        // Then
        assertNull(result, "After setting null, getFormatInfo() should return null");
    }

    /**
     * Group: testGetFormatInfo_DefaultNull
     */
    @ParameterizedTest(name = "[{index}] default null")
    @MethodSource("provideDefaultNull")
    void testGetFormatInfo_DefaultNull(FormatInfo initial, FormatInfo setValue, FormatInfo expected) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        formattingNode.setFormatInfo(setValue);
        assertEquals(expected, formattingNode.getFormatInfo(),
                "Expected getFormatInfo() to be null when no FormatInfo has been set");
    }

    /**
     * Group: testGetFormatInfo_AfterSetNonNull
     */
    @ParameterizedTest(name = "[{index}] after set non‑null")
    @MethodSource("provideAfterSetNonNull")
    void testGetFormatInfo_AfterSetNonNull(FormatInfo initial, FormatInfo setValue, FormatInfo expected) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        formattingNode.setFormatInfo(setValue);
        assertSame(expected, formattingNode.getFormatInfo(),
                "getFormatInfo() should return the exact instance that was set");
    }

    /**
     * Group: testGetFormatInfo_SetNullExplicitly
     */
    @ParameterizedTest(name = "[{index}] set null explicitly after non‑null")
    @MethodSource("provideSetNullExplicitly")
    void testGetFormatInfo_SetNullExplicitly(FormatInfo initial, FormatInfo setValue, FormatInfo expected) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        formattingNode.setFormatInfo(setValue);
        assertEquals(expected, formattingNode.getFormatInfo(),
                "After setting null, getFormatInfo() must return null");
    }

    /**
     * Group: testGetFormatInfo_ReplaceWithAnotherInstance
     */
    @ParameterizedTest(name = "[{index}] replace with another instance")
    @MethodSource("provideReplaceWithAnotherInstance")
    void testGetFormatInfo_ReplaceWithAnotherInstance(FormatInfo initial, FormatInfo setValue, FormatInfo expected) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        formattingNode.setFormatInfo(setValue);
        assertSame(expected, formattingNode.getFormatInfo(),
                "The latest FormatInfo should be returned after replacement");
    }

    /**
     * Group: testGetFormatInfo_ReturnsSameReference
     */
    @ParameterizedTest(name = "[{index}] same reference check")
    @MethodSource("provideSameReference")
    void testGetFormatInfo_ReturnsSameReference(FormatInfo initial, FormatInfo setValue) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        formattingNode.setFormatInfo(setValue);
        assertSame(setValue, formattingNode.getFormatInfo(),
                "The object returned must be the exact same reference as the one passed to setFormatInfo()");
    }

    /**
     * Group: testGetFormatInfo_MultipleSequentialSets
     */
    @ParameterizedTest(name = "[{index}] multiple sequential sets")
    @MethodSource("provideMultipleSequentialSets")
    void testGetFormatInfo_MultipleSequentialSets(FormatInfo initial, List<FormatInfo> sequence, FormatInfo expected) {
        if (initial != null) {
            formattingNode.setFormatInfo(initial);
        }
        for (FormatInfo fi : sequence) {
            formattingNode.setFormatInfo(fi);
        }
        assertSame(expected, formattingNode.getFormatInfo(),
                "After multiple sequential sets, the last FormatInfo should be returned");
    }
}