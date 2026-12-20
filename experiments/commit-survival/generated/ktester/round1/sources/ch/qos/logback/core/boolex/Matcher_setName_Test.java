package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_setName_Test {

    private static Context context;

    private Matcher matcher;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a shared Context instance for all tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Matcher for each test and inject the shared context.
        matcher = new Matcher();
        matcher.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state.
        matcher = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Cleanup the shared context.
        context = null;
    }

    /**
     * Supplies the data for {@link #setName_singleCall_storesExactValue}.
     */
    private static Stream<Arguments> singleCallProvider() {
        return Stream.of(// regular non‑empty string
        Arguments.of("TestMatcher", "regular non‑empty string"), // empty string
        Arguments.of("", "empty string"), // null value
        Arguments.of(null, "null value"), // whitespace‑only string (three spaces)
        Arguments.of("   ", "whitespace‑only string"), // very long string (10 000 'a' characters)
        Arguments.of("a".repeat(10_000), "extremely long string of length 10 000"), // string containing regex‑special characters
        Arguments.of(".*?+|$()[]{}\\", "string with regex‑special characters"), // Unicode characters and emoji
        Arguments.of("測試🧪", "Unicode characters and emoji"));
    }

    @Test
    void setName_assignsValue_correctly() {
        // given
        String expectedName = "myMatcher";
        // when
        matcher.setName(expectedName);
        // then
        assertEquals(expectedName, matcher.getName(), "Matcher#getName() should return the value supplied to setName()");
    }

    @Test
    void setName_overwritesPreviousValue() {
        // given
        matcher.setName("firstName");
        assertEquals("firstName", matcher.getName(), "Initial name should be set");
        // when
        matcher.setName("secondName");
        // then
        assertEquals("secondName", matcher.getName(), "Subsequent call to setName should overwrite the previous name");
    }

    @Test
    void setName_acceptsNull() {
        // given
        matcher.setName("nonNull");
        assertNotNull(matcher.getName(), "Pre‑condition: name is non‑null");
        // when
        matcher.setName(null);
        // then
        assertNull(matcher.getName(), "Matcher#setName should allow null and store it as the name");
    }

    /**
     * Verifies that a single call to {@code setName} stores the exact value
     * that can be retrieved via {@code getName()}.
     *
     * @param input       the value passed to {@code setName}
     * @param description textual description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("singleCallProvider")
    void setName_singleCall_storesExactValue(String input, String description) {
        // when
        matcher.setName(input);
        // then
        assertEquals(input, matcher.getName(), "Matcher#getName() should return exactly the value supplied to setName()");
    }

    /**
     * Ensures that a second invocation of {@code setName} overwrites the value
     * set by the first invocation.
     */
    @Test
    void setName_multipleCalls_overwritesPreviousValue() {
        // given – first call
        matcher.setName("First");
        assertEquals("First", matcher.getName(), "Pre‑condition: first name should be stored");
        // when – second call
        matcher.setName("Second");
        // then
        assertEquals("Second", matcher.getName(), "Second call to setName should overwrite the previous name");
    }
}
