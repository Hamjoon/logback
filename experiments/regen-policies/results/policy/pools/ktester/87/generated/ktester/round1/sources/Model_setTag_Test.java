package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_setTag_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        model = null;
    }

    /**
     * Supplies the three test cases described in the JSON specification:
     * <ul>
     *   <li>regular non‑empty string</li>
     *   <li>empty string</li>
     *   <li>null value</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterised test
     */
    private static Stream<Arguments> provideTagValues() {
        return Stream.of(// regular string
        Arguments.of("header", "header"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("setTag should store the provided tag")
    void setTagStoresProvidedValue() {
        // given
        String expectedTag = "configuration";
        // when
        model.setTag(expectedTag);
        // then
        assertEquals(expectedTag, model.getTag(), "The tag retrieved via getTag() should match the value set by setTag()");
    }

    @Test
    @DisplayName("setTag should allow null values")
    void setTagAcceptsNull() {
        // given
        String expectedTag = null;
        // when
        model.setTag(expectedTag);
        // then
        assertNull(model.getTag(), "The tag should be null after calling setTag(null)");
    }

    @Test
    @DisplayName("setTag should not modify other Model state")
    void setTagDoesNotAffectOtherFields() {
        // given
        model.addText("some body");
        model.setLineNumber(42);
        model.addSubModel(new Model());
        String originalBody = model.getBodyText();
        int originalLineNumber = model.getLineNumber();
        int originalSubModelCount = model.getSubModels().size();
        // when
        model.setTag("newTag");
        // then
        assertAll("verify unchanged fields", () -> assertEquals(originalBody, model.getBodyText(), "Body text must remain unchanged after setTag"), () -> assertEquals(originalLineNumber, model.getLineNumber(), "Line number must remain unchanged after setTag"), () -> assertEquals(originalSubModelCount, model.getSubModels().size(), "Sub‑model collection size must remain unchanged after setTag"), () -> assertEquals("newTag", model.getTag(), "Tag must be updated to the new value"));
    }

    /**
     * Verifies that {@code setTag} stores the supplied value (regular, empty or null)
     * and that no other fields of the model are modified.
     *
     * @param inputTag   the tag value passed to {@code setTag}
     * @param expectedTag the expected value returned by {@code getTag}
     */
    @ParameterizedTest(name = "[{index}] setTag(\"{0}\") → expected tag: {1}")
    @MethodSource("provideTagValues")
    @DisplayName("setTag - basic functionality (regular, empty, null)")
    void setTagBasicFunctionality(String inputTag, String expectedTag) {
        // ----- given -------------------------------------------------------
        // Populate other mutable fields so we can verify they stay untouched.
        model.addText("initial body");
        model.setLineNumber(123);
        Model child = new Model();
        child.setTag("childTag");
        model.addSubModel(child);
        String originalBody = model.getBodyText();
        int originalLineNumber = model.getLineNumber();
        int originalSubModelCount = model.getSubModels().size();
        // ----- when --------------------------------------------------------
        model.setTag(inputTag);
        // ----- then --------------------------------------------------------
        assertAll("verify setTag effects", () -> assertEquals(expectedTag, model.getTag(), "The tag retrieved via getTag() should match the value set by setTag()"), () -> assertEquals(originalBody, model.getBodyText(), "Body text must remain unchanged after setTag"), () -> assertEquals(originalLineNumber, model.getLineNumber(), "Line number must remain unchanged after setTag"), () -> assertEquals(originalSubModelCount, model.getSubModels().size(), "Sub‑model collection size must remain unchanged after setTag"));
    }
}
