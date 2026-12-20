package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class Model_equals_Test {

    /**
     * Provides a stream of arguments representing each JSON test case.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a human‑readable description (used as the assertion message)</li>
     *   <li>the left‑hand {@link Model} instance (the one on which {@code equals} is invoked)</li>
     *   <li>the right‑hand {@link Model} instance (the argument to {@code equals})</li>
     *   <li>the expected boolean result</li>
     * </ul>
     */
    private static Stream<Arguments> provideEqualsCases() {
        return Stream.of(// --- simple clone (all fields equal, empty sub‑models) ---
        Arguments.of("simple clone – identical fields", createBaseModel(), createBaseModel(), true), // --- bodyText difference ---
        Arguments.of("different bodyText", modelWithBody("foo"), modelWithBody("bar"), false), // --- lineNumber difference ---
        Arguments.of("different lineNumber", modelWithLine(10), modelWithLine(20), false), // --- tag difference ---
        Arguments.of("different tag", modelWithTag("first"), modelWithTag("second"), false), // --- null vs non‑null bodyText ---
        Arguments.of("null bodyText vs non‑null", modelWithBody(null), modelWithBody("notNull"), false), // --- null vs non‑null tag ---
        Arguments.of("null tag vs non‑null", modelWithTag(null), modelWithTag("tag"), false), // --- both tags and bodies null ---
        Arguments.of("both tags & bodies null", modelWithTagAndBody(null, null), modelWithTagAndBody(null, null), true), // --- sub‑models equal, same order ---
        Arguments.of("same sub‑models, same order", modelWithSubModelsOrdered(), modelWithSubModelsOrdered(), true), // --- sub‑models same elements, different order ---
        Arguments.of("same sub‑models, different order", modelWithSubModelsOrdered(), modelWithSubModelsReordered(), false), // --- sub‑model size mismatch ---
        Arguments.of("size mismatch (empty vs one sub‑model)", new Model(), modelWithOneSubModel(), false), // --- nested sub‑model inequality ---
        Arguments.of("nested sub‑model differs", modelWithNestedDifference(), modelWithNestedDifferenceAltered(), false));
    }

    /**
     * Creates a fresh Model with default values (null tag/body, lineNumber = 0, empty sub‑models).
     */
    private static Model createBaseModel() {
        Model m = new Model();
        // leave all fields at their defaults – this matches the "simple clone" case
        return m;
    }

    /**
     * Model with a specific bodyText (tag and lineNumber stay default).
     */
    private static Model modelWithBody(String body) {
        Model m = new Model();
        if (body != null) {
            m.addText(body);
        }
        return m;
    }

    /**
     * Model with a specific lineNumber (other fields default).
     */
    private static Model modelWithLine(int line) {
        Model m = new Model();
        m.setLineNumber(line);
        return m;
    }

    /**
     * Model with a specific tag (other fields default).
     */
    private static Model modelWithTag(String tag) {
        Model m = new Model();
        if (tag != null) {
            m.setTag(tag);
        }
        return m;
    }

    /**
     * Model with both tag and bodyText set (or null).
     */
    private static Model modelWithTagAndBody(String tag, String body) {
        Model m = new Model();
        if (tag != null) {
            m.setTag(tag);
        }
        if (body != null) {
            m.addText(body);
        }
        return m;
    }

    /**
     * Returns a Model containing two sub‑models in the order childA, childB.
     */
    private static Model modelWithSubModelsOrdered() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.addText("parentBody");
        parent.setLineNumber(1);
        Model childA = new Model();
        childA.setTag("childA");
        childA.addText("A");
        childA.setLineNumber(2);
        Model childB = new Model();
        childB.setTag("childB");
        childB.addText("B");
        childB.setLineNumber(3);
        parent.addSubModel(childA);
        parent.addSubModel(childB);
        return parent;
    }

    /**
     * Returns a Model containing the same two sub‑models but in reverse order.
     */
    private static Model modelWithSubModelsReordered() {
        Model parent = new Model();
        parent.setTag("parent");
        parent.addText("parentBody");
        parent.setLineNumber(1);
        Model childA = new Model();
        childA.setTag("childA");
        childA.addText("A");
        childA.setLineNumber(2);
        Model childB = new Model();
        childB.setTag("childB");
        childB.addText("B");
        childB.setLineNumber(3);
        // reversed order
        parent.addSubModel(childB);
        parent.addSubModel(childA);
        return parent;
    }

    /**
     * Returns a Model that has exactly one sub‑model.
     */
    private static Model modelWithOneSubModel() {
        Model parent = new Model();
        Model child = new Model();
        child.setTag("onlyChild");
        parent.addSubModel(child);
        return parent;
    }

    /**
     * Top‑level models are identical; a nested sub‑model differs in its tag.
     */
    private static Model modelWithNestedDifference() {
        Model root = new Model();
        root.setTag("root");
        root.addText("rootBody");
        root.setLineNumber(0);
        Model level1 = new Model();
        level1.setTag("level1");
        level1.addText("lvl1Body");
        level1.setLineNumber(1);
        Model level2 = new Model();
        level2.setTag("sameTag");
        level2.addText("lvl2Body");
        level2.setLineNumber(2);
        level1.addSubModel(level2);
        root.addSubModel(level1);
        return root;
    }

    /**
     * Same structure as {@link #modelWithNestedDifference()} but the deepest sub‑model has a different tag.
     */
    private static Model modelWithNestedDifferenceAltered() {
        Model root = new Model();
        root.setTag("root");
        root.addText("rootBody");
        root.setLineNumber(0);
        Model level1 = new Model();
        level1.setTag("level1");
        level1.addText("lvl1Body");
        level1.setLineNumber(1);
        Model level2 = new Model();
        // <-- different tag makes equality fail
        level2.setTag("differentTag");
        level2.addText("lvl2Body");
        level2.setLineNumber(2);
        level1.addSubModel(level2);
        root.addSubModel(level1);
        return root;
    }

    @Test
    @DisplayName("equals should be true for the same instance (reflexivity)")
    void equalsSameInstance() {
        Model model = new Model();
        assertTrue(model.equals(model), "Model must be equal to itself");
    }

    @Test
    @DisplayName("equals should return false when compared with null")
    void equalsNull() {
        Model model = new Model();
        assertFalse(model.equals(null), "Model must not be equal to null");
    }

    @Test
    @DisplayName("equals should return false when compared with an object of another class")
    void equalsDifferentClass() {
        Model model = new Model();
        String other = "I am not a Model";
        assertFalse(model.equals(other), "Model must not be equal to an object of a different class");
    }

    @Test
    @DisplayName("equals should be true when all fields match")
    void equalsAllFieldsMatch() {
        Model parent1 = new Model();
        parent1.setTag("parent");
        parent1.addText("parent body");
        parent1.setLineNumber(10);
        Model child1 = new Model();
        child1.setTag("child");
        child1.addText("child body");
        child1.setLineNumber(20);
        parent1.addSubModel(child1);
        Model parent2 = new Model();
        parent2.setTag("parent");
        parent2.addText("parent body");
        parent2.setLineNumber(10);
        Model child2 = new Model();
        child2.setTag("child");
        child2.addText("child body");
        child2.setLineNumber(20);
        parent2.addSubModel(child2);
        assertTrue(parent1.equals(parent2), "Models with identical state must be equal");
        // Symmetry check
        assertTrue(parent2.equals(parent1), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals should be false when tags differ")
    void equalsDifferentTag() {
        Model m1 = new Model();
        m1.setTag("tag1");
        Model m2 = new Model();
        m2.setTag("tag2");
        assertFalse(m1.equals(m2), "Models with different tags must not be equal");
    }

    @Test
    @DisplayName("equals should be false when body texts differ")
    void equalsDifferentBodyText() {
        Model m1 = new Model();
        m1.addText("body1");
        Model m2 = new Model();
        m2.addText("body2");
        assertFalse(m1.equals(m2), "Models with different body texts must not be equal");
    }

    @Test
    @DisplayName("equals should be false when line numbers differ")
    void equalsDifferentLineNumber() {
        Model m1 = new Model();
        m1.setLineNumber(1);
        Model m2 = new Model();
        m2.setLineNumber(2);
        assertFalse(m1.equals(m2), "Models with different line numbers must not be equal");
    }

    @Test
    @DisplayName("equals should be false when sub‑model lists differ")
    void equalsDifferentSubModels() {
        Model parent1 = new Model();
        parent1.setTag("parent");
        parent1.addText("body");
        parent1.setLineNumber(5);
        Model child1 = new Model();
        child1.setTag("child1");
        parent1.addSubModel(child1);
        Model parent2 = new Model();
        parent2.setTag("parent");
        parent2.addText("body");
        parent2.setLineNumber(5);
        Model child2 = new Model();
        // different tag -> different sub‑model
        child2.setTag("child2");
        parent2.addSubModel(child2);
        assertFalse(parent1.equals(parent2), "Models with different sub‑models must not be equal");
    }

    @Test
    @DisplayName("equals should be true when both sub‑model lists are empty")
    void equalsBothEmptySubModels() {
        Model m1 = new Model();
        Model m2 = new Model();
        // No sub‑models added to either instance
        assertTrue(m1.equals(m2), "Models with empty sub‑model lists and default fields should be equal");
    }

    @Test
    @DisplayName("equals should be false when one sub‑model list is empty and the other is not")
    void equalsOneEmptySubModels() {
        Model m1 = new Model();
        Model child = new Model();
        // m1 has a sub‑model
        m1.addSubModel(child);
        // m2 has none
        Model m2 = new Model();
        assertFalse(m1.equals(m2), "Models differing in presence of sub‑models must not be equal");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideEqualsCases")
    void equalsParameterized(String description, Model left, Model right, boolean expected) {
        assertEquals(expected, left.equals(right), description);
        // also verify symmetry when expected is true (false symmetry is already implied by equals contract)
        if (expected) {
            assertEquals(expected, right.equals(left), "Symmetry check: " + description);
        }
    }
}
