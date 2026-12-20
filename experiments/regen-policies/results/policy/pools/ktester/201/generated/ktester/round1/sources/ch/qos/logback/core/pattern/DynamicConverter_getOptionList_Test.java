package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_getOptionList_Test {

    private TestDynamicConverter converter;

    /**
     * Concrete implementation used only for testing the protected API.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        // FormattingConverter<E> is abstract and requires implementation of convert().
        @Override
        public String convert(Object event) {
            // Not needed for the current tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test suites.
        converter = null;
    }

    @Test
    void getOptionList_ShouldReturnNull_WhenNotSet() {
        // Given: a newly created converter with no option list set.
        // When:
        List<String> result = converter.getOptionList();
        // Then:
        assertNull(result, "Option list should be null before any call to setOptionList");
    }

    @Test
    void getOptionList_ShouldReturnSameList_AsSetViaPublicSetter() {
        // Given:
        List<String> expected = Arrays.asList("opt1", "opt2", "opt3");
        converter.setOptionList(expected);
        // When:
        List<String> actual = converter.getOptionList();
        // Then:
        assertSame(expected, actual, "getOptionList should return the exact list instance set via setOptionList");
        assertEquals(expected, actual, "The content of the returned list should match the set list");
    }
}
