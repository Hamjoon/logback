package ch.qos.logback.core.filter;

import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Filter_getName_Test {

    private TestFilter filter;

    /**
     * Simple concrete filter used only for testing the {@code getName} logic.
     */
    private static class TestFilter extends Filter<Object> {

        @Override
        public FilterReply decide(Object event) {
            // The concrete implementation is irrelevant for the getName tests.
            return FilterReply.NEUTRAL;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        filter = new TestFilter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        filter = null;
    }

    /**
     * Supplies a stream of arguments for {@link #testSetNameVarious(String, String)}.
     * Each argument consists of the value passed to {@code setName} and the
     * expected result from {@code getName}.
     */
    private static Stream<Arguments> provideNamesForSetName() {
        return Stream.of(// empty string
        arguments("", ""), // whitespace only
        arguments("  ", "  "), // special characters
        arguments("!@#$%", "!@#$%"), arguments("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", // 100 'a's
        "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), // explicit null
        arguments(null, null));
    }

    @Test
    @DisplayName("getName() returns null when name has not been set")
    void testGetNameWhenUnset() {
        // Given – a freshly created filter (setup in @BeforeEach)
        // When
        String name = filter.getName();
        // Then
        assertNull(name, "Expected name to be null before it is set");
    }

    @Test
    @DisplayName("setName(String) followed by getName() returns the same value")
    void testSetNameAndGetName() {
        // Given
        String expectedName = "myCustomFilter";
        // When
        filter.setName(expectedName);
        String actualName = filter.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the value previously supplied to setName()");
    }

    /**
     * Parameterized test that verifies {@code setName} / {@code getName}
     * behaviour for a variety of input strings, including edge‑cases such as
     * empty strings, whitespace, special characters, long strings and {@code null}.
     */
    @ParameterizedTest(name = "[{index}] setName(''{0}'') → expected getName(''{1}'')")
    @MethodSource("provideNamesForSetName")
    @DisplayName("setName with various values should be reflected by getName")
    void testSetNameVarious(String nameToSet, String expected) {
        // When
        filter.setName(nameToSet);
        String actual = filter.getName();
        // Then
        assertEquals(expected, actual, () -> "After setName('" + nameToSet + "'), getName() should return '" + expected + "'");
    }

    @Test
    @DisplayName("Calling start() does not modify the name")
    void testStartDoesNotChangeName() {
        // Given
        String expected = "StartedFilter";
        filter.setName(expected);
        // When
        // start should not affect the name
        filter.start();
        // Then
        assertEquals(expected, filter.getName(), "getName() should remain unchanged after start()");
    }

    @Test
    @DisplayName("Calling stop() does not modify the name")
    void testStopDoesNotChangeName() {
        // Given
        String expected = "StoppedFilter";
        filter.setName(expected);
        // When
        // stop should not affect the name
        filter.stop();
        // Then
        assertEquals(expected, filter.getName(), "getName() should remain unchanged after stop()");
    }
}