package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.List;
import java.util.stream.Stream;

class Model_setTag_Test {

    /**
     * Instance of {@link Model} used in each test case.
     */
    private Model model;

    /**
     * Executed before each test – creates a fresh Model instance.
     */
    @BeforeEach
    void setupBeforeEach() {
        model = new Model();
    }

    /**
     * Executed after each test – clears the reference for GC friendliness.
     */
    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Parameter source for the {@code setTag} group (normal, empty and null values).
     */
    private static Stream<Arguments> provideSetTagValues() {
        return Stream.of(// typical non‑null tag
        Arguments.of("header", "header"), // empty string – should be stored as‑is
        Arguments.of("", ""), // null – should result in a null tag
        Arguments.of(null, null));
    }

    /**
     * Parameter source for the {@code setTag_whitespace} group (whitespace handling).
     */
    private static Stream<Arguments> provideWhitespaceTagValues() {
        return Stream.of(// three spaces – should be preserved
        Arguments.of("   ", "   "), // leading and trailing spaces – should be preserved
        Arguments.of(" header ", " header "));
    }

    /**
     * Verifies that {@code setTag} stores the supplied non‑null tag
     * and that {@code getTag} returns the same value.
     */
    @Test
    void setTag_assignsNonNullValue() {
        // given
        String expectedTag = "configuration";
        // when
        model.setTag(expectedTag);
        // then
        assertEquals(expectedTag, model.getTag(), "The tag set by setTag should be returned by getTag");
    }

    /**
     * Verifies that {@code setTag} correctly handles a {@code null} argument.
     */
    @Test
    void setTag_assignsNullValue() {
        // given
        String expectedTag = null;
        // when
        model.setTag(expectedTag);
        // then
        assertNull(model.getTag(), "The tag should be null after setting a null value");
    }

    /**
     * Ensures that calling {@code setTag} does not modify other fields of the model.
     */
    @Test
    void setTag_doesNotAffectOtherState() {
        // given – capture the original state
        String originalTag = null;
        int originalLineNumber = model.getLineNumber();
        boolean originalHandled = model.isHandled();
        boolean originalSkipped = model.isSkipped();
        String originalBodyText = model.getBodyText();
        List<Model> originalSubModels = model.getSubModels();
        // when
        model.setTag("newTag");
        // then – only the tag changes
        assertEquals("newTag", model.getTag(), "Tag should be updated to 'newTag'");
        assertEquals(originalLineNumber, model.getLineNumber(), "Line number must remain unchanged");
        assertEquals(originalHandled, model.isHandled(), "Handled flag must remain unchanged");
        assertEquals(originalSkipped, model.isSkipped(), "Skipped flag must remain unchanged");
        assertEquals(originalBodyText, model.getBodyText(), "bodyText must remain unchanged");
        assertEquals(originalSubModels.size(), model.getSubModels().size(), "Sub‑model collection size must remain unchanged");
    }

    /**
     * Parameterized test that checks the tag is stored exactly as supplied
     * and that all other model state stays untouched.
     *
     * @param inputTag   the value passed to {@code setTag}
     * @param expectedTag the value expected from {@code getTag}
     */
    @ParameterizedTest(name = "[setTag] tag=\"{0}\"")
    @MethodSource("provideSetTagValues")
    void setTag_variousValues(String inputTag, String expectedTag) {
        // capture original state before mutation
        int originalLineNumber = model.getLineNumber();
        boolean originalHandled = model.isHandled();
        boolean originalSkipped = model.isSkipped();
        String originalBodyText = model.getBodyText();
        List<Model> originalSubModels = model.getSubModels();
        // act
        model.setTag(inputTag);
        // assert tag value
        assertEquals(expectedTag, model.getTag(), () -> "Expected tag to be " + (expectedTag == null ? "null" : "\"" + expectedTag + "\""));
        // assert other state unchanged
        assertEquals(originalLineNumber, model.getLineNumber(), "Line number must remain unchanged");
        assertEquals(originalHandled, model.isHandled(), "Handled flag must remain unchanged");
        assertEquals(originalSkipped, model.isSkipped(), "Skipped flag must remain unchanged");
        assertEquals(originalBodyText, model.getBodyText(), "bodyText must remain unchanged");
        assertEquals(originalSubModels.size(), model.getSubModels().size(), "Sub‑model collection size must remain unchanged");
    }

    /**
     * Parameterized test that verifies whitespace is preserved exactly
     * and that no other model state is altered.
     *
     * @param inputTag    the whitespace string passed to {@code setTag}
     * @param expectedTag the exact string expected from {@code getTag}
     */
    @ParameterizedTest(name = "[setTag_whitespace] tag=\"{0}\"")
    @MethodSource("provideWhitespaceTagValues")
    void setTag_whitespaceValues(String inputTag, String expectedTag) {
        // capture original state before mutation
        int originalLineNumber = model.getLineNumber();
        boolean originalHandled = model.isHandled();
        boolean originalSkipped = model.isSkipped();
        String originalBodyText = model.getBodyText();
        List<Model> originalSubModels = model.getSubModels();
        // act
        model.setTag(inputTag);
        // assert that whitespace is preserved exactly
        assertEquals(expectedTag, model.getTag(), () -> "Expected tag to preserve whitespace: \"" + expectedTag + "\"");
        // assert other state unchanged
        assertEquals(originalLineNumber, model.getLineNumber(), "Line number must remain unchanged");
        assertEquals(originalHandled, model.isHandled(), "Handled flag must remain unchanged");
        assertEquals(originalSkipped, model.isSkipped(), "Skipped flag must remain unchanged");
        assertEquals(originalBodyText, model.getBodyText(), "bodyText must remain unchanged");
        assertEquals(originalSubModels.size(), model.getSubModels().size(), "Sub‑model collection size must remain unchanged");
    }
}
