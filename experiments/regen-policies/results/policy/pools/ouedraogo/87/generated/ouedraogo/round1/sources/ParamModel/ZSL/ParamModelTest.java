package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ParamModel}
     * that is not the same object as the caller and whose fields are initially null.
     */
    @Test
    public void testMakeNewInstance() {
        ParamModel original = new ParamModel();
        original.setName("originalName");
        original.setValue("originalValue");

        ParamModel newInstance = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertTrue("new instance should be a ParamModel", newInstance instanceof ParamModel);
        // By default, fields from NamedModel and ParamModel are null/zero
        assertNull("Name should be null in the fresh instance", newInstance.getName());
        assertNull("Value should be null in the fresh instance", newInstance.getValue());
    }

    /**
     * Simple getter/setter contract for {@code value}.
     */
    @Test
    public void testGetSetValue() {
        ParamModel model = new ParamModel();

        assertNull("Initial value should be null", model.getValue());

        model.setValue("testValue");
        assertEquals("Getter should return the value set via setter", "testValue", model.getValue());

        model.setValue(null);
        assertNull("Setter should allow resetting to null", model.getValue());
    }

    /**
     * {@code mirror} should copy both the inherited {@code name} field and the {@code value}
     * field from the source model.
     */
    @Test
    public void testMirrorCopiesNameAndValue() {
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");

        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");

        // Perform mirroring
        target.mirror(source);

        // Verify that both fields are now equal to those of the source
        assertEquals("Name should be mirrored from source", source.getName(), target.getName());
        assertEquals("Value should be mirrored from source", source.getValue(), target.getValue());
    }

    /**
     * Comprehensive tests for {@code equals} and {@code hashCode}.
     */
    @Test
    public void testEqualsAndHashCode() {
        // Base instance
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value");

        // Reflexivity
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetry & Transitivity with identical content
        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value");

        ParamModel c = new ParamModel();
        c.setName("name");
        c.setValue("value");

        assertTrue("Objects with same content should be equal (a vs b)", a.equals(b));
        assertTrue("Objects with same content should be equal (b vs a)", b.equals(a));
        assertTrue("Transitivity (a vs c)", a.equals(c));
        assertTrue("Transitivity (b vs c)", b.equals(c));

        // hashCode consistency with equals
        assertEquals("Equal objects must have same hashCode (a vs b)", a.hashCode(), b.hashCode());
        assertEquals("Equal objects must have same hashCode (a vs c)", a.hashCode(), c.hashCode());

        // Different value
        ParamModel differentValue = new ParamModel();
        differentValue.setName("name");
        differentValue.setValue("otherValue");
        assertFalse("Objects with different value should not be equal", a.equals(differentValue));
        // hashCodes may differ, but they are not required to be different; just check inequality of equals

        // Different name (inherited field)
        ParamModel differentName = new ParamModel();
        differentName.setName("otherName");
        differentName.setValue("value");
        assertFalse("Objects with different name should not be equal", a.equals(differentName));

        // Null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different class comparison
        NamedModel namedOnly = new NamedModel();
        namedOnly.setName("name");
        assertFalse("Objects of different classes should not be equal", a.equals(namedOnly));
    }

    /**
     * Verify that changing the {@code value} after creation changes the hash code,
     * reflecting the internal state used in {@code hashCode()}.
     */
    @Test
    public void testHashCodeChangesWhenValueChanges() {
        ParamModel model = new ParamModel();
        model.setName("sameName");
        model.setValue("first");

        int hash1 = model.hashCode();

        model.setValue("second");
        int hash2 = model.hashCode();

        assertNotEquals("Hash code should change when mutable field 'value' changes", hash1, hash2);
    }

    /**
     * Ensure that {@code equals} respects the contract when comparing with a subclass
     * that does not add additional state (still should be false because of class check).
     */
    @Test
    public void testEqualsWithSubclassInstance() {
        ParamModel parent = new ParamModel();
        parent.setName("n");
        parent.setValue("v");

        // Create an anonymous subclass instance
        ParamModel subclassInstance = new ParamModel() {
            // no additional fields
        };
        subclassInstance.setName("n");
        subclassInstance.setValue("v");

        // Even though fields match, class difference makes equals return false
        assertFalse("Equals must return false for instances of different runtime classes", parent.equals(subclassInstance));
    }
}
