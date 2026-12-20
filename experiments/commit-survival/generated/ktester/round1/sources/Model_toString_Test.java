package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Stream;

class Model_toString_Test {

    private Model model;

    /**
     * Simple concrete subclass of {@link Model} used for name‑handling tests.
     */
    static class SubModel extends Model {
        // No additional behaviour – we only care about the class name.
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    /**
     * Builds the expected {@code toString()} representation for a given model.
     *
     * @param m   the model instance
     * @return the expected string
     */
    private static String expectedString(Model m) {
        return m.getClass().getSimpleName() + " [tag=" + m.getTag() + ", bodyText=" + m.getBodyText() + ", id=" + m.hashCode() + "]";
    }

    /**
     * Creates a fresh instance of the supplied {@link Model} subclass.
     *
     * @param clazz concrete subclass of {@link Model}
     * @return new instance
     */
    private static Model newInstance(Class<? extends Model> clazz) {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Supplies test data for the parameterized {@code toString} tests.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>tag value (may be {@code null})</li>
     *   <li>bodyText value (may be {@code null})</li>
     *   <li>concrete {@link Model} subclass to instantiate</li>
     *   <li>description – only used for readability in the test name</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> toStringProvider() {
        return Stream.of(// Standard values
        org.junit.jupiter.params.provider.Arguments.of("INFO", "Hello", Model.class, "Standard values"), // Null fields
        org.junit.jupiter.params.provider.Arguments.of(null, null, Model.class, "Null fields"), // Empty tag, non‑empty bodyText
        org.junit.jupiter.params.provider.Arguments.of("", "nonEmpty", Model.class, "Empty tag, non‑empty bodyText"), // Special characters
        org.junit.jupiter.params.provider.Arguments.of("Tag\nLine", "Body\tTab", Model.class, "Special characters in fields"), // Empty tag and empty bodyText
        org.junit.jupiter.params.provider.Arguments.of("", "", Model.class, "Empty tag and empty bodyText"), // Non‑empty tag, empty bodyText
        org.junit.jupiter.params.provider.Arguments.of("INFO", "", Model.class, "Non‑empty tag, empty bodyText"), // Whitespace‑only fields
        org.junit.jupiter.params.provider.Arguments.of("   ", "\t", Model.class, "Whitespace‑only fields"), // Unicode characters
        org.junit.jupiter.params.provider.Arguments.of("😀🚀", "漢字テスト", Model.class, "Unicode characters in fields"), // Very long strings (58 chars each)
        org.junit.jupiter.params.provider.Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", Model.class, "Very long strings"), // Subclass name handling
        org.junit.jupiter.params.provider.Arguments.of("sub", "text", SubModel.class, "Subclass name handling"));
    }

    @Test
    void toString_withNonNullTagAndBodyText_returnsExpectedFormat() {
        // given
        String expectedTag = "sampleTag";
        String expectedBody = "sampleBody";
        model.setTag(expectedTag);
        // adds bodyText
        model.addText(expectedBody);
        // when
        String actual = model.toString();
        // then
        String expected = model.getClass().getSimpleName() + " [tag=" + expectedTag + ", bodyText=" + expectedBody + ", id=" + model.hashCode() + "]";
        assertEquals(expected, actual);
    }

    @Test
    void toString_withNullTagAndBodyText_returnsExpectedFormat() {
        // given
        // leave tag and bodyText as null (default)
        // when
        String actual = model.toString();
        // then
        String expected = model.getClass().getSimpleName() + " [tag=null" + ", bodyText=null" + ", id=" + model.hashCode() + "]";
        assertEquals(expected, actual);
    }

    @Test
    void toString_isConsistentAcrossMultipleCalls() {
        // given
        model.setTag("tag");
        model.addText("text");
        // when
        String first = model.toString();
        String second = model.toString();
        // then
        assertEquals(first, second, "toString should return the same value on subsequent calls");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("toStringProvider")
    void toString_variousScenarios(String tag, String bodyText, Class<? extends Model> clazz, String description) {
        // given
        Model m = newInstance(clazz);
        m.setTag(tag);
        if (bodyText != null) {
            m.addText(bodyText);
        } else {
            // leave bodyText as null – Model.addText would turn it into a non‑null string
        }
        // when
        String actual = m.toString();
        // then
        String expected = expectedString(m);
        assertEquals(expected, actual, () -> "toString output mismatch for case: " + description);
    }

    @Test
    void toString_unchangedAfterMarkAsHandled() {
        // given
        model.setTag("INFO");
        model.addText("Hello");
        String before = model.toString();
        // when
        // state change that toString() does not depend on
        model.markAsHandled();
        String after = model.toString();
        // then
        assertEquals(before, after, "toString must remain unchanged after markAsHandled()");
    }

    @Test
    void toString_ignoresSubModels() {
        // given
        model.setTag("INFO");
        model.addText("Hello");
        Model child = new Model();
        child.setTag("child");
        child.addText("childBody");
        // add a sub‑model
        model.addSubModel(child);
        // when
        String actual = model.toString();
        // then
        String expected = expectedString(model);
        assertEquals(expected, actual, "toString should not include information from sub‑models");
    }

    @Test
    void toString_anonymousSubclassUsesRuntimeSimpleName() {
        // given – anonymous subclass of Model
        Model anonymous = new Model() {
        };
        anonymous.setTag("sub");
        anonymous.addText("text");
        // when
        String actual = anonymous.toString();
        // then
        String expected = anonymous.getClass().getSimpleName() + " [tag=sub, bodyText=text, id=" + anonymous.hashCode() + "]";
        assertEquals(expected, actual, "toString must use the simple name of the anonymous subclass (e.g., Model$1)");
    }
}
