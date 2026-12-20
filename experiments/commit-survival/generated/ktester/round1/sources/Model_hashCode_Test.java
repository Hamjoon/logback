package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Model_hashCode_Test {

    private Model modelA;

    private Model modelB;

    @BeforeEach
    void setupBeforeEach() {
        modelA = new Model();
        modelB = new Model();
        // common initial state
        modelA.setTag("root");
        modelA.setLineNumber(10);
        modelA.addText("some text");
        modelB.setTag("root");
        modelB.setLineNumber(10);
        modelB.addText("some text");
        // add identical sub‑models
        Model subA = new Model();
        subA.setTag("child");
        subA.setLineNumber(20);
        subA.addText("child text");
        Model subB = new Model();
        subB.setTag("child");
        subB.setLineNumber(20);
        subB.addText("child text");
        modelA.addSubModel(subA);
        modelB.addSubModel(subB);
    }

    /**
     * Sets the {@code bodyText} field via reflection because the public API
     * only allows appending text. This method is used for test cases that
     * need a {@code null} bodyText or a specific non‑null value.
     */
    private static void setBodyText(Model model, String bodyText) {
        try {
            Field f = Model.class.getDeclaredField("bodyText");
            f.setAccessible(true);
            f.set(model, bodyText);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a {@link Model} instance with the supplied field values.
     *
     * @param bodyText   the body text (may be {@code null})
     * @param tag        the tag (may be {@code null})
     * @param lineNumber the line number
     * @param subModels  list of sub‑models (may be empty but never {@code null})
     * @return a fully initialised {@link Model}
     */
    private static Model buildModel(String bodyText, String tag, int lineNumber, List<Model> subModels) {
        Model m = new Model();
        // set tag via public setter (accepts null)
        m.setTag(tag);
        // set line number via public setter
        m.setLineNumber(lineNumber);
        // set bodyText via reflection
        setBodyText(m, bodyText);
        // add sub‑models
        for (Model sub : subModels) {
            m.addSubModel(sub);
        }
        return m;
    }

    // ---------- basic scenarios ----------
    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// All fields non‑null, empty subModels
        Arguments.of(buildModel("text", "tag", 5, Collections.emptyList()), -1416889934, "All fields are non‑null: bodyText=\"text\", lineNumber=5, subModels empty, tag=\"tag\"."), // All reference fields null, lineNumber 0, empty subModels
        Arguments.of(buildModel(null, null, 0, Collections.emptyList()), 923552, "All reference fields are null and lineNumber is 0."));
    }

    // ---------- mixed nulls ----------
    private static Stream<Arguments> mixedNullsProvider() {
        return Stream.of(// bodyText non‑null, tag null
        Arguments.of(buildModel("abc", null, 123, Collections.emptyList()), -1423443527, "bodyText=\"abc\", tag=null, lineNumber=123, subModels empty."), // bodyText null, tag non‑null
        Arguments.of(buildModel(null, "xyz", 0, Collections.emptyList()), 1042745, "bodyText=null, tag=\"xyz\", lineNumber=0, subModels empty."));
    }

    // ---------- subModels variations ----------
    private static Stream<Arguments> subModelsVariationsProvider() {
        // Helper to create a simple child model with given bodyText (tag and lineNumber left null/0)
        java.util.function.Function<String, Model> childFactory = txt -> {
            Model child = new Model();
            setBodyText(child, txt);
            // keep tag null, lineNumber 0
            return child;
        };
        // 1. One sub‑model (empty Model) – parent has bodyText/tag/lineNumber set
        Model parent1 = buildModel("parent", "p", 10, // empty child (all defaults)
        Collections.singletonList(new Model()));
        // 2. Two sub‑models "a", "b" – all other fields null
        Model parent2 = buildModel(null, null, 0, Arrays.asList(childFactory.apply("a"), childFactory.apply("b")));
        // 3. Same two sub‑models but reversed order
        Model parent3 = buildModel(null, null, 0, Arrays.asList(childFactory.apply("b"), childFactory.apply("a")));
        return Stream.of(Arguments.of(parent1, 2099797170, "Non‑empty subModels list containing one empty Model. Parent: bodyText=\"parent\", tag=\"p\", lineNumber=10."), Arguments.of(parent2, -510317695, "subModels list with two elements (\"a\" then \"b\"), all other fields null."), Arguments.of(parent3, -482612065, "subModels list with two elements (\"b\" then \"a\"), all other fields null."));
    }

    // ---------- lineNumber edge cases ----------
    private static Stream<Arguments> lineNumberEdgeCasesProvider() {
        return Stream.of(Arguments.of(buildModel(null, null, -1, Collections.emptyList()), 922591, "lineNumber=-1, all reference fields null, subModels empty."), Arguments.of(buildModel(null, null, Integer.MAX_VALUE, Collections.emptyList()), -2146561057, "lineNumber=Integer.MAX_VALUE, all reference fields null, subModels empty."));
    }

    @Test
    void hashCode_isConsistentAcrossMultipleCalls() {
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(first, third, "hashCode should be consistent across calls");
    }

    @Test
    void equalModels_haveSameHashCode() {
        // Model#equals is expected to compare the same fields used in hashCode().
        assertEquals(modelA, modelB, "Models with identical state should be equal");
        assertEquals(modelA.hashCode(), modelB.hashCode(), "Equal models must return the same hash code");
    }

    @Test
    void differentTagChangesHashCode() {
        modelB.setTag("differentTag");
        assertNotEquals(modelA, modelB, "Models should not be equal after tag change");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing tag must affect hash code");
    }

    @Test
    void differentBodyTextChangesHashCode() {
        modelB.addText("additional text");
        assertNotEquals(modelA, modelB, "Models should not be equal after body text change");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing body text must affect hash code");
    }

    @Test
    void differentLineNumberChangesHashCode() {
        modelB.setLineNumber(999);
        assertNotEquals(modelA, modelB, "Models should not be equal after line number change");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing line number must affect hash code");
    }

    @Test
    void differentSubModelsChangeHashCode() {
        Model extraSub = new Model();
        extraSub.setTag("extra");
        extraSub.setLineNumber(30);
        extraSub.addText("extra text");
        modelB.addSubModel(extraSub);
        assertNotEquals(modelA, modelB, "Models should not be equal after sub‑model change");
        assertNotEquals(modelA.hashCode(), modelB.hashCode(), "Changing sub‑models must affect hash code");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicScenariosProvider")
    void hashCode_basicScenarios(Model model, int expectedHash, String description) {
        assertEquals(expectedHash, model.hashCode(), () -> "Hash code mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mixedNullsProvider")
    void hashCode_mixedNulls(Model model, int expectedHash, String description) {
        assertEquals(expectedHash, model.hashCode(), () -> "Hash code mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("subModelsVariationsProvider")
    void hashCode_subModelsVariations(Model model, int expectedHash, String description) {
        assertEquals(expectedHash, model.hashCode(), () -> "Hash code mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("lineNumberEdgeCasesProvider")
    void hashCode_lineNumberEdgeCases(Model model, int expectedHash, String description) {
        assertEquals(expectedHash, model.hashCode(), () -> "Hash code mismatch for scenario: " + description);
    }

    @Test
    void hashCode_directCyclicReference_throwsStackOverflowError() {
        Model parent = new Model();
        Model child = new Model();
        // create a two‑node cycle: parent -> child -> parent
        parent.addSubModel(child);
        child.addSubModel(parent);
        assertThrows(StackOverflowError.class, parent::hashCode, "Direct cyclic reference should cause StackOverflowError");
    }

    @Test
    void hashCode_selfReference_throwsStackOverflowError() {
        Model self = new Model();
        // self‑reference
        self.addSubModel(self);
        assertThrows(StackOverflowError.class, self::hashCode, "Self‑reference should cause StackOverflowError");
    }
}