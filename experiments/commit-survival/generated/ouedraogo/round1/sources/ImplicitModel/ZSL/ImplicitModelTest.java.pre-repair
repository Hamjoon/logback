package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The tests exercise every public and protected API that
 * {@link ImplicitModel} inherits from {@link ComponentModel}
 * and {@link Model}, as well as the overridden {@code makeNewInstance()}
 * method.
 *
 * All tests use real objects – no mocks or subclassing of library
 * abstractions – and are placed in the same package so that protected
 * members are directly accessible.
 */
public class ImplicitModelTest {

    /** Helper to create a fully‑populated model for reuse in several tests. */
    private ImplicitModel createPopulatedModel() {
        ImplicitModel m = new ImplicitModel();
        m.setClassName("com.example.Foo");
        m.setTag("fooTag");
        m.setLineNumber(42);
        m.addText("some body text");
        m.addSubModel(new ImplicitModel()); // a child model
        m.markAsHandled(); // set handled flag
        return m;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        ImplicitModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned instance must be of type ImplicitModel",
                copy instanceof ImplicitModel);
    }

    @Test
    public void testClassNameGetterSetter() {
        ImplicitModel model = new ImplicitModel();
        assertNull("Initial class name should be null", model.getClassName());

        String className = "ch.qos.logback.core.model.ImplicitModel";
        model.setClassName(className);
        assertEquals("Getter must return the value set by setter", className, model.getClassName());
    }

    @Test
    public void testTagGetterSetter() {
        ImplicitModel model = new ImplicitModel();
        assertNull("Initial tag should be null", model.getTag());

        String tag = "myTag";
        model.setTag(tag);
        assertEquals("Getter must return the value set by setter", tag, model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        ImplicitModel model = new ImplicitModel();
        assertEquals("Default line number should be 0", 0, model.getLineNumber());

        int line = 123;
        model.setLineNumber(line);
        assertEquals("Getter must return the value set by setter", line, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndRetrieve() {
        ImplicitModel model = new ImplicitModel();
        assertNull("Body text should be null before any addition", model.getBodyText());

        String text1 = "Hello";
        String text2 = "World";
        model.addText(text1);
        model.addText(text2);

        String expected = text1 + text2;
        assertEquals("Body text must be the concatenation of added texts", expected, model.getBodyText());
    }

    @Test
    public void testSubModelsAddAndRetrieve() {
        ImplicitModel parent = new ImplicitModel();
        assertTrue("Sub‑model list should be empty initially", parent.getSubModels().isEmpty());

        ImplicitModel child1 = new ImplicitModel();
        ImplicitModel child2 = new ImplicitModel();
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertEquals("Two sub‑models must be present", 2, subModels.size());
        assertSame("First sub‑model must be child1", child1, subModels.get(0));
        assertSame("Second sub‑model must be child2", child2, subModels.get(1));
    }

    @Test
    public void testMarkAsSkippedAndStateQueries() {
        ImplicitModel model = new ImplicitModel();

        // initially not skipped, not handled, unhandled
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
        // Skipping does not automatically affect handled state
        assertFalse("Skipping does not mark as handled", model.isHandled());

        // deepMarkAsSkipped should also set skipped flag (behaviour defined by library)
        ImplicitModel child = new ImplicitModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue("Parent remains skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("Child must also be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    @Test
    public void testMarkAsHandledAndStateQueries() {
        ImplicitModel model = new ImplicitModel();

        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
        assertFalse("After handling, isUnhandled must be false", model.isUnhandled());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctCopy() {
        ImplicitModel original = createPopulatedModel();

        Model duplicate = Model.duplicate(original);
        assertNotNull("duplicate must not be null", duplicate);
        assertNotSame("duplicate must be a different instance", original, duplicate);
        assertTrue("duplicate must be an ImplicitModel", duplicate instanceof ImplicitModel);

        // Equality should hold (the library's equals implementation is assumed to compare state)
        assertEquals("Duplicate should be equal to the original", original, duplicate);
        // Hash codes must match for equal objects
        assertEquals("Hash codes of equal objects must match", original.hashCode(), duplicate.hashCode());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        ImplicitModel source = createPopulatedModel();

        // Target starts empty
        ImplicitModel target = new ImplicitModel();
        assertNull("Target class name initially null", target.getClassName());
        assertNull("Target tag initially null", target.getTag());
        assertEquals("Target line number initially 0", 0, target.getLineNumber());
        assertTrue("Target body text initially null", target.getBodyText() == null);
        assertTrue("Target sub‑models initially empty", target.getSubModels().isEmpty());

        // Mirror the source into target
        target.mirror(source);

        // Verify that simple fields were copied
        assertEquals("Class name must be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());

        // Verify that sub‑models list was mirrored (shallow copy of list elements)
        assertEquals("Number of sub‑models must be mirrored", source.getSubModels().size(),
                target.getSubModels().size());
        // The library typically copies references; we check that the element types match
        for (int i = 0; i < source.getSubModels().size(); i++) {
            assertEquals("Sub‑model type must match after mirroring",
                    source.getSubModels().get(i).getClass(),
                    target.getSubModels().get(i).getClass());
        }

        // Mirrors should also copy handling/skipping flags
        assertEquals("Handled flag must be mirrored", source.isHandled(), target.isHandled());
        assertEquals("Skipped flag must be mirrored", source.isSkipped(), target.isSkipped());
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        ImplicitModel a = createPopulatedModel();
        ImplicitModel b = createPopulatedModel(); // identical state
        ImplicitModel c = createPopulatedModel(); // identical state

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // Transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // Consistent hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
        assertEquals("Equal objects must have same hashCode", b.hashCode(), c.hashCode());

        // Inequality with different type
        assertFalse("Model must not be equal to unrelated object", a.equals("some string"));
        // Inequality with null
        assertFalse("Model must not be equal to null", a.equals(null));
    }

    @Test
    public void testToStringContainsUsefulInformation() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("my.Class");
        model.setTag("myTag");
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        // The exact format is library‑dependent; we assert that key fields appear.
        assertThat(str, containsString("my.Class"));
        assertThat(str, containsString("myTag"));
    }

    @Test
    public void testIdStringIsStableAndUniquePerInstance() {
        ImplicitModel m1 = new ImplicitModel();
        ImplicitModel m2 = new ImplicitModel();

        String id1 = m1.idString();
        String id2 = m2.idString();

        assertNotNull("idString must not be null", id1);
        assertNotNull("idString must not be null", id2);
        // The contract of idString in the library is usually to include the object's identity hash.
        // Therefore two distinct instances should have different id strings.
        assertNotEquals("Two different instances should have different idString values", id1, id2);
    }
}
