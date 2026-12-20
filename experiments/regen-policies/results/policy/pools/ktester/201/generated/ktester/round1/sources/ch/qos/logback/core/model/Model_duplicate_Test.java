package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_duplicate_Test {

    /**
     * Simple concrete subclass used only for testing.
     */
    static class TestModel extends Model {

        TestModel() {
            super();
        }

        TestModel(String tag, String bodyText, int lineNumber) {
            super();
            setTag(tag);
            addText(bodyText);
            setLineNumber(lineNumber);
        }

        /**
         * Create a new instance of the same concrete type.
         */
        @Override
        protected Model makeNewInstance() {
            return new TestModel();
        }

        /**
         * Copy the relevant state from {@code that} into {@code this}.
         * Only the fields that are visible through the public API are copied,
         * because the private fields of {@code Model} are not accessible.
         */
        @Override
        protected void mirror(Model that) {
            // copy the public properties
            setTag(that.getTag());
            addText(that.getBodyText());
            setLineNumber(that.getLineNumber());
            // copy handled / skipped flags using the public API
            if (that.isHandled()) {
                this.markAsHandled();
            }
            if (that.isSkipped()) {
                this.markAsSkipped();
            }
        }
    }

    /**
     * Subclass whose {@code makeNewInstance()} returns {@code null}.
     */
    static class MakeNewInstanceNullModel extends Model {

        MakeNewInstanceNullModel(String tag, String bodyText, int lineNumber) {
            super();
            setTag(tag);
            addText(bodyText);
            setLineNumber(lineNumber);
        }

        @Override
        protected Model makeNewInstance() {
            // deliberately break the contract
            return null;
        }

        @Override
        protected void mirror(Model that) {
            // No‑op – not reached in the failing test
        }
    }

    /**
     * Subclass whose {@code mirror(Model)} throws an {@code IllegalStateException}.
     */
    static class MirrorExceptionModel extends Model {

        MirrorExceptionModel(String tag, String bodyText, int lineNumber) {
            super();
            setTag(tag);
            addText(bodyText);
            setLineNumber(lineNumber);
        }

        @Override
        protected Model makeNewInstance() {
            return new MirrorExceptionModel(null, null, 0);
        }

        @Override
        protected void mirror(Model that) {
            throw new IllegalStateException("forced exception from mirror");
        }
    }

    private static Stream<Arguments> simpleModelProvider() {
        TestModel normal = new TestModel("root", "root body", 1);
        TestModel nullFields = new TestModel(null, null, 0);
        return Stream.of(Arguments.of("All fields populated", normal), Arguments.of("Optional fields null", nullFields));
    }

    @Test
    void duplicate_simpleModel_copiesAllProperties() {
        // GIVEN a model with a few simple properties set
        TestModel original = new TestModel("rootTag", "rootBody", 42);
        original.markAsHandled();
        // WHEN we duplicate it
        Model copy = Model.duplicate(original);
        // THEN the copy is a different instance but equal in state
        assertNotSame(original, copy, "duplicate should return a new instance");
        assertEquals(original.getTag(), copy.getTag(), "tag should be copied");
        assertEquals(original.getBodyText(), copy.getBodyText(), "body text should be copied");
        assertEquals(original.getLineNumber(), copy.getLineNumber(), "line number should be copied");
        assertEquals(original.isHandled(), copy.isHandled(), "handled flag should be copied");
        assertEquals(original.isSkipped(), copy.isSkipped(), "skipped flag should be copied");
        assertTrue(copy.getSubModels().isEmpty(), "no sub‑models should be present");
    }

    @Test
    void duplicate_modelWithSubModels_copiesHierarchyRecursively() {
        // GIVEN a root model with two levels of sub‑models
        TestModel leaf = new TestModel("leafTag", "leafBody", 3);
        leaf.markAsSkipped();
        TestModel child = new TestModel("childTag", "childBody", 2);
        // leaf is a sub‑model of child
        child.addSubModel(leaf);
        TestModel root = new TestModel("rootTag", "rootBody", 1);
        // child (with its leaf) is a sub‑model of root
        root.addSubModel(child);
        // WHEN we duplicate the root model
        Model duplicatedRoot = Model.duplicate(root);
        // THEN the duplicated hierarchy mirrors the original one
        assertNotSame(root, duplicatedRoot);
        assertEquals(root.getTag(), duplicatedRoot.getTag());
        assertEquals(root.getBodyText(), duplicatedRoot.getBodyText());
        assertEquals(root.getLineNumber(), duplicatedRoot.getLineNumber());
        // root should have exactly one sub‑model (the duplicated child)
        assertEquals(1, duplicatedRoot.getSubModels().size());
        Model duplicatedChild = duplicatedRoot.getSubModels().get(0);
        assertNotSame(child, duplicatedChild);
        assertEquals(child.getTag(), duplicatedChild.getTag());
        assertEquals(child.getBodyText(), duplicatedChild.getBodyText());
        assertEquals(child.getLineNumber(), duplicatedChild.getLineNumber());
        // child should have exactly one sub‑model (the duplicated leaf)
        assertEquals(1, duplicatedChild.getSubModels().size());
        Model duplicatedLeaf = duplicatedChild.getSubModels().get(0);
        assertNotSame(leaf, duplicatedLeaf);
        assertEquals(leaf.getTag(), duplicatedLeaf.getTag());
        assertEquals(leaf.getBodyText(), duplicatedLeaf.getBodyText());
        assertEquals(leaf.getLineNumber(), duplicatedLeaf.getLineNumber());
        // Verify flags are copied correctly
        assertTrue(duplicatedLeaf.isSkipped(), "leaf skipped flag should be copied");
        assertFalse(duplicatedLeaf.isHandled(), "leaf handled flag should be false");
    }

    @Test
    void duplicate_null_input_throws_NullPointerException() {
        assertThrows(NullPointerException.class, () -> Model.duplicate(null), "Calling duplicate(null) should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("simpleModelProvider")
    void duplicate_simple_model_copiesAllFields(String description, TestModel source) {
        Model copy = Model.duplicate(source);
        assertNotSame(source, copy, "Duplicate must be a new instance");
        assertEquals(source.getTag(), copy.getTag(), "Tag should be equal");
        assertEquals(source.getBodyText(), copy.getBodyText(), "Body text should be equal");
        assertEquals(source.getLineNumber(), copy.getLineNumber(), "Line number should be equal");
        assertEquals(source.isHandled(), copy.isHandled(), "Handled flag should be equal");
        assertEquals(source.isSkipped(), copy.isSkipped(), "Skipped flag should be equal");
        assertTrue(copy.getSubModels().isEmpty(), "Sub‑model list must stay empty");
    }

    @Test
    void duplicate_single_submodel_copiesChildCorrectly() {
        TestModel child = new TestModel("child", "child body", 11);
        TestModel parent = new TestModel("parent", "parent body", 10);
        parent.addSubModel(child);
        Model copyRoot = Model.duplicate(parent);
        assertNotSame(parent, copyRoot);
        assertEquals(1, copyRoot.getSubModels().size());
        Model copyChild = copyRoot.getSubModels().get(0);
        assertNotSame(child, copyChild);
        assertEquals(child.getTag(), copyChild.getTag());
        assertEquals(child.getBodyText(), copyChild.getBodyText());
        assertEquals(child.getLineNumber(), copyChild.getLineNumber());
    }

    @Test
    void duplicate_multiple_submodels_preservesOrderAndInstances() {
        TestModel c1 = new TestModel("c1", "c1", 6);
        TestModel c2 = new TestModel("c2", "c2", 7);
        TestModel c3 = new TestModel("c3", "c3", 8);
        TestModel root = new TestModel("root", "root", 5);
        root.addSubModel(c1);
        root.addSubModel(c2);
        root.addSubModel(c3);
        Model copyRoot = Model.duplicate(root);
        assertEquals(3, copyRoot.getSubModels().size());
        List<Model> copies = copyRoot.getSubModels();
        assertAll(() -> assertNotSame(c1, copies.get(0)), () -> assertEquals(c1.getTag(), copies.get(0).getTag()), () -> assertNotSame(c2, copies.get(1)), () -> assertEquals(c2.getTag(), copies.get(1).getTag()), () -> assertNotSame(c3, copies.get(2)), () -> assertEquals(c3.getTag(), copies.get(2).getTag()));
    }

    @Test
    void duplicate_nested_hierarchy_deepCopyIndependence() {
        TestModel child = new TestModel("child", "c", 3);
        TestModel parent = new TestModel("parent", "p", 2);
        parent.addSubModel(child);
        TestModel grandParent = new TestModel("grandparent", "gp", 1);
        grandParent.addSubModel(parent);
        Model copyGrandParent = Model.duplicate(grandParent);
        // Verify hierarchy depth
        assertEquals(1, copyGrandParent.getSubModels().size());
        Model copyParent = copyGrandParent.getSubModels().get(0);
        Model copyChild = copyParent.getSubModels().get(0);
        // Verify distinct instances
        assertAll(() -> assertNotSame(grandParent, copyGrandParent), () -> assertNotSame(parent, copyParent), () -> assertNotSame(child, copyChild));
        // Verify equality of visible state
        assertAll(() -> assertEquals(grandParent.getTag(), copyGrandParent.getTag()), () -> assertEquals(parent.getTag(), copyParent.getTag()), () -> assertEquals(child.getTag(), copyChild.getTag()));
        // Mutate original and ensure copy stays unchanged
        child.setTag("modified");
        assertEquals("c", copyChild.getTag(), "Copy should remain unaffected by original mutation");
    }

    @Test
    void duplicate_flags_preserved_copiesHandledAndSkipped() {
        TestModel flagged = new TestModel("flagged", "flags", 99);
        flagged.markAsHandled();
        flagged.markAsSkipped();
        Model copy = Model.duplicate(flagged);
        assertTrue(copy.isHandled(), "Handled flag must be true in the copy");
        assertTrue(copy.isSkipped(), "Skipped flag must be true in the copy");
    }

    @Test
    void duplicate_mutation_independence_originalChangesDoNotAffectCopy() {
        TestModel child = new TestModel("child", "c", 21);
        TestModel parent = new TestModel("original", "orig", 20);
        parent.addSubModel(child);
        Model copyParent = Model.duplicate(parent);
        Model copyChild = copyParent.getSubModels().get(0);
        // Mutate original child
        child.setTag("modified");
        // Verify copy remains unchanged
        assertEquals("child", copyChild.getTag(), "After mutating original, copy's child tag must stay as 'child'");
    }

    @Test
    void duplicate_submodel_null_element_throws_NullPointerException() {
        TestModel parent = new TestModel("parent", "parent body", 10);
        // Directly inject a null entry into the internal list
        parent.getSubModels().add(null);
        assertThrows(NullPointerException.class, () -> Model.duplicate(parent), "A null sub‑model should cause NullPointerException during duplication");
    }

    @Test
    void duplicate_makeNewInstance_returns_null_throws_NullPointerException() {
        MakeNewInstanceNullModel model = new MakeNewInstanceNullModel("root", "root body", 1);
        assertThrows(NullPointerException.class, () -> Model.duplicate(model), "If makeNewInstance() returns null, duplicate should throw NPE when calling mirror");
    }

    @Test
    void duplicate_mirror_throws_exception_propagates_IllegalStateException() {
        MirrorExceptionModel model = new MirrorExceptionModel("root", "root body", 1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> Model.duplicate(model), "Exception from mirror() must propagate");
        assertEquals("forced exception from mirror", ex.getMessage());
    }
}
