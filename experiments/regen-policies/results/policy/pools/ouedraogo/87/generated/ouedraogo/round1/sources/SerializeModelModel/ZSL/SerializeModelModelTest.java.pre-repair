package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Comprehensive unit tests for {@link SerializeModelModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code file} property.</li>
 *   <li>Equality contract (reflexive, symmetric, transitive, null handling, type checking).</li>
 *   <li>Hash‑code consistency with {@code equals}.</li>
 *   <li>Behaviour of the protected {@code makeNewInstance()} method via reflection.</li>
 *   <li>Behaviour of {@link Model#duplicate(Model)} ensuring a deep copy of the model.</li>
 * </ul>
 */
public class SerializeModelModelTest {

    /**
     * Verify that the {@code file} property is correctly stored and retrieved.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();
        assertNull("File should be null initially", model.getFile());

        String fileName = "logs/output.log";
        model.setFile(fileName);
        assertEquals("File getter should return the value set by setter", fileName, model.getFile());
    }

    /**
     * Equality should be reflexive, symmetric, transitive and handle null / different types.
     */
    @Test
    public void testEqualsContract() {
        // Base instance
        SerializeModelModel a = new SerializeModelModel();
        a.setTag("myTag");
        a.setLineNumber(10);
        a.setFile("fileA");

        // Same data – should be equal
        SerializeModelModel b = new SerializeModelModel();
        b.setTag("myTag");
        b.setLineNumber(10);
        b.setFile("fileA");

        // Different file – should NOT be equal
        SerializeModelModel c = new SerializeModelModel();
        c.setTag("myTag");
        c.setLineNumber(10);
        c.setFile("differentFile");

        // Different super‑class state – should NOT be equal
        SerializeModelModel d = new SerializeModelModel();
        d.setTag("otherTag");
        d.setLineNumber(10);
        d.setFile("fileA");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // Transitive (a == b && b == e => a == e)
        SerializeModelModel e = new SerializeModelModel();
        e.setTag("myTag");
        e.setLineNumber(10);
        e.setFile("fileA");
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals e", b.equals(e));
        assertTrue("a equals e", a.equals(e));

        // Null handling
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different class
        assertFalse("Object must not be equal to an instance of a different class", a.equals("some string"));

        // Different file
        assertFalse("Objects with different file values should not be equal", a.equals(c));

        // Different super‑class fields
        assertFalse("Objects with different tag should not be equal", a.equals(d));
    }

    /**
     * {@code hashCode} must be consistent with {@code equals}.
     */
    @Test
    public void testHashCodeConsistency() {
        SerializeModelModel x = new SerializeModelModel();
        x.setTag("tagX");
        x.setLineNumber(5);
        x.setFile("hashFile");

        SerializeModelModel y = new SerializeModelModel();
        y.setTag("tagX");
        y.setLineNumber(5);
        y.setFile("hashFile");

        SerializeModelModel z = new SerializeModelModel();
        z.setTag("tagX");
        z.setLineNumber(5);
        z.setFile("differentHashFile");

        // Equal objects must have the same hash code
        assertEquals("Equal objects must have same hashCode", x.hashCode(), y.hashCode());

        // Unequal objects may have different hash codes (not required but highly likely)
        assertNotEquals("Unequal objects should preferably have different hashCodes", x.hashCode(), z.hashCode());
    }

    /**
     * The protected {@code makeNewInstance()} method should create a fresh instance of the concrete class.
     */
    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("originalFile");
        original.setTag("originalTag");
        original.setLineNumber(99);

        // Access the protected method via reflection
        Method makeNewInstanceMethod = SerializeModelModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstanceObj = makeNewInstanceMethod.invoke(original);
        assertTrue("makeNewInstance must return a SerializeModelModel", newInstanceObj instanceof SerializeModelModel);

        SerializeModelModel newInstance = (SerializeModelModel) newInstanceObj;

        // New instance must have default (null / zero) values, i.e., not carry over state from the original
        assertNull("File should be null in a freshly created instance", newInstance.getFile());
        assertNull("Tag should be null in a freshly created instance", newInstance.getTag());
        assertEquals("Line number should be 0 in a freshly created instance", 0, newInstance.getLineNumber());
        assertTrue("Sub‑model list should be empty in a freshly created instance", newInstance.getSubModels().isEmpty());
    }

    /**
     * {@link Model#duplicate(Model)} should produce a deep copy that is equal but not the same reference.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("dupFile");
        original.setTag("dupTag");
        original.setLineNumber(42);
        original.addText("some body text");

        // Add a sub‑model to verify deep copy of the list
        Model sub = new Model();
        sub.setTag("subTag");
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);
        assertNotSame("Duplicate must return a different instance", original, copy);
        assertTrue("Duplicate must be instance of SerializeModelModel", copy instanceof SerializeModelModel);

        SerializeModelModel copyCasted = (SerializeModelModel) copy;

        // All fields should be equal
        assertEquals("File property should be copied", original.getFile(), copyCasted.getFile());
        assertEquals("Tag should be copied", original.getTag(), copyCasted.getTag());
        assertEquals("Line number should be copied", original.getLineNumber(), copyCasted.getLineNumber());
        assertEquals("Body text should be copied", original.getBodyText(), copyCasted.getBodyText());

        // Sub‑models list should contain an equal but distinct element
        assertEquals("Sub‑model list size must be preserved", original.getSubModels().size(), copyCasted.getSubModels().size());
        Model originalSub = original.getSubModels().get(0);
        Model copySub = copyCasted.getSubModels().get(0);
        assertNotSame("Sub‑model instance must be duplicated", originalSub, copySub);
        assertEquals("Sub‑model tag must be duplicated", originalSub.getTag(), copySub.getTag());

        // Overall equality should hold (uses overridden equals)
        assertTrue("Duplicate should be equal to original according to equals()", original.equals(copyCasted));
    }

    /**
     * Verify that {@code equals} respects the {@code super.equals} implementation.
     * Two objects with identical {@code file} but different super‑class state must not be equal.
     */
    @Test
    public void testEqualsConsidersSuperFields() {
        SerializeModelModel m1 = new SerializeModelModel();
        m1.setFile("commonFile");
        m1.setTag("tag1");

        SerializeModelModel m2 = new SerializeModelModel();
        m2.setFile("commonFile");
        m2.setTag("tag2"); // different tag

        assertFalse("Objects differing in super‑class fields must not be equal", m1.equals(m2));
    }
}
