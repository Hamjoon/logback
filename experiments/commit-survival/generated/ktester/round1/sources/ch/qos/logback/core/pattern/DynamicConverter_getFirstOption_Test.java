package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getFirstOption_Test {

    private TestDynamicConverter converter;

    // Concrete subclass of the abstract DynamicConverter for testing purposes
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // Minimal implementation of the abstract convert method from FormattingConverter
        @Override
        public String convert(Object event) {
            return null;
        }

        // LifeCycle methods are already concrete in DynamicConverter, but we provide
        // empty overrides to satisfy the compiler if needed.
        @Override
        public void start() {
            // No-op for test
        }

        @Override
        public void stop() {
            // No-op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC (not strictly necessary)
        converter = null;
    }

    /**
     * Provides test data for the normal scenarios.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a description (used only for readability)</li>
     *   <li>a list to be set as {@code optionList} (may be {@code null})</li>
     *   <li>the expected result from {@code getFirstOption()}</li>
     * </ul>
     */
    private static Stream<Arguments> provideOptionLists() {
        return Stream.of(// optionList == null
        Arguments.of("optionList null", null, null), // optionList empty
        Arguments.of("optionList empty", Collections.emptyList(), null), // single element
        Arguments.of("single element", Collections.singletonList("first"), "first"), // multiple elements
        Arguments.of("multiple elements", Arrays.asList("first", "second", "third"), "first"), // first element null, later non‑null
        Arguments.of("first element null", Arrays.asList(null, "second"), null), // first non‑null, later nulls
        Arguments.of("first non‑null, later nulls", Arrays.asList("first", null, "third"), "first"));
    }

    @Test
    void getFirstOption_ShouldReturnNull_WhenOptionListIsNull() {
        // Given: optionList is left as null (default state)
        // When
        String result = converter.getFirstOption();
        // Then
        assertNull(result, "Expected null when optionList is null");
    }

    @Test
    void getFirstOption_ShouldReturnNull_WhenOptionListIsEmpty() {
        // Given
        converter.setOptionList(Collections.emptyList());
        // When
        String result = converter.getFirstOption();
        // Then
        assertNull(result, "Expected null when optionList is empty");
    }

    @Test
    void getFirstOption_ShouldReturnFirstElement_WhenOptionListHasElements() {
        // Given
        List<String> options = Arrays.asList("first", "second", "third");
        converter.setOptionList(options);
        // When
        String result = converter.getFirstOption();
        // Then
        assertEquals("first", result, "Expected the first element of the option list");
    }

    @Test
    void getFirstOption_ShouldReturnFirstElement_EvenIfListHasOneElement() {
        // Given
        List<String> options = Collections.singletonList("only");
        converter.setOptionList(options);
        // When
        String result = converter.getFirstOption();
        // Then
        assertEquals("only", result, "Expected the sole element to be returned");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideOptionLists")
    void getFirstOption_ShouldReturnExpectedValue(String description, List<String> optionList, String expected) {
        // Given: set the option list (if not null)
        if (optionList != null) {
            converter.setOptionList(optionList);
        }
        // When
        String result = converter.getFirstOption();
        // Then
        assertEquals(expected, result, () -> "Failed for case: " + description + " – expected: " + expected + ", got: " + result);
    }

    @Test
    void getFirstOption_ShouldThrowClassCastException_WhenFirstElementIsNotString() throws Exception {
        // Given: a raw list containing an Integer as the first element
        List rawList = new ArrayList();
        // not a String
        rawList.add(123);
        // Use reflection to set the private field 'optionList' directly
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(converter, rawList);
        // When / Then: invoking getFirstOption should raise ClassCastException
        assertThrows(ClassCastException.class, () -> converter.getFirstOption(), "Expected ClassCastException when the first element is not a String");
    }
}
