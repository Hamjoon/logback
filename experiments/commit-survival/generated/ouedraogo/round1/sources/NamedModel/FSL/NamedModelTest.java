package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /** Helper subclass to expose protected methods of {@link NamedModel}. */
    private static class NamedModelExposer extends NamedModel {
        @Override
        public NamedModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        assertNull("Name should be null initially", model.getName());

        model.setName("testName");
        assertEquals("Getter should return the value set by setter", "testName", model.getName());

        model.setName(null);
        assertNull("Setting name to null should be reflected by getter", model.getName());
    }

    @Test
    public void testEqualsReflexive() {
        NamedModel model = new NamedModel();
        model.setName("alpha");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetric() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("beta");
        b.setName("beta");

        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();
        NamedModel c = new NamedModel();

        a.setName("gamma");
        b.setName("gamma");
        c.setName("gamma");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        NamedModel model = new NamedModel();
        model.setName("delta");

        assertFalse("Model must not be equal to null", model.equals(null));
        assertFalse("Model must not be equal to an object of another class", model.equals("some string"));
    }

    @Test
    public void testEqualsDifferentName() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("epsilon");
        b.setName("zeta");

        assertFalse("Models with different names should not be equal", a.equals(b));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("theta");
        b.setName("theta");

        assertTrue("Objects that are equal must have the same hashCode", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // Change the name and verify hashCode changes (not a contract but useful sanity check)
        b.setName("iota");
        assertNotEquals("Different names should lead to different hashCodes (high probability)", a.hashCode(), b.hashCode());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        NamedModelExposer original = new NamedModelExposer();
        original.setName("kappa");

        NamedModel newInstance = original.makeNewInstance();
        assertNotNull("makeNewInstance must not return null", newInstance);
        assertNotSame("makeNewInstance must return a new instance", original, newInstance);
        assertTrue("New instance must be of type NamedModel", newInstance instanceof NamedModel);
        // The freshly created instance should have a null name (default state)
        assertNull("New instance should have null name initially", newInstance.getName());
    }

    @Test
    public void testMirrorCopiesNameAndSuperState() {
        NamedModelExposer source = new NamedModelExposer();
        source.setName("lambda");
        source.setTag("myTag");
        source.setLineNumber(42);
        source.addText("some body text");

        NamedModelExposer target = new NamedModelExposer();
        // Ensure target starts with different state
        target.setName("different");
        target.setTag("otherTag");
        target.setLineNumber(0);
        target.addText("old text");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that the name was copied
        assertEquals("Name should be mirrored from source to target", source.getName(), target.getName());

        // Verify that super class fields are also mirrored (using public getters)
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testEqualsConsidersSuperClassFields() {
        // Two models with identical name but different super-class state must not be equal
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("mu");
        b.setName("mu");

        a.setTag("tagA");
        b.setTag("tagB");

        // The equals implementation in Model (superclass) participates in equality,
        // therefore these two objects should not be equal.
        assertFalse("Objects with same name but different super‑class state should not be equal", a.equals(b));
    }
}
