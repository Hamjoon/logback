package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>the overridden {@code makeNewInstance()} method</li>
 *   <li>all public behaviours inherited from {@link ComponentModel} and {@link Model}</li>
 *   <li>typical use cases, edge cases and error‑scenario checks</li>
 * </ul>
 */
public class ImplicitModelTest {

    /*** 1. makeNewInstance ***/
    @Test
    public void testMakeNewInstanceReturnsNewImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        ComponentModel copy = original.makeNewInstance(); // protected in ComponentModel, but visible in same package
        assertThat(copy, instanceOf(ImplicitModel.class));
        assertNotSame("makeNewInstance must create a distinct object", original, copy);
    }

    /*** 2. Class name getter / setter ***/
    @Test
    public void testSetAndGetClassName() {
        ImplicitModel model = new ImplicitModel();
        assertNull("Initial class name should be null", model.getClassName());

        String className = "ch.example.MyClass";
        model.setClassName(className);
        assertEquals(className, model.getClassName());

        // edge case: set to null again
        model.setClassName(null);
        assertNull(model.getClassName());
    }

    /*** 3. Tag and line number handling ***/
    @Test
    public void testTagAndLineNumber() {
        ImplicitModel model = new ImplicitModel();

        assertNull(model.getTag());
        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        assertEquals(0, model.getLineNumber()); // default int value
        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());
    }

    /*** 4. Sub‑model management ***/
    @Test
    public void testAddAndRetrieveSubModels() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child1 = new ImplicitModel();
        ImplicitModel child2 = new ImplicitModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains((Model) child1, (Model) child2));
    }

    /*** 5. Skipped / Handled flags ***/
    @Test
    public void testMarkAsSkippedAndHandled() {
        ImplicitModel model = new ImplicitModel();

        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // marking as handled does not reset the skipped flag
        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
        assertTrue("Skipped flag should stay true after handling", model.isSkipped());
    }

    /*** 6. Duplicate creates a deep copy ***/
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("OriginalClass");
        original.setTag("origTag");
        original.setLineNumber(42);
        original.addText("body text");

        // add a sub‑model to ensure deep copy
        ImplicitModel child = new ImplicitModel();
        child.setClassName("ChildClass");
        original.addSubModel(child);

        Model duplicated = Model.duplicate(original);
        assertThat(duplicated, instanceOf(ImplicitModel.class));
        ImplicitModel copy = (ImplicitModel) duplicated;

        // distinct objects
        assertNotSame(original, copy);
        assertNotSame(original.getSubModels().get(0), copy.getSubModels().get(0));

        // equal content
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // sub‑model content
        ImplicitModel copiedChild = (ImplicitModel) copy.getSubModels().get(0);
        assertEquals(child.getClassName(), copiedChild.getClassName());
    }

    /*** 7. mirror copies all mutable state ***/
    @Test
    public void testMirrorCopiesProperties() {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("SourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsSkipped();

        ImplicitModel target = new ImplicitModel();
        // mirror is protected; visible because test is in the same package
        target.mirror(source);

        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());
        assertEquals(source.isSkipped(), target.isSkipped());
    }

    /*** 8. equals and hashCode contract ***/
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImplicitModel a = new ImplicitModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);

        ImplicitModel b = new ImplicitModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);

        ImplicitModel c = new ImplicitModel();
        c.setClassName("C");

        // a and b are equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // a not equal to c
        assertNotEquals(a, c);
    }

    /*** 9. toString never returns null and contains class name ***/
    @Test
    public void testToStringContainsClassName() {
        ImplicitModel model = new ImplicitModel();
        String s = model.toString();
        assertNotNull("toString must not return null", s);
        assertThat(s, containsString(ImplicitModel.class.getSimpleName()));
    }

    /*** 10. idString reflects internal state ***/
    @Test
    public void testIdStringReflectsTagAndLineNumber() {
        ImplicitModel model = new ImplicitModel();
        model.setTag("myTag");
        model.setLineNumber(99);
        String id = model.idString();

        assertThat(id, allOf(containsString("myTag"), containsString("99")));
    }

    /*** 11. deepMarkAsSkipped propagates to sub‑models ***/
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    /*** 12. Adding null sub‑model should throw NPE ***/
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        ImplicitModel model = new ImplicitModel();
        model.addSubModel(null); // According to Model contract this should NPE
    }

    /*** 13. duplicate(null) should throw NPE ***/
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }
}
