package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /**
     * Verify that the getter and setter for {@code value} work correctly,
     * including handling of {@code null}.
     */
    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        pm.setValue("testValue");
        assertEquals("Getter should return the value set via setter", "testValue", pm.getValue());

        pm.setValue(null);
        assertNull("Setter should allow null values", pm.getValue());
    }

    /**
     * The {@code makeNewInstance} method is {@code protected}, but because the test
     * resides in the same package it is accessible. The method must return a fresh
     * {@link ParamModel} instance.
     */
    @Test
    public void testMakeNewInstance() {
        ParamModel original = new ParamModel();
        ParamModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("The new instance must be of type ParamModel", copy instanceof ParamModel);
    }

    /**
     * {@code mirror} should copy both the fields defined in {@link ParamModel}
     * and those defined in its super‑classes (e.g., the name from {@link NamedModel}).
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model – populate super‑class fields and the local field
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.setValue("sourceValue");

        // target model – give it different initial state to ensure overwriting occurs
        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.setValue("targetValue");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that super‑class fields have been mirrored
        assertEquals("Name should be mirrored from source", source.getName(), target.getName());
        assertEquals("Tag should be mirrored from source", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored from source", source.getLineNumber(), target.getLineNumber());

        // Verify that the local field has been mirrored
        assertEquals("Value should be mirrored from source", source.getValue(), target.getValue());
    }

    /**
     * Equality must be reflexive, symmetric and transitive. Two {@link ParamModel}
     * instances with identical {@code name} and {@code value} should be equal and
     * share the same hash code.
     */
    @Test
    public void testEqualsAndHashCodeBasicContract() {
        ParamModel a = new ParamModel();
        a.setName("commonName");
        a.setValue("commonValue");

        ParamModel b = new ParamModel();
        b.setName("commonName");
        b.setValue("commonValue");

        // Reflexive
        assertTrue("Object must be equal to itself (reflexive)", a.equals(a));

        // Symmetric
        assertTrue("Equality must be symmetric (a equals b)", a.equals(b));
        assertTrue("Equality must be symmetric (b equals a)", b.equals(a));

        // Transitive
        ParamModel c = new ParamModel();
        c.setName("commonName");
        c.setValue("commonValue");
        assertTrue("a equals b and b equals c implies a equals c (transitive)", a.equals(c));

        // Consistent hash codes for equal objects
        assertEquals("Equal objects must have identical hash codes", a.hashCode(), b.hashCode());
        assertEquals("Equal objects must have identical hash codes (a vs c)", a.hashCode(), c.hashCode());
    }

    /**
     * Changing the {@code name} (a field defined in {@link NamedModel}) must affect equality.
     */
    @Test
    public void testEqualsDifferentName() {
        ParamModel p1 = new ParamModel();
        p1.setName("name1");
        p1.setValue("value");

        ParamModel p2 = new ParamModel();
        p2.setName("name2"); // different name
        p2.setValue("value");

        assertFalse("Objects with different names should not be equal", p1.equals(p2));
        assertNotEquals("Hash codes should differ when names differ", p1.hashCode(), p2.hashCode());
    }

    /**
     * Changing the {@code value} (a field defined in {@link ParamModel}) must affect equality.
     */
    @Test
    public void testEqualsDifferentValue() {
        ParamModel p1 = new ParamModel();
        p1.setName("sameName");
        p1.setValue("value1");

        ParamModel p2 = new ParamModel();
        p2.setName("sameName");
        p2.setValue("value2"); // different value

        assertFalse("Objects with different values should not be equal", p1.equals(p2));
        assertNotEquals("Hash codes should differ when values differ", p1.hashCode(), p2.hashCode());
    }

    /**
     * Equality must correctly handle {@code null} and objects of other classes.
     */
    @Test
    public void testEqualsAgainstNullAndOtherClass() {
        ParamModel pm = new ParamModel();
        pm.setName("name");
        pm.setValue("value");

        assertFalse("Object must not be equal to null", pm.equals(null));

        // Different class – use a simple Model instance
        Model other = new Model();
        assertFalse("Object must not be equal to an instance of a different class", pm.equals(other));
    }

    /**
     * Verify that {@code hashCode} changes when mutable fields change.
     */
    @Test
    public void testHashCodeChangesWithState() {
        ParamModel pm = new ParamModel();
        pm.setName("initial");
        pm.setValue("initialValue");
        int hashBefore = pm.hashCode();

        // Mutate name
        pm.setName("changed");
        int hashAfterNameChange = pm.hashCode();
        assertNotEquals("Hash code should change when name changes", hashBefore, hashAfterNameChange);

        // Mutate value
        pm.setValue("changedValue");
        int hashAfterValueChange = pm.hashCode();
        assertNotEquals("Hash code should change when value changes", hashAfterNameChange, hashAfterValueChange);
    }

    /**
     * Ensure that two {@link ParamModel} instances with {@code null} values are still
     * comparable according to the contract defined in {@link java.util.Objects#equals(Object, Object)}.
     */
    @Test
    public void testEqualsWithNullValues() {
        ParamModel p1 = new ParamModel();
        p1.setName("nullTest");
        p1.setValue(null);

        ParamModel p2 = new ParamModel();
        p2.setName("nullTest");
        p2.setValue(null);

        assertTrue("Both objects have null values but same name – should be equal", p1.equals(p2));
        assertEquals("Hash codes must be equal when both values are null", p1.hashCode(), p2.hashCode());
    }
}
