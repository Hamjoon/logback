package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

public class DefineModelTest {

    @Test
    public void testMakeNewInstance_returnsNewDefineModel() {
        DefineModel original = new DefineModel();
        DefineModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof DefineModel);
    }

    @Test
    public void testGetSetScopeStr() {
        DefineModel model = new DefineModel();

        // default is null
        assertNull(model.getScopeStr());

        model.setScopeStr("global");
        assertEquals("global", model.getScopeStr());

        model.setScopeStr(null);
        assertNull(model.getScopeStr());

        model.setScopeStr("");
        assertEquals("", model.getScopeStr());
    }

    @Test
    public void testMirrorCopiesScopeAndSuperProperties() {
        // source model with several properties set
        DefineModel source = new DefineModel();
        source.setName("myDefine");
        source.setClassName("my.ClassName");
        source.setTag("defineTag");
        source.setLineNumber(42);
        source.setScopeStr("session");

        // target model initially different
        DefineModel target = new DefineModel();
        target.setName("otherName");
        target.setClassName("other.Class");
        target.setTag("otherTag");
        target.setLineNumber(0);
        target.setScopeStr("otherScope");

        // perform mirror
        target.mirror(source);

        // verify that super properties are mirrored
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        // verify that DefineModel specific property is mirrored
        assertEquals(source.getScopeStr(), target.getScopeStr());
    }

    @Test
    public void testEqualsAndHashCode() {
        DefineModel a = new DefineModel();
        a.setName("defineA");
        a.setScopeStr("global");

        // same reference
        assertTrue(a.equals(a));
        assertEquals(a.hashCode(), a.hashCode());

        // equal object (same super fields and same scopeStr)
        DefineModel b = new DefineModel();
        b.setName("defineA");
        b.setScopeStr("global");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different name
        DefineModel c = new DefineModel();
        c.setName("differentName");
        c.setScopeStr("global");
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));

        // different scopeStr
        DefineModel d = new DefineModel();
        d.setName("defineA");
        d.setScopeStr("session");
        assertFalse(a.equals(d));
        assertFalse(d.equals(a));

        // null comparison
        assertFalse(a.equals(null));

        // different class
        ComponentModel other = new ComponentModel();
        other.setName("defineA"); // same name as a, but different class
        assertFalse(a.equals(other));
    }

    @Test
    public void testEqualsConsidersSuperEqualsImplementation() {
        // Two DefineModel objects with identical super state but different
        // scopeStr should not be equal.
        DefineModel m1 = new DefineModel();
        m1.setName("sameName");
        m1.setScopeStr("scope1");

        DefineModel m2 = new DefineModel();
        m2.setName("sameName");
        m2.setScopeStr("scope2");

        assertFalse(m1.equals(m2));
        assertFalse(m2.equals(m1));
    }

    @Test
    public void testHashCodeChangesWhenScopeStrChanges() {
        DefineModel model = new DefineModel();
        model.setName("hashTest");
        model.setScopeStr("first");

        int hash1 = model.hashCode();

        model.setScopeStr("second");
        int hash2 = model.hashCode();

        assertNotEquals(hash1, hash2);
    }
}
