package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_getTag_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test to avoid state leakage.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        model = null;
    }

    /**
     * Supplies the different tag values described in the JSON test cases.
     * The first entry (null, null) represents the situation where the tag has
     * never been set.
     */
    private static Stream<Arguments> tagProvider() {
        return Stream.of(// No tag set → should be null
        Arguments.of(null, null), // Simple non‑empty tag
        Arguments.of("testTag", "testTag"), // Empty string is a valid value
        Arguments.of("", ""), // Whitespace‑only tag must be preserved
        Arguments.of("  ", "  "), // Long, complex tag
        Arguments.of("a_very_long_tag_name_with_1234567890_and_symbols_!@#$%^&*()", "a_very_long_tag_name_with_1234567890_and_symbols_!@#$%^&*()"));
    }

    @Test
    @DisplayName("getTag() returns the tag that was set via setTag()")
    void testGetTagReturnsSetValue() {
        // GIVEN
        String expectedTag = "configuration";
        model.setTag(expectedTag);
        // WHEN
        String actualTag = model.getTag();
        // THEN
        assertEquals(expectedTag, actualTag, "The tag returned by getTag() should match the value set by setTag()");
    }

    @Test
    @DisplayName("getTag() returns null when no tag has been set")
    void testGetTagReturnsNullWhenUnset() {
        // GIVEN
        // No tag is set on the model; default value should be null.
        // WHEN
        String actualTag = model.getTag();
        // THEN
        assertNull(actualTag, "The tag should be null if setTag() has never been called");
    }

    /* -------------------------------------------------------------
     * Parameterized test covering the majority of the JSON‑driven cases.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setTag({0}) → expected getTag() = {1}")
    @MethodSource("tagProvider")
    @DisplayName("getTag() returns the value that was set (or null when never set)")
    void testGetTagVarious(String tagToSet, String expected) {
        // GIVEN – optionally set a tag (null means “never call setTag”)
        if (tagToSet != null) {
            model.setTag(tagToSet);
        }
        // WHEN
        String actual = model.getTag();
        // THEN
        assertEquals(expected, actual, () -> "Expected getTag() to return " + (expected == null ? "null" : "'" + expected + "'"));
    }

    /* -------------------------------------------------------------
     * Additional test that verifies the tag remains unchanged after
     * other state‑changing operations (adding sub‑models).
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Tag remains unchanged after adding sub‑models")
    void testTagUnchangedAfterAddingSubModels() {
        // GIVEN
        String expectedTag = "finalTag";
        model.setTag(expectedTag);
        // Add a few sub‑models to mutate internal state
        model.addSubModel(new Model());
        model.addSubModel(new Model());
        // WHEN
        String actualTag = model.getTag();
        // THEN
        assertEquals(expectedTag, actualTag, "The tag should stay the same after sub‑models are added");
    }
}
