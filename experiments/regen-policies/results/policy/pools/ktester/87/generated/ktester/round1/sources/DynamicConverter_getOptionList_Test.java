package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getOptionList_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete test implementation of {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        /**
         * Required abstract method from {@link FormattingConverter}.
         */
        @Override
        public String convert(String event) {
            // The conversion logic is irrelevant for the current tests.
            return null;
        }

        /**
         * Public accessor that forwards to the protected {@code getOptionList}.
         */
        public List<String> publicGetOptionList() {
            return super.getOptionList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Parameter provider for {@link #getOptionListAfterSetOptionList(Object)}.
     *
     * @return a stream of arguments: the list supplied to {@code setOptionList}
     *         and the expected result of {@code getOptionList}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> setOptionListProvider() {
        List<String> nonEmpty = new ArrayList<>();
        nonEmpty.add("alpha");
        nonEmpty.add("beta");
        return Stream.of(// case: null list
        org.junit.jupiter.params.provider.Arguments.of(null, null), // case: empty list
        org.junit.jupiter.params.provider.Arguments.of(Collections.emptyList(), Collections.emptyList()), // case: non‑empty list
        org.junit.jupiter.params.provider.Arguments.of(nonEmpty, nonEmpty));
    }

    @Test
    @DisplayName("getOptionList returns null when no list has been set")
    void getOptionListReturnsNullByDefault() {
        // Given – a freshly created converter (no option list set)
        // When
        List<String> result = converter.publicGetOptionList();
        // Then
        assertNull(result, "Expected option list to be null before it is set");
    }

    @Test
    @DisplayName("getOptionList returns the list that was set via setOptionList")
    void getOptionListReturnsSetList() {
        // Given
        List<String> expected = new ArrayList<>();
        expected.add("first");
        expected.add("second");
        converter.setOptionList(expected);
        // When
        List<String> actual = converter.publicGetOptionList();
        // Then
        assertSame(expected, actual, "The list returned by getOptionList should be the same instance that was supplied to setOptionList");
    }

    @Test
    @DisplayName("getOptionList reflects modifications made to the underlying list")
    void getOptionListReflectsListMutations() {
        // Given – a mutable list that we will later modify
        List<String> mutable = new ArrayList<>();
        mutable.add("initial");
        converter.setOptionList(mutable);
        // When – mutate the original list after it has been set
        mutable.add("addedLater");
        List<String> afterMutation = converter.publicGetOptionList();
        // Then – the converter should expose the same mutable instance,
        // therefore the mutation must be visible.
        assertEquals(2, afterMutation.size(), "The returned list should reflect mutations performed on the original list");
        assertTrue(afterMutation.contains("addedLater"), "The returned list should contain the element added after setOptionList");
    }

    @ParameterizedTest(name = "[{index}] setOptionList({0}) → getOptionList() == {1}")
    @MethodSource("setOptionListProvider")
    @DisplayName("setOptionList influences getOptionList as expected")
    void getOptionListAfterSetOptionList(List<String> supplied, List<String> expected) {
        // Given – set the option list (may be null)
        converter.setOptionList(supplied);
        // When
        List<String> actual = converter.publicGetOptionList();
        // Then – for non‑null lists we expect the exact same instance,
        // for null we expect null, and for empty we expect an empty list.
        if (expected == null) {
            assertNull(actual, "Expected getOptionList() to return null when setOptionList(null) was called");
        } else {
            assertSame(expected, actual, "Expected getOptionList() to return the exact list instance supplied to setOptionList");
        }
    }
}
