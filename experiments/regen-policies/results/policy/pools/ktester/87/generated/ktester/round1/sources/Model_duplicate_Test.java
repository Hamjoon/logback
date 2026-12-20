package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Model_duplicate_Test {

    /**
     * Simple concrete subclass that makes the protected factory methods
     * usable for the test. Because the test class resides in the same
     * package as {@link Model}, it can access the package‑private fields.
     */
    static class TestModel extends Model {

        @Override
        protected Model makeNewInstance() {
            return new TestModel();
        }

        @Override
        protected void mirror(Model that) {
            // copy the observable state; this mirrors the behaviour of the real implementation
            this.tag = that.getTag();
            this.bodyText = that.getBodyText();
            this.lineNumber = that.getLineNumber();
            this.handled = that.isHandled();
            this.skipped = that.isSkipped();
        }
    }

    /**
     * Subclass that deliberately returns {@code null} from {@code makeNewInstance()}
     * to trigger the NPE scenario.
     */
    static class NullFactoryModel extends TestModel {

        @Override
        protected Model makeNewInstance() {
            return null;
        }
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> handledSkippedProvider() {
        return Stream.of(Arguments.of("mixed", true, true), Arguments.of("none", false, false));
    }

    @Test
    void testDuplicateSimpleModel() {
        // given
        TestModel original = new TestModel();
        original.setTag("root");
        original.addText("some body");
        original.setLineNumber(42);
        // when
        Model copy = Model.duplicate(original);
        // then
        assertNotSame(original, copy, "duplicate should return a new instance");
        assertEquals(original.getTag(), copy.getTag(), "tag must be copied");
        assertEquals(original.getBodyText(), copy.getBodyText(), "body text must be copied");
        assertEquals(original.getLineNumber(), copy.getLineNumber(), "line number must be copied");
        assertEquals(0, copy.getSubModels().size(), "no sub‑models should be present");
        // verify that changes to the original do not affect the copy
        original.setTag("changed");
        assertNotEquals(original.getTag(), copy.getTag(), "copy should remain unchanged after original is mutated");
    }

    @Test
    void testDuplicateWithSubModels() {
        // given
        TestModel parent = new TestModel();
        parent.setTag("parent");
        parent.addText("parent body");
        parent.setLineNumber(1);
        TestModel child = new TestModel();
        child.setTag("child");
        child.addText("child body");
        child.setLineNumber(2);
        parent.addSubModel(child);
        // when
        Model parentCopy = Model.duplicate(parent);
        // then
        assertNotSame(parent, parentCopy, "parent copy must be a different instance");
        assertEquals(parent.getTag(), parentCopy.getTag(), "parent tag must be copied");
        assertEquals(parent.getBodyText(), parentCopy.getBodyText(), "parent body must be copied");
        assertEquals(parent.getLineNumber(), parentCopy.getLineNumber(), "parent line number must be copied");
        List<Model> originalSubs = parent.getSubModels();
        List<Model> copySubs = parentCopy.getSubModels();
        assertEquals(originalSubs.size(), copySubs.size(), "sub‑model count must be equal");
        assertEquals(1, copySubs.size(), "there should be exactly one sub‑model");
        Model childCopy = copySubs.get(0);
        assertNotSame(child, childCopy, "sub‑model copy must be a different instance");
        assertEquals(child.getTag(), childCopy.getTag(), "sub‑model tag must be copied");
        assertEquals(child.getBodyText(), childCopy.getBodyText(), "sub‑model body must be copied");
        assertEquals(child.getLineNumber(), childCopy.getLineNumber(), "sub‑model line number must be copied");
        // Mutate original child and ensure copy stays unchanged
        child.setTag("modified");
        assertNotEquals(child.getTag(), childCopy.getTag(), "sub‑model copy should remain unchanged after original mutation");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateEmptyModel() {
        // given – a model with no sub‑models
        TestModel original = new TestModel();
        original.setTag("root");
        original.addText("root text");
        original.setLineNumber(10);
        // handled and skipped default to false
        // when
        Model copy = Model.duplicate(original);
        // then
        assertNotSame(original, copy, "copy must be a different instance");
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.isHandled(), copy.isHandled());
        assertEquals(original.isSkipped(), copy.isSkipped());
        assertTrue(copy.getSubModels().isEmpty(), "sub‑models list of the copy must be empty");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateWithSingleSubModel() {
        // given – parent with one child, each with distinct flags
        TestModel parent = new TestModel();
        parent.setTag("parent");
        parent.addText("parent text");
        parent.setLineNumber(20);
        // handled = true
        parent.markAsHandled();
        TestModel child = new TestModel();
        child.setTag("child");
        child.addText("child text");
        child.setLineNumber(21);
        // skipped = true
        child.markAsSkipped();
        parent.addSubModel(child);
        // when
        Model parentCopy = Model.duplicate(parent);
        // then – parent fields
        assertNotSame(parent, parentCopy);
        assertEquals(parent.getTag(), parentCopy.getTag());
        assertEquals(parent.getBodyText(), parentCopy.getBodyText());
        assertEquals(parent.getLineNumber(), parentCopy.getLineNumber());
        assertTrue(parentCopy.isHandled(), "parent handled flag must be true");
        assertFalse(parentCopy.isSkipped(), "parent skipped flag must be false");
        // then – child copy
        assertEquals(1, parentCopy.getSubModels().size());
        Model childCopy = parentCopy.getSubModels().get(0);
        assertNotSame(child, childCopy);
        assertEquals(child.getTag(), childCopy.getTag());
        assertEquals(child.getBodyText(), childCopy.getBodyText());
        assertEquals(child.getLineNumber(), childCopy.getLineNumber());
        assertFalse(childCopy.isHandled(), "child handled flag must be false");
        assertTrue(childCopy.isSkipped(), "child skipped flag must be true");
        assertTrue(childCopy.getSubModels().isEmpty(), "child copy must have no sub‑models");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateWithNestedSubModels() {
        // given – root → level1 → level2 hierarchy
        TestModel level2 = new TestModel();
        level2.setTag("level2");
        level2.addText("l2");
        level2.setLineNumber(3);
        // skipped = true
        level2.markAsSkipped();
        TestModel level1 = new TestModel();
        level1.setTag("level1");
        level1.addText("l1");
        level1.setLineNumber(2);
        // handled = true
        level1.markAsHandled();
        level1.addSubModel(level2);
        TestModel root = new TestModel();
        root.setTag("root");
        root.addText("root");
        root.setLineNumber(1);
        root.addSubModel(level1);
        // when
        Model rootCopy = Model.duplicate(root);
        // then – root copy
        assertNotSame(root, rootCopy);
        assertEquals(root.getTag(), rootCopy.getTag());
        assertEquals(root.getBodyText(), rootCopy.getBodyText());
        assertEquals(root.getLineNumber(), rootCopy.getLineNumber());
        assertFalse(rootCopy.isHandled());
        assertFalse(rootCopy.isSkipped());
        // then – level1 copy
        assertEquals(1, rootCopy.getSubModels().size());
        Model level1Copy = rootCopy.getSubModels().get(0);
        assertNotSame(level1, level1Copy);
        assertEquals(level1.getTag(), level1Copy.getTag());
        assertEquals(level1.getBodyText(), level1Copy.getBodyText());
        assertEquals(level1.getLineNumber(), level1Copy.getLineNumber());
        assertTrue(level1Copy.isHandled());
        assertFalse(level1Copy.isSkipped());
        // then – level2 copy
        assertEquals(1, level1Copy.getSubModels().size());
        Model level2Copy = level1Copy.getSubModels().get(0);
        assertNotSame(level2, level2Copy);
        assertEquals(level2.getTag(), level2Copy.getTag());
        assertEquals(level2.getBodyText(), level2Copy.getBodyText());
        assertEquals(level2.getLineNumber(), level2Copy.getLineNumber());
        assertFalse(level2Copy.isHandled());
        assertTrue(level2Copy.isSkipped());
        assertTrue(level2Copy.getSubModels().isEmpty(), "deepest sub‑model must have an empty sub‑models list");
    }

    @ParameterizedTest(name = "duplicate flags for model ''{0}'' (handled={1}, skipped={2})")
    @MethodSource("handledSkippedProvider")
    void testDuplicateHandledAndSkippedFlags(String tag, boolean handled, boolean skipped) {
        // given
        TestModel original = new TestModel();
        original.setTag(tag);
        // body text same as tag for simplicity
        original.addText(tag);
        original.setLineNumber(5);
        if (handled)
            original.markAsHandled();
        if (skipped)
            original.markAsSkipped();
        // when
        Model copy = Model.duplicate(original);
        // then
        assertNotSame(original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(handled, copy.isHandled(), "handled flag must be copied correctly");
        assertEquals(skipped, copy.isSkipped(), "skipped flag must be copied correctly");
        assertTrue(copy.getSubModels().isEmpty(), "sub‑models list must be empty for this test");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateNullArgument() {
        // when / then
        assertThrows(NullPointerException.class, () -> Model.duplicate(null), "duplicate(null) should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateIsolationAfterCopy() {
        // given – original with a child
        TestModel original = new TestModel();
        original.setTag("original");
        original.addText("orig");
        original.setLineNumber(10);
        TestModel child = new TestModel();
        child.setTag("child");
        child.addText("c");
        child.setLineNumber(11);
        original.addSubModel(child);
        // when – create copy
        Model copy = Model.duplicate(original);
        // then – initial equality
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(1, copy.getSubModels().size());
        // mutate original after copying
        original.setTag("modifiedRoot");
        original.addText("more");
        original.setLineNumber(99);
        original.markAsHandled();
        original.markAsSkipped();
        // add another sub‑model
        TestModel newChild = new TestModel();
        newChild.setTag("newChild");
        original.addSubModel(newChild);
        // then – copy must stay unchanged
        assertEquals("original", copy.getTag(), "copy's tag must remain as captured before mutation");
        assertEquals("orig", copy.getBodyText(), "copy's body text must remain unchanged");
        assertEquals(10, copy.getLineNumber(), "copy's line number must remain unchanged");
        assertFalse(copy.isHandled(), "copy's handled flag must remain false");
        assertFalse(copy.isSkipped(), "copy's skipped flag must remain false");
        assertEquals(1, copy.getSubModels().size(), "copy must still have exactly the original sub‑model");
        Model childCopy = copy.getSubModels().get(0);
        assertEquals("child", childCopy.getTag(), "sub‑model copy must remain unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateMakeNewInstanceReturnsNull() {
        // given – a model whose factory returns null
        NullFactoryModel original = new NullFactoryModel();
        original.setTag("any");
        original.addText("any");
        original.setLineNumber(1);
        // when / then – NPE because copy is null
        assertThrows(NullPointerException.class, () -> Model.duplicate(original), "duplicate should throw NPE when makeNewInstance() returns null");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateNullSubModelsField() throws Exception {
        // given – a normal model, then force its subModels field to null via reflection
        TestModel original = new TestModel();
        original.setTag("root");
        original.addText("root");
        original.setLineNumber(1);
        // use reflection to set the package‑private field to null
        Field subModelsField = Model.class.getDeclaredField("subModels");
        subModelsField.setAccessible(true);
        subModelsField.set(original, null);
        // when / then – NPE during iteration over that.subModels
        assertThrows(NullPointerException.class, () -> Model.duplicate(original), "duplicate should throw NPE when source subModels field is null");
    }

    // -----------------------------------------------------------------
    @Test
    void testDuplicateCyclicSubModel() {
        // given – two models referencing each other to create a cycle
        TestModel a = new TestModel();
        a.setTag("A");
        a.addText("a");
        a.setLineNumber(1);
        TestModel b = new TestModel();
        b.setTag("B");
        b.addText("b");
        b.setLineNumber(2);
        a.addSubModel(b);
        // creates the cycle
        b.addSubModel(a);
        // when / then – StackOverflowError expected due to infinite recursion
        assertThrows(StackOverflowError.class, () -> Model.duplicate(a), "duplicate should overflow the stack when a cyclic model graph is supplied");
    }
}