package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 tests for {@link PropertyModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for all mutable properties.</li>
 *   <li>Correctness of {@code equals(Object)} and {@code hashCode()} including the
 *       {@link NamedModel} super‑class fields.</li>
 *   <li>Functionality of the protected {@code mirror(Model)} method.</li>
 *   <li>Functionality of the protected {@code makeNewInstance()} factory method.</li>
 *   <li>Edge cases such as comparison with {@code null} or with an object of another type.</li>
 * </ul>
 *
 * The test class resides in the same package as {@link PropertyModel} so that the
 * protected members can be accessed directly without reflection.
 */
public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel instance. */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myName");
        pm.setValue("myValue");
        pm.setScopeStr("myScope");
        pm.setFile("myFile");
        pm.setResource("myResource");
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // default values should be null
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set values
        pm.setName("testName");
        pm.setValue("testValue");
        pm.setScopeStr("testScope");
        pm.setFile("testFile");
        pm.setResource("testResource");

        // verify getters
        assertEquals("testName", pm.getName());
        assertEquals("testValue", pm.getValue());
        assertEquals("testScope", pm.getScopeStr());
        assertEquals("testFile", pm.getFile());
        assertEquals("testResource", pm.getResource());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        PropertyModel original = createPopulatedModel();

        // makeNewInstance is protected, but we are in the same package
        PropertyModel fresh = original.makeNewInstance();

        // fresh instance must be a different object
        assertNotSame(original, fresh);

        // all fields should be null (default state)
        assertNull(fresh.getName());
        assertNull(fresh.getValue());
        assertNull(fresh.getScopeStr());
        assertNull(fresh.getFile());
        assertNull(fresh.getResource());

        // hashCode / equals with a brand‑new empty instance
        PropertyModel anotherEmpty = new PropertyModel();
        assertEquals(fresh, anotherEmpty);
        assertEquals(fresh.hashCode(), anotherEmpty.hashCode());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperClass() {
        PropertyModel source = createPopulatedModel();

        PropertyModel target = new PropertyModel(); // empty target
        target.mirror(source); // protected method accessible from same package

        // All fields, including the name defined in NamedModel, must be equal
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());

        // Changing the source afterwards must NOT affect the target (deep copy semantics)
        source.setName("changed");
        source.setValue("changed");
        source.setScopeStr("changed");
        source.setFile("changed");
        source.setResource("changed");

        assertNotEquals("changed", target.getName());
        assertNotEquals("changed", target.getValue());
        assertNotEquals("changed", target.getScopeStr());
        assertNotEquals("changed", target.getFile());
        assertNotEquals("changed", target.getResource());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricTransitive() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel(); // identical copy
        PropertyModel c = createPopulatedModel(); // another identical copy

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsNegativeScenarios() {
        PropertyModel base = createPopulatedModel();

        // Compare with null
        assertFalse(base.equals(null));

        // Compare with different class
        assertFalse(base.equals("some string"));

        // Change each field one by one and verify inequality
        PropertyModel altered;

        // name differs
        altered = createPopulatedModel();
        altered.setName("differentName");
        assertFalse(base.equals(altered));

        // value differs
        altered = createPopulatedModel();
        altered.setValue("differentValue");
        assertFalse(base.equals(altered));

        // scopeStr differs
        altered = createPopulatedModel();
        altered.setScopeStr("differentScope");
        assertFalse(base.equals(altered));

        // file differs
        altered = createPopulatedModel();
        altered.setFile("differentFile");
        assertFalse(base.equals(altered));

        // resource differs
        altered = createPopulatedModel();
        altered.setResource("differentResource");
        assertFalse(base.equals(altered));
    }

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        PropertyModel pm = createPopulatedModel();
        int originalHash = pm.hashCode();

        // mutate one field
        pm.setValue("newValue");
        int afterChangeHash = pm.hashCode();

        // hashCodes should differ because the logical state changed
        assertNotEquals(originalHash, afterChangeHash);

        // reverting to original value restores original hash
        pm.setValue("myValue");
        assertEquals(originalHash, pm.hashCode());
    }

    @Test
    public void testEqualsConsidersSuperClassFields() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // Ensure they are equal initially
        assertTrue(a.equals(b));

        // Change only the super‑class field (name)
        b.setName("anotherName");
        assertFalse(a.equals(b));
    }
}
