package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Model_getTag_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse between tests
        model = null;
    }

    /**
     * Supplies a stream of arguments: {tag to set, expected result, description}.
     */
    private static Stream<Arguments> explicitTagProvider() {
        return Stream.of(// simple non‑null tag
        Arguments.of("INFO", "INFO", "After calling setTag(\"INFO\") on the Model, getTag() must return the exact string that was set."), // empty string
        Arguments.of("", "", "Setting the tag to an empty string should be reflected by getTag() returning an empty string."), // whitespace only
        Arguments.of("   ", "   ", "A tag consisting only of whitespace characters should be returned unchanged."), // change tag from one value to another
        Arguments.of("DEBUG", "DEBUG", "When the tag is changed from one value to another (setTag(\"INFO\") then setTag(\"DEBUG\")), getTag() should return the latest value."));
    }

    @Test
    void getTag_ReturnsNull_WhenTagNotSet() {
        // given: a newly created Model with no tag assigned
        // (setup is performed in @BeforeEach)
        // when
        String tag = model.getTag();
        // then
        assertNull(tag, "Tag should be null when it has not been set");
    }

    @Test
    void getTag_ReturnsAssignedValue_AfterSetTag() {
        // given
        String expectedTag = "configuration";
        model.setTag(expectedTag);
        // when
        String actualTag = model.getTag();
        // then
        assertEquals(expectedTag, actualTag, "getTag should return the value set via setTag");
    }

    @Test
    void getTag_IsUnaffectedByOtherMutations() {
        // given
        model.setTag("initialTag");
        model.setLineNumber(42);
        model.addText("some body text");
        // Adding a sub‑model to ensure internal collections don't interfere
        Model sub = new Model();
        sub.setTag("subTag");
        model.addSubModel(sub);
        // when
        String tag = model.getTag();
        // then
        assertEquals("initialTag", tag, "Tag should remain unchanged regardless of other state changes");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("explicitTagProvider")
    void getTag_ExplicitNonNullTags(String tagToSet, String expected, String description) {
        // given
        if (!"DEBUG".equals(tagToSet)) {
            // For the first three cases we just set the tag once
            model.setTag(tagToSet);
        } else {
            // For the "change tag" case we first set a different value then the final one
            model.setTag("INFO");
            model.setTag(tagToSet);
        }
        // when
        String actual = model.getTag();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getTag_DuplicateCopiesTag() {
        // given: a source model with a known tag
        Model source = new Model();
        source.setTag("WARN");
        // when: duplicate is invoked
        Model copy = Model.duplicate(source);
        // then: the duplicated model must expose the same tag value
        assertNotNull(copy, "duplicate should return a non‑null Model instance");
        assertEquals("WARN", copy.getTag(), "If Model.duplicate() creates a new Model with the same tag as the source, the duplicated model's getTag() should return the original tag.");
    }
}