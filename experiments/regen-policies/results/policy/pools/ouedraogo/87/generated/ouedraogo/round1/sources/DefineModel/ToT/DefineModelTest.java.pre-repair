package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link DefineModel}
     * whose fields are independent of the source instance.
     */
    @Test
    public void testMakeNewInstanceCreatesIndependentInstance() throws Exception {
        DefineModel source = new DefineModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setScopeStr("sourceScope");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // Use the protected makeNewInstance via reflection (duplicate does this internally)
        DefineModel copy = (DefineModel) Model.duplicate(source);

        // The copy must be a different object
        assertNotSame(source, copy);

        // All fields that are part of the model hierarchy must be copied
        assertEquals(source.getName(), copy.getName());
        assertEquals(source.getClassName(), copy.getClassName());
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());

        // The field defined in DefineModel must also be copied
        assertEquals(source.getScopeStr(), copy.getScopeStr());
    }

    /**
     * Verify getter and setter for {@code scopeStr}.
     */
    @Test
    public void testGetSetScopeStr() {
        DefineModel model = new DefineModel();

        // default should be null
        assertNull(model.getScopeStr());

        // set a non‑null value
        model.setScopeStr("myScope");
        assertEquals("myScope", model.getScopeStr());

        // set to null explicitly
        model.setScopeStr(null);
        assertNull(model.getScopeStr());
    }

    /**
     * Verify that {@code equals(Object)} follows the contract:
     * - reflexive, symmetric, transitive,
     * - returns false for null and different classes,
     * - compares both inherited fields and {@code scopeStr}.
     */
    @Test
    public void testEqualsContract() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setClassName("class");
        a.setScopeStr("scope");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive
        DefineModel b = new DefineModel();
        b.setName("name");
        b.setClassName("class");
        b.setScopeStr("scope");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        DefineModel c = new DefineModel();
        c.setName("name");
        c.setClassName("class");
        c.setScopeStr("scope");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // different scopeStr
        DefineModel d = new DefineModel();
        d.setName("name");
        d.setClassName("class");
        d.setScopeStr("different");
        assertFalse(a.equals(d));

        // different name (inherited)
        DefineModel e = new DefineModel();
        e.setName("other");
        e.setClassName("class");
        e.setScopeStr("scope");
        assertFalse(a.equals(e));

        // null comparison
        assertFalse(a.equals(null));

        // different class
        ComponentModel otherClass = new ComponentModel();
        otherClass.setClassName("class");
        assertFalse(a.equals(otherClass));
    }

    /**
     * {@code hashCode()} must be consistent with {@code equals()}.
     */
    @Test
    public void testHashCodeConsistency() {
        DefineModel x = new DefineModel();
        x.setName("xName");
        x.setClassName("xClass");
        x.setScopeStr("xScope");

        DefineModel y = new DefineModel();
        y.setName("xName");
        y.setClassName("xClass");
        y.setScopeStr("xScope");

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());

        // Change a field that participates in equals – hashCode must change
        y.setScopeStr("differentScope");
        assertFalse(x.equals(y));
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    /**
     * Ensure that the {@code mirror(Model)} implementation copies both
     * inherited fields and the {@code scopeStr} field.
     * The public {@link Model#duplicate(Model)} method uses {@code mirror}
     * internally, so we can test the effect indirectly.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        DefineModel original = new DefineModel();
        original.setName("origName");
        original.setClassName("origClass");
        original.setScopeStr("origScope");
        original.setTag("origTag");
        original.setLineNumber(99);

        // Duplicate creates a new instance and mirrors the original
        DefineModel mirrored = (DefineModel) Model.duplicate(original);

        // Verify inherited fields
        assertEquals(original.getName(), mirrored.getName());
        assertEquals(original.getClassName(), mirrored.getClassName());
        assertEquals(original.getTag(), mirrored.getTag());
        assertEquals(original.getLineNumber(), mirrored.getLineNumber());

        // Verify DefineModel specific field
        assertEquals(original.getScopeStr(), mirrored.getScopeStr());
    }
}
