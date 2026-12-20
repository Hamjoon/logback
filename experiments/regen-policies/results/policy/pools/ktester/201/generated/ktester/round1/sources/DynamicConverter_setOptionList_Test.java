package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_setOptionList_Test {

    /**
     * Minimal concrete implementation of {@link DynamicConverter} for testing.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for the setOptionList tests.
            return null;
        }
    }

    /**
     * Provides a stream of arguments: each argument consists of
     * <ul>
     *   <li>a description (for readability in the test report)</li>
     *   <li>the list to pass to {@code setOptionList}</li>
     *   <li>the expected first option (may be {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> optionListProvider() {
        return Stream.of(Arguments.of("empty list", Collections.emptyList(), null), Arguments.of("single element list", Collections.singletonList("first"), "first"), Arguments.of("three element list", Arrays.asList("alpha", "beta", "gamma"), "alpha"));
    }

    @Test
    @DisplayName("setOptionList should store the supplied list and expose it via getOptionList")
    void setOptionList_assignsList() {
        // given
        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        TestDynamicConverter converter = new TestDynamicConverter();
        // when
        converter.setOptionList(options);
        // then
        assertSame(options, converter.getOptionList(), "The option list stored inside the converter must be the same instance that was supplied");
        assertEquals("first", converter.getFirstOption(), "getFirstOption should return the first element of the stored list");
    }

    @Test
    @DisplayName("setOptionList should accept null and clear the internal option list")
    void setOptionList_null() {
        // given
        TestDynamicConverter converter = new TestDynamicConverter();
        // when
        converter.setOptionList(null);
        // then
        assertNull(converter.getOptionList(), "When null is passed, the internal option list should become null");
        assertNull(converter.getFirstOption(), "When the internal option list is null, getFirstOption should also return null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("optionListProvider")
    @DisplayName("setOptionList should store various lists unchanged")
    void setOptionList_variousLists(String description, List<String> inputList, String expectedFirst) {
        // given
        TestDynamicConverter converter = new TestDynamicConverter();
        // when
        converter.setOptionList(inputList);
        // then
        assertSame(inputList, converter.getOptionList(), "The stored list must be the exact instance supplied (" + description + ")");
        assertEquals(expectedFirst, converter.getFirstOption(), "First option should match expected for " + description);
        if (inputList != null) {
            assertEquals(inputList.size(), converter.getOptionList().size(), "Size of stored list must match input size for " + description);
            // verify order preservation
            for (int i = 0; i < inputList.size(); i++) {
                assertEquals(inputList.get(i), converter.getOptionList().get(i), "Element at index " + i + " must be preserved for " + description);
            }
        }
    }

    @Test
    @DisplayName("setOptionList called twice should overwrite the previous list")
    void setOptionList_overwritePrevious() {
        // given
        TestDynamicConverter converter = new TestDynamicConverter();
        List<String> first = Collections.singletonList("first");
        List<String> second = Arrays.asList("second", "third");
        // when
        converter.setOptionList(first);
        converter.setOptionList(second);
        // then
        assertSame(second, converter.getOptionList(), "After the second call the internal list must be the second instance");
        assertEquals(2, converter.getOptionList().size(), "The size must reflect the second list");
        assertEquals("second", converter.getFirstOption(), "First option must now be from the second list");
    }

    @Test
    @DisplayName("setOptionList should keep the original list reference (no defensive copy)")
    void setOptionList_returnsSameReference() {
        // given
        List<String> mutable = new ArrayList<>(Arrays.asList("a", "b", "c"));
        TestDynamicConverter converter = new TestDynamicConverter();
        // when
        converter.setOptionList(mutable);
        // then
        assertSame(mutable, converter.getOptionList(), "The getter must return the exact same List instance that was supplied");
    }

    @Test
    @DisplayName("Modifying the original list after setOptionList is reflected in the converter")
    void setOptionList_reflectsExternalMutations() {
        // given
        List<String> original = new ArrayList<>(Arrays.asList("x", "y"));
        TestDynamicConverter converter = new TestDynamicConverter();
        converter.setOptionList(original);
        // when: mutate the original list
        original.add("z");
        // then: the converter sees the mutation because it holds the same reference
        List<String> retrieved = converter.getOptionList();
        assertSame(original, retrieved, "Getter should still return the same mutable instance");
        assertEquals(3, retrieved.size(), "Size must reflect the mutation performed on the original list");
        assertEquals("z", retrieved.get(2), "The newly added element must be visible through the converter");
    }
}