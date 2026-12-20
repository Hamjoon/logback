package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getFirstOption_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for the tests DynamicConverter_getFirstOption_TestgetFirstOption().
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference; helps the GC in long test suites.
        converter = null;
    }

    /**
     * Supplies normal (non‑exception) test cases.
     */
    private static Stream<Arguments> provideNormalScenarios() {
        return Stream.of(// optionList never set (remains null)
        Arguments.of("optionList is null", null, null), // optionList set to an empty list
        Arguments.of("optionList is empty", Collections.emptyList(), null), // single element list
        Arguments.of("single element list [\"first\"]", Collections.singletonList("first"), "first"), // multiple elements
        Arguments.of("multiple elements [\"first\",\"second\",\"third\"]", Arrays.asList("first", "second", "third"), "first"), // first element explicitly null
        Arguments.of("first element null [null, \"second\"]", Arrays.asList(null, "second"), null), // list containing an empty string
        Arguments.of("list with empty string [\"\"]", Collections.singletonList(""), ""), // list containing a whitespace string
        Arguments.of("list with whitespace [\" \"]", Collections.singletonList(" "), " "), // list whose only element is null
        Arguments.of("list with single null element [null]", Collections.singletonList(null), null), // replace non‑empty list with empty list
        Arguments.of("replace non‑empty with empty list", Collections.emptyList(), null), // replace with a new list, first element should be from the latest list
        Arguments.of("replace with new list [\"new\",\"old\"]", Arrays.asList("new", "old"), "new"), // unmodifiable list
        Arguments.of("unmodifiable list", Collections.unmodifiableList(Arrays.asList("immutable")), "immutable"));
    }

    /**
     * Supplies the exception‑throwing list scenarios.
     */
    private static Stream<Arguments> provideExceptionScenarios() {
        // Mock that throws on size()
        List<String> sizeThrows = mock(List.class);
        when(sizeThrows.size()).thenThrow(new UnsupportedOperationException("size() not supported"));
        // Mock that reports size > 0 but throws on get(0)
        List<String> getThrows = mock(List.class);
        when(getThrows.size()).thenReturn(1);
        when(getThrows.get(0)).thenThrow(new IndexOutOfBoundsException("get(0) failed"));
        // Mock that throws on get(0) directly (size works)
        List<String> getUnsupported = mock(List.class);
        when(getUnsupported.size()).thenReturn(1);
        when(getUnsupported.get(0)).thenThrow(new UnsupportedOperationException("get(0) not supported"));
        return Stream.of(Arguments.of("size() throws UnsupportedOperationException", sizeThrows, UnsupportedOperationException.class), Arguments.of("get(0) throws IndexOutOfBoundsException", getThrows, IndexOutOfBoundsException.class), Arguments.of("get(0) throws UnsupportedOperationException", getUnsupported, UnsupportedOperationException.class));
    }

    @Test
    @DisplayName("getFirstOption returns null when optionList is null")
    void whenOptionListIsNull_thenReturnsNull() {
        // given
        converter.setOptionList(null);
        // when
        String result = converter.getFirstOption();
        // then
        assertNull(result, "Expected null when optionList is null");
    }

    @Test
    @DisplayName("getFirstOption returns null when optionList is empty")
    void whenOptionListIsEmpty_thenReturnsNull() {
        // given
        converter.setOptionList(Collections.emptyList());
        // when
        String result = converter.getFirstOption();
        // then
        assertNull(result, "Expected null when optionList is empty");
    }

    @Test
    @DisplayName("getFirstOption returns the first element when optionList has values")
    void whenOptionListHasValues_thenReturnsFirstElement() {
        // given
        List<String> options = Arrays.asList("firstOption", "secondOption", "thirdOption");
        converter.setOptionList(options);
        // when
        String result = converter.getFirstOption();
        // then
        assertEquals("firstOption", result, "Expected the first element DynamicConverter_getFirstOption_TestoptionList");
    }

    /**
     * Parameterised test that checks the normal return values of {@code getFirstOption()}.
     *
     * @param description human‑readable description (used only for debugging)
     * @param optionList   list to be supplied via {@code setOptionList}
     * @param expected     the expected result (may be {@code null})
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalScenarios")
    void getFirstOption_normalScenarios(String description, List<String> optionList, String expected) {
        // given
        converter.setOptionList(optionList);
        // when
        String result = converter.getFirstOption();
        // then
        assertEquals(expected, result, () -> "Failed scenario: " + description);
    }

    @Test
    @DisplayName("getFirstOption reflects mutations of the supplied list")
    void getFirstOption_reflectsListMutation() {
        // given: a mutable list is set
        List<String> mutable = new ArrayList<>(Arrays.asList("original"));
        converter.setOptionList(mutable);
        // when: we mutate the list after setting it
        mutable.set(0, "updated");
        String result = converter.getFirstOption();
        // then: the converter sees the updated value (it holds the reference)
        assertEquals("updated", result, "Expected getFirstOption() to reflect the mutated first element");
    }

    /**
     * Parameterised test that verifies that {@code getFirstOption()} propagates
     * exceptions thrown by the underlying list implementation.
     *
     * @param description   description of the scenario
     * @param mockedList    a mock {@link List} configured to throw an exception
     * @param expectedEx    the expected exception class
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionScenarios")
    void getFirstOption_exceptionPropagation(String description, List<String> mockedList, Class<? extends Throwable> expectedEx) {
        // given
        converter.setOptionList(mockedList);
        // when / then
        Throwable thrown = assertThrows(expectedEx, () -> converter.getFirstOption(), () -> "Expected exception for scenario: " + description);
        // optional: verify that the mock's method was indeed called
        // (helps ensure the test is not a false positive)
        if (expectedEx == UnsupportedOperationException.class) {
            verify(mockedList, atLeastOnce()).size();
        }
    }
}
