package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_setTag_Test {

    /**
     * Instance under test – created fresh for each test case.
     */
    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new Model before each test to guarantee isolation.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        model = null;
    }

    /**
     * Supplies a stream of tag values for {@link #setTag_variousValues(String)}.
     *
     * <p>Null is provided via {@code Arguments.of((String) null)}.
     */
    private static Stream<Arguments> provideTagValues() {
        return Stream.of(// typical upper‑case tag
        Arguments.of("INFO"), // lower‑case tag
        Arguments.of("debug"), // whitespace preserved
        Arguments.of("  DEBUG  "), // special characters
        Arguments.of("!@#$%^&*()_+"), // empty string is valid
        Arguments.of(""), // null tag
        Arguments.of((String) null));
    }

    /**
     * Verifies that {@link Model#setTag(String)} correctly stores the supplied tag
     * and that the getter {@link Model#getTag()} returns the same value.
     */
    @Test
    void setTag_assignsTagCorrectly() {
        // given
        String expectedTag = "configuration";
        // when
        model.setTag(expectedTag);
        // then
        assertEquals(expectedTag, model.getTag(), "The tag set via setTag should be returned by getTag");
    }

    /**
     * Ensures that calling {@code setTag(null)} does not throw and results in a null tag.
     */
    @Test
    void setTag_allowsNull() {
        // given
        String expectedTag = null;
        // when
        model.setTag(expectedTag);
        // then
        assertNull(model.getTag(), "Tag should be null after setting null");
    }

    /**
     * Confirms that invoking {@code setTag} does not unintentionally modify other
     * properties of the model (e.g., bodyText, lineNumber, subModels).
     */
    @Test
    void setTag_doesNotAffectOtherState() {
        // given
        model.addText("some body");
        model.setLineNumber(42);
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        String originalBody = model.getBodyText();
        int originalLine = model.getLineNumber();
        int originalSubSize = model.getSubModels().size();
        // when
        model.setTag("newTag");
        // then
        assertEquals(originalBody, model.getBodyText(), "Body text should remain unchanged");
        assertEquals(originalLine, model.getLineNumber(), "Line number should remain unchanged");
        assertEquals(originalSubSize, model.getSubModels().size(), "Number of sub‑models should remain unchanged");
    }

    /**
     * Parameterized test covering a variety of normal and edge‑case tag values.
     *
     * <p>The data source includes:
     * <ul>
     *   <li>ordinary upper‑case and lower‑case strings,</li>
     *   <li>strings with surrounding whitespace,</li>
     *   <li>special characters,</li>
     *   <li>empty string, and</li>
     *   <li>a {@code null} value.</li>
     * </ul>
     */
    @ParameterizedTest(name = "setTag(''{0}'') should store ''{0}''")
    @MethodSource("provideTagValues")
    void setTag_variousValues(String tag) {
        // when
        model.setTag(tag);
        // then
        assertEquals(tag, model.getTag(), () -> "Expected getTag() to return the same value that was set");
    }

    /**
     * Verifies that calling {@code setTag} a second time overwrites the previous value.
     */
    @Test
    void setTag_overwritesPreviousValue() {
        // given
        model.setTag("FIRST");
        assertEquals("FIRST", model.getTag(), "Initial tag should be set");
        // when
        model.setTag("SECOND");
        // then
        assertEquals("SECOND", model.getTag(), "Subsequent call to setTag should overwrite the previous tag");
    }

    /**
     * Ensures that {@code setTag} does not modify the {@code subModels} collection.
     *
     * <p>The model is populated with a child before the tag is changed.
     */
    @Test
    void setTag_doesNotAffectSubModels() {
        // given
        Model child = new Model();
        child.setTag("childTag");
        model.addSubModel(child);
        int originalSize = model.getSubModels().size();
        // when
        model.setTag("newTag");
        // then
        assertEquals(originalSize, model.getSubModels().size(), "The number of sub‑models should remain unchanged after setTag");
        assertEquals("childTag", model.getSubModels().get(0).getTag(), "Existing sub‑model's tag should remain unchanged");
    }
}