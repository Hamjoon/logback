package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /** 
     * Verify that {@code makeNewInstance()} creates a fresh {@link DefineModel}
     * that is of the correct type and not the same instance as the caller.
     */
    @Test
    public void testMakeNewInstance() {
        DefineModel original = new DefineModel();
        DefineModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertTrue(copy instanceof DefineModel);
        assertNotSame(original, copy);
    }

    /**
     * Basic getter / setter contract for {@code scopeStr}.
     * Covers null, empty and a regular string.
     */
    @Test
    public void testScopeStrGetterSetter() {
        DefineModel model = new DefineModel();

        // null
        model.setScopeStr(null);
        assertNull(model.getScopeStr());

        // empty string
        model.setScopeStr("");
        assertEquals("", model.getScopeStr());

        // regular string
        String value = "session";
        model.setScopeStr(value);
        assertEquals(value, model.getScopeStr());
    }

    /**
     * {@code mirror()} must copy all fields from the source model,
     * including those defined in super‑classes (name, className, tag, lineNumber).
     */
    @Test
    public void testMirrorCopiesAllFields() {
        // source model – fully populated
        DefineModel source = new DefineModel();
        source.setName("myName");
        source.setClassName("myClass");
        source.setScopeStr("myScope");
        source.setTag("myTag");
        source.setLineNumber(42);

        // target model – initially empty
        DefineModel target = new DefineModel();
        target.mirror(source);

        // verify own field
        assertEquals("myScope", target.getScopeStr());

        // verify inherited fields
        assertEquals("myName", target.getName());
        assertEquals("myClass", target.getClassName());
        assertEquals("myTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    /**
     * Equality and hash‑code contract.
     * <ul>
     *   <li>reflexive, symmetric, transitive</li>
     *   <li>consistency with {@code hashCode()}</li>
     *   <li>different class returns {@code false}</li>
     *   <li>null handling</li>
     *   <li>different {@code scopeStr} values break equality</li>
     *   <li>null {@code scopeStr} is handled correctly</li>
     * </ul>
     */
    @Test
    public void testEqualsAndHashCode() {
        // two identical objects
        DefineModel a = new DefineModel();
        a.setName("alpha");
        a.setClassName("classA");
        a.setScopeStr("scopeX");
        a.setTag("tagA");
        a.setLineNumber(1);

        DefineModel b = new DefineModel();
        b.setName("alpha");
        b.setClassName("classA");
        b.setScopeStr("scopeX");
        b.setTag("tagA");
        b.setLineNumber(1);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        DefineModel c = new DefineModel();
        c.setName("alpha");
        c.setClassName("classA");
        c.setScopeStr("scopeX");
        c.setTag("tagA");
        c.setLineNumber(1);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // inequality when a field differs (scopeStr)
        b.setScopeStr("differentScope");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());

        // null handling
        assertFalse(a.equals(null));

        // different class
        ComponentModel other = new ComponentModel();
        other.setName("alpha");
        other.setClassName("classA");
        assertFalse(a.equals(other));

        // both scopeStr null – should still be equal if other fields match
        DefineModel d = new DefineModel();
        d.setName("alpha");
        d.setClassName("classA");
        d.setScopeStr(null);
        d.setTag("tagA");
        d.setLineNumber(1);

        DefineModel e = new DefineModel();
        e.setName("alpha");
        e.setClassName("classA");
        e.setScopeStr(null);
        e.setTag("tagA");
        e.setLineNumber(1);

        assertTrue(d.equals(e));
        assertEquals(d.hashCode(), e.hashCode());
    }

    /**
     * Verify that {@code Model.duplicate()} creates a deep copy that is
     * equal to the original but not the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        DefineModel original = new DefineModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setScopeStr("dupScope");
        original.setTag("dupTag");
        original.setLineNumber(99);

        Model copy = Model.duplicate(original);
        assertNotSame(original, copy);
        assertTrue(copy instanceof DefineModel);
        DefineModel copyDefine = (DefineModel) copy;

        // All fields should be equal
        assertEquals(original.getName(), copyDefine.getName());
        assertEquals(original.getClassName(), copyDefine.getClassName());
        assertEquals(original.getScopeStr(), copyDefine.getScopeStr());
        assertEquals(original.getTag(), copyDefine.getTag());
        assertEquals(original.getLineNumber(), copyDefine.getLineNumber());

        // Equality should hold
        assertTrue(original.equals(copyDefine));
        assertTrue(copyDefine.equals(original));
        assertEquals(original.hashCode(), copyDefine.hashCode());
    }
}
