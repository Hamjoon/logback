package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /*** 1. Extraction of public methods ***/
    // public String getScopeStr()
    // public void setScopeStr(String)
    // public int hashCode()
    // public boolean equals(Object)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGetterSetterScopeStr() {
        DefineModel dm = new DefineModel();
        assertNull("Initial scopeStr should be null", dm.getScopeStr());

        dm.setScopeStr("myScope");
        assertEquals("Getter should return the value set by setter", "myScope", dm.getScopeStr());

        dm.setScopeStr(null);
        assertNull("Setter should allow null values", dm.getScopeStr());
    }

    @Test
    public void testMakeNewInstanceCreatesDifferentObject() {
        DefineModel dm = new DefineModel();
        DefineModel newInstance = dm.makeNewInstance();
        assertNotSame("makeNewInstance should return a new object", dm, newInstance);
        assertTrue("New instance must be of type DefineModel", newInstance instanceof DefineModel);
        // New instance should have default (null) fields
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getName());
        assertNull(newInstance.getClassName());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with various fields set
        DefineModel source = new DefineModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setScopeStr("sourceScope");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model with different initial values
        DefineModel target = new DefineModel();
        target.setName("targetName");
        target.setClassName("targetClass");
        target.setScopeStr("targetScope");
        target.setTag("targetTag");
        target.setLineNumber(1);

        // perform mirror
        target.mirror(source);

        // verify that all fields are now equal to source's fields
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("ClassName should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("ScopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("LineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCodeBasicContract() {
        DefineModel a = new DefineModel();
        a.setName("model");
        a.setClassName("cls");
        a.setScopeStr("scope");

        DefineModel b = new DefineModel();
        b.setName("model");
        b.setClassName("cls");
        b.setScopeStr("scope");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & Transitive
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));

        // Consistent hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Inequality with different scopeStr
        b.setScopeStr("different");
        assertFalse("Objects with different scopeStr must not be equal", a.equals(b));
        assertNotEquals("HashCodes should differ when objects differ", a.hashCode(), b.hashCode());
    }

    /*** 3. Edge‑case and exception scenario tests ***/

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr("s");

        // compare with null
        assertFalse("Equals should return false when compared with null", dm.equals(null));

        // compare with object of another class
        Object other = new Object();
        assertFalse("Equals should return false when compared with different class", dm.equals(other));
    }

    @Test
    public void testHashCodeWhenScopeStrIsNull() {
        DefineModel dm = new DefineModel();
        dm.setName("n");
        dm.setClassName("c");
        dm.setScopeStr(null); // explicit null

        // Should not throw NPE
        int hash = dm.hashCode();
        // Use a matcher to ensure hash is an int (any int is acceptable)
        assertThat("hashCode should return an int value even when scopeStr is null", hash, any(Integer.class));
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithIncompatibleModelThrowsException() {
        DefineModel dm = new DefineModel();
        ComponentModel other = new ComponentModel(); // not a DefineModel
        // This should raise ClassCastException inside DefineModel.mirror
        dm.mirror(other);
    }

    @Test
    public void testScopeStrEqualityWithEmptyString() {
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        dm1.setScopeStr("");
        dm2.setScopeStr("");

        assertTrue("Both models have empty scopeStr and should be equal", dm1.equals(dm2));
        assertEquals("HashCodes must match for empty scopeStr", dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testToStringDoesNotThrow() {
        // toString is inherited from ComponentModel/Model; we only verify it runs without exception
        DefineModel dm = new DefineModel();
        dm.setName("test");
        dm.setScopeStr("scope");
        String repr = dm.toString();
        assertNotNull("toString should never return null", repr);
        // Basic sanity check that the string contains class name
        assertThat(repr, containsString(DefineModel.class.getSimpleName()));
    }
}
