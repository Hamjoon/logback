package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Matcher_setName_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references
        matcher = null;
        context = null;
    }

    /**
     * Supplies the test data for {@link #setName_basic(String, String)}.
     *
     * @return a stream of arguments: (input name, expected name)
     */
    private static Stream<Arguments> provideSetNameCases() {
        return Stream.of(// typical non‑empty name
        Arguments.of("testMatcher", "testMatcher"), // empty string name
        Arguments.of("", ""), // null name
        Arguments.of(null, null));
    }

    @Test
    void setName_assignsGivenValue() {
        // given
        String expectedName = "myMatcher";
        // when
        matcher.setName(expectedName);
        // then
        assertEquals(expectedName, matcher.getName(), "Matcher.getName() should return the value set via setName()");
    }

    @Test
    void setName_allowsNullValue() {
        // given
        String expectedName = null;
        // when
        matcher.setName(expectedName);
        // then
        assertNull(matcher.getName(), "Matcher.getName() should be null after setting name to null");
    }

    /**
     * Parameterized test that verifies {@link Matcher#setName(String)} correctly
     * stores the supplied value, which is then returned by {@link Matcher#getName()}.
     *
     * <p>Test cases are derived from the JSON specification:
     * <ul>
     *   <li>Typical non‑empty name</li>
     *   <li>Empty string</li>
     *   <li>Null value</li>
     * </ul>
     * </p>
     *
     * @param input    the name passed to {@code setName}
     * @param expected the expected result from {@code getName}
     */
    @ParameterizedTest(name = "[{index}] setName(\"{0}\") → getName() == \"{1}\"")
    @MethodSource("provideSetNameCases")
    void setName_basic(String input, String expected) {
        // when
        matcher.setName(input);
        // then
        assertEquals(expected, matcher.getName(), "Matcher.getName() should return the value set via setName()");
    }
}