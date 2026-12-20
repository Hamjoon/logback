package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_hashCode_Test {

    private Model baseModel;

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh Model instance for each test.
        baseModel = new Model();
        baseModel.setTag("testTag");
        baseModel.addText("some body text");
        baseModel.setLineNumber(42);
        // Add a simple sub‑model to exercise the List field.
        Model sub = new Model();
        sub.setTag("subTag");
        sub.addText("sub body");
        sub.setLineNumber(1);
        baseModel.addSubModel(sub);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the Model instances are garbage‑collected.
        baseModel = null;
    }

    /**
     * Helper to compute the expected hash code using the same algorithm as {@link Model#hashCode()}.
     * This method mirrors the implementation but operates on a supplied Model instance.
     */
    private int expectedHashCode(Model m) {
        return Objects.hash(m.getBodyText(), m.getLineNumber(), m.getSubModels(), m.getTag());
    }

    /**
     * Computes the expected hash code using the same algorithm as
     * {@link Model#hashCode()}. This mirrors the implementation but operates
     * on the supplied values directly, allowing us to compare against the
     * actual result without hard‑coding the numeric value (except where the
     * specification explicitly provides it).
     */
    private static int expectedHash(Object bodyText, int lineNumber, List<Model> subModels, Object tag) {
        return Objects.hash(bodyText, lineNumber, subModels, tag);
    }

    /**
     * Uses reflection to set the private {@code subModels} field of a
     * {@link Model} instance to the supplied value (which may be {@code null}).
     */
    private static void setSubModelsViaReflection(Model model, List<Model> value) {
        try {
            Field f = Model.class.getDeclaredField("subModels");
            f.setAccessible(true);
            f.set(model, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("hashCode is consistent across multiple calls")
    void hashCode_isConsistent() {
        int first = baseModel.hashCode();
        int second = baseModel.hashCode();
        int third = baseModel.hashCode();
        assertEquals(first, second, "hashCode should be stable across calls");
        assertEquals(first, third, "hashCode should be stable across calls");
    }

    @Test
    @DisplayName("Equal models have identical hash codes")
    void equalModels_haveSameHashCode() {
        // Duplicate the base model using the public static method.
        Model duplicate = Model.duplicate(baseModel);
        // The duplicate should be equal according to equals().
        assertEquals(baseModel, duplicate, "Duplicate model should be equal to the original");
        // Therefore their hash codes must also be equal.
        assertEquals(baseModel.hashCode(), duplicate.hashCode(), "Equal objects must have the same hash code");
    }

    @Test
    @DisplayName("Changing tag changes hash code")
    void changingTag_changesHashCode() {
        Model altered = Model.duplicate(baseModel);
        altered.setTag("differentTag");
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "Changing the tag should affect the hash code");
    }

    @Test
    @DisplayName("Changing bodyText changes hash code")
    void changingBodyText_changesHashCode() {
        Model altered = Model.duplicate(baseModel);
        altered.addText(" additional text");
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "Changing the body text should affect the hash code");
    }

    @Test
    @DisplayName("Changing lineNumber changes hash code")
    void changingLineNumber_changesHashCode() {
        Model altered = Model.duplicate(baseModel);
        altered.setLineNumber(999);
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "Changing the line number should affect the hash code");
    }

    @Test
    @DisplayName("Changing subModels list changes hash code")
    void changingSubModels_changesHashCode() {
        Model altered = Model.duplicate(baseModel);
        // Remove the existing sub‑model and add a different one.
        altered.getSubModels().clear();
        Model newSub = new Model();
        newSub.setTag("newSubTag");
        newSub.addText("new sub body");
        newSub.setLineNumber(2);
        altered.addSubModel(newSub);
        assertNotEquals(baseModel.hashCode(), altered.hashCode(), "Modifying the subModels list should affect the hash code");
    }

    @Test
    @DisplayName("hashCode matches the Objects.hash implementation")
    void hashCode_matchesObjectsHashImplementation() {
        int expected = expectedHashCode(baseModel);
        assertEquals(expected, baseModel.hashCode(), "hashCode should be computed via Objects.hash(bodyText, lineNumber, subModels, tag)");
    }

    @Test
    @DisplayName("hashCode with default (null/zero) fields")
    void hashCode_defaultFields() {
        // all fields at their default values
        Model m = new Model();
        int expected = expectedHash(null, 0, Collections.emptyList(), null);
        assertEquals(923552, expected, "Pre‑computed expected value from spec");
        assertEquals(923552, m.hashCode(), "Hash code for a freshly constructed Model must match spec");
        assertEquals(expected, m.hashCode(), "Hash code should equal Objects.hash(null,0,emptyList,null)");
    }

    @Test
    @DisplayName("hashCode with non‑null simple fields (no sub‑models)")
    void hashCode_nonNullSimpleFields() {
        Model m = new Model();
        m.addText("hello");
        m.setLineNumber(5);
        m.setTag("tag1");
        // subModels remains empty
        int expected = expectedHash("hello", 5, Collections.emptyList(), "tag1");
        assertEquals(-788284374, expected, "Pre‑computed expected value from spec");
        assertEquals(expected, m.hashCode(), "Hash code must match Objects.hash for the given simple fields");
    }

    @Test
    @DisplayName("hashCode with a single sub‑model")
    void hashCode_singleSubModel() {
        // child model
        Model child = new Model();
        child.addText("child");
        child.setLineNumber(2);
        child.setTag("c");
        // parent model
        Model parent = new Model();
        parent.addText("parent");
        parent.setLineNumber(1);
        parent.setTag("p");
        parent.addSubModel(child);
        List<Model> subList = Collections.singletonList(child);
        int expected = expectedHash("parent", 1, subList, "p");
        assertEquals(expected, parent.hashCode(), "Hash code must incorporate the single sub‑model correctly");
    }

    @Test
    @DisplayName("hashCode with multiple sub‑models (order matters)")
    void hashCode_multipleSubModels() {
        Model child1 = new Model();
        child1.addText("c1");
        child1.setLineNumber(1);
        child1.setTag("t1");
        Model child2 = new Model();
        child2.addText("c2");
        child2.setLineNumber(2);
        child2.setTag("t2");
        Model parent = new Model();
        parent.addText("parentMulti");
        parent.setLineNumber(10);
        parent.setTag("pMulti");
        parent.addSubModel(child1);
        parent.addSubModel(child2);
        List<Model> subList = Arrays.asList(child1, child2);
        int expected = expectedHash("parentMulti", 10, subList, "pMulti");
        assertEquals(expected, parent.hashCode(), "Hash code must reflect list order of sub‑models");
    }

    @Test
    @DisplayName("hashCode with duplicate sub‑model references")
    void hashCode_duplicateSubModelReferences() {
        Model sharedChild = new Model();
        sharedChild.addText("dupChild");
        sharedChild.setLineNumber(3);
        sharedChild.setTag("dc");
        Model parent = new Model();
        parent.addText("dupParent");
        parent.setLineNumber(5);
        parent.setTag("dupTag");
        // add the same instance twice
        parent.addSubModel(sharedChild);
        parent.addSubModel(sharedChild);
        List<Model> subList = Collections.nCopies(2, sharedChild);
        int expected = expectedHash("dupParent", 5, subList, "dupTag");
        assertEquals(expected, parent.hashCode(), "Hash code must treat duplicate references as distinct list entries");
    }

    @Test
    @DisplayName("hashCode with null element in subModels list")
    void hashCode_nullElementInSubModels() {
        Model parent = new Model();
        parent.addText("nullElem");
        parent.setLineNumber(3);
        parent.setTag("nullTag");
        // directly manipulate the list to contain a null entry
        parent.getSubModels().add(null);
        List<Model> subList = Collections.singletonList(null);
        int expected = expectedHash("nullElem", 3, subList, "nullTag");
        assertEquals(expected, parent.hashCode(), "Hash code must handle null elements inside the subModels list");
    }

    @Test
    @DisplayName("hashCode with special Unicode characters")
    void hashCode_specialCharacters() {
        Model m = new Model();
        // Japanese greeting
        m.addText("こんにちは");
        m.setLineNumber(42);
        // emojis
        m.setTag("🚀✨");
        int expected = expectedHash("こんにちは", 42, Collections.emptyList(), "🚀✨");
        assertEquals(expected, m.hashCode(), "Hash code must correctly process Unicode characters");
    }

    @Test
    @DisplayName("hashCode with negative lineNumber")
    void hashCode_negativeLineNumber() {
        Model m = new Model();
        m.addText("negLine");
        m.setLineNumber(-15);
        m.setTag("negTag");
        int expected = expectedHash("negLine", -15, Collections.emptyList(), "negTag");
        assertEquals(expected, m.hashCode(), "Hash code must incorporate negative line numbers correctly");
    }

    @Test
    @DisplayName("hashCode with null subModels list (via reflection)")
    void hashCode_nullSubModelsViaReflection() {
        Model m = new Model();
        m.addText("body");
        m.setLineNumber(7);
        m.setTag("tag");
        // Force subModels to null
        setSubModelsViaReflection(m, null);
        int expected = expectedHash("body", 7, null, "tag");
        assertEquals(expected, m.hashCode(), "hashCode should tolerate a null subModels field without NPE");
    }

    @Test
    @DisplayName("hashCode consistency (multiple calls)")
    void hashCode_consistencyMultipleCalls() {
        Model m = new Model();
        m.addText("repeat");
        m.setLineNumber(10);
        m.setTag("r");
        int first = m.hashCode();
        int second = m.hashCode();
        int third = m.hashCode();
        assertEquals(first, second, "hashCode must be stable across calls");
        assertEquals(first, third, "hashCode must be stable across calls");
    }

    @Test
    @DisplayName("hashCode changes after subModels mutation")
    void hashCode_changesAfterSubModelMutation() {
        Model m = new Model();
        m.addText("mutable");
        m.setLineNumber(7);
        m.setTag("m");
        int before = m.hashCode();
        Model newSub = new Model();
        newSub.addText("new");
        newSub.setLineNumber(1);
        newSub.setTag("n");
        m.addSubModel(newSub);
        int after = m.hashCode();
        assertNotEquals(before, after, "Hash code must reflect the updated subModels list");
    }

    @Test
    @DisplayName("Equal models have identical hash codes (duplicate via API)")
    void hashCode_equalModelsIdenticalHash() {
        Model a = new Model();
        a.addText("same");
        a.setLineNumber(3);
        a.setTag("eq");
        Model b = Model.duplicate(a);
        assertEquals(a, b, "Duplicate models should be equal");
        assertEquals(a.hashCode(), b.hashCode(), "Equal objects must have identical hash codes");
    }

    @Test
    @DisplayName("Unequal models may have different hash codes")
    void hashCode_unequalModelsPotentiallyDifferentHash() {
        Model a = new Model();
        a.addText("same");
        a.setLineNumber(3);
        a.setTag("eq");
        Model b = new Model();
        b.addText("same");
        // different lineNumber
        b.setLineNumber(4);
        b.setTag("eq");
        assertNotEquals(a, b, "Models with different line numbers are not equal");
        // The contract does not require different hash codes, but they are
        // highly likely to differ; we assert that they are not equal in this
        // concrete implementation.
        assertNotEquals(a.hashCode(), b.hashCode(), "Unequal models should produce different hash codes in this implementation");
    }
}