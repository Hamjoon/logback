package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getFirstOption_Test {

    private TestDynamicConverter converter;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // The abstract convert method must be implemented, but it is not used in these tests.
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /**
     * List whose {@code size()} method always throws a {@link RuntimeException}.
     */
    private static class SizeThrowsRuntimeExceptionList extends AbstractList<String> {

        @Override
        public int size() {
            throw new RuntimeException("size() failure");
        }

        @Override
        public String get(int index) {
            // Not expected to be called because size() already fails,
            // but we must provide an implementation.
            return null;
        }
    }

    /**
     * List whose {@code get(0)} method always throws a {@link RuntimeException}.
     */
    private static class GetThrowsRuntimeExceptionList extends AbstractList<String> {

        @Override
        public int size() {
            // indicate that an element exists
            return 1;
        }

        @Override
        public String get(int index) {
            throw new RuntimeException("get(0) failure");
        }
    }

    /**
     * List that reports a positive size but whose {@code get(0)} throws
     * {@link IndexOutOfBoundsException}.
     */
    private static class SizePositiveGetThrowsIndexOutOfBoundsList extends AbstractList<String> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public String get(int index) {
            throw new IndexOutOfBoundsException("get(0) OOB");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared.
        converter = null;
    }

    private static Stream<Arguments> provideNormalOptionLists() {
        return Stream.of(// optionList == null
        Arguments.of(null, null, "When the option list is never set (null), getFirstOption() should return null."), // empty list
        Arguments.of(Collections.emptyList(), null, "When the option list is set to an empty list, getFirstOption() should return null."), // single element
        Arguments.of(Collections.singletonList("foo"), "foo", "When the option list contains a single element, getFirstOption() should return that element."), // multiple elements
        Arguments.of(Arrays.asList("first", "second", "third"), "first", "When the option list contains multiple elements, getFirstOption() should return the first element."), // first element is null
        Arguments.of(Arrays.asList(null, "second"), null, "When the first element of the option list is null, getFirstOption() should return null."), // first element is empty string
        Arguments.of(Collections.singletonList(""), "", "When the first element is an empty string, getFirstOption() should return the empty string."));
    }

    private static Stream<Arguments> provideExceptionOptionLists() {
        return Stream.of(Arguments.of(new SizeThrowsRuntimeExceptionList(), RuntimeException.class, "optionList.size() throws RuntimeException – should be propagated."), Arguments.of(new GetThrowsRuntimeExceptionList(), RuntimeException.class, "optionList.get(0) throws RuntimeException – should be propagated."), Arguments.of(new SizePositiveGetThrowsIndexOutOfBoundsList(), IndexOutOfBoundsException.class, "optionList.get(0) throws IndexOutOfBoundsException – should be propagated."));
    }

    @Test
    @DisplayName("getFirstOption returns null when optionList is null")
    void getFirstOption_returnsNullWhenOptionListIsNull() {
        // given – optionList is left as its default null value
        // (no call to setOptionList)
        // when
        String result = converter.getFirstOption();
        // then
        assertNull(result, "Expected null when optionList is null");
    }

    @Test
    @DisplayName("getFirstOption returns null when optionList is empty")
    void getFirstOption_returnsNullWhenOptionListIsEmpty() {
        // given
        List<String> emptyList = Collections.emptyList();
        converter.setOptionList(emptyList);
        // when
        String result = converter.getFirstOption();
        // then
        assertNull(result, "Expected null when optionList is empty");
    }

    @Test
    @DisplayName("getFirstOption returns the first element DynamicConverter_getFirstOption_Testa non‑empty list")
    void getFirstOption_returnsFirstElement() {
        // given
        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        options.add("third");
        converter.setOptionList(options);
        // when
        String result = converter.getFirstOption();
        // then
        assertEquals("first", result, "Expected the first element DynamicConverter_getFirstOption_Testthe list");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalOptionLists")
    void getFirstOption_normalCases(List<String> optionList, String expected, String description) {
        // given
        if (optionList != null) {
            converter.setOptionList(optionList);
        }
        // when
        String result = converter.getFirstOption();
        // then
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("getFirstOption reflects modifications to the original list")
    void getFirstOption_reflectsListModification() {
        // given – a mutable list is set
        List<String> mutable = new ArrayList<>(Collections.singletonList("initial"));
        converter.setOptionList(mutable);
        // when – the list is mutated after being set
        mutable.set(0, "modified");
        String result = converter.getFirstOption();
        // then – the converter sees the updated value (live view)
        assertEquals("modified", result, "After modifying the original list, getFirstOption() should return the updated first element.");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideExceptionOptionLists")
    void getFirstOption_propagatesExceptions(List<String> optionList, Class<? extends Throwable> expectedException, String description) {
        // given
        converter.setOptionList(optionList);
        // when / then
        assertThrows(expectedException, converter::getFirstOption, description);
    }
}
