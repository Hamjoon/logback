package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefineModelTest {

    @Test
    public void testGetSetScopeStr() {
        DefineModel dm = new DefineModel();

        // default is null
        assertNull(dm.getScopeStr());

        // set and get a normal value
        dm.setScopeStr("myScope");
        assertEquals("myScope", dm.getScopeStr());

        // set to empty string
        dm.setScopeStr("");
        assertEquals("", dm.getScopeStr());

        // set back to null
        dm.setScopeStr(null);
        assertNull(dm.getScopeStr());
    }

    @Test
    public void testMakeNewInstance() {
        DefineModel original = new DefineModel();
        DefineModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof DefineModel);
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // ----- source model with many fields set -----
        DefineModel source = new DefineModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.setScopeStr("sourceScope");
        source.addText("some body text");

        // add a sub‑model (use a simple ComponentModel as sub model)
        ComponentModel sub = new ComponentModel();
        sub.setName("subModel");
        source.addSubModel(sub);

        // ----- target model before mirroring -----
        DefineModel target = new DefineModel();
        target.setName("different");
        target.setClassName("differentClass");
        target.setTag("differentTag");
        target.setLineNumber(0);
        target.setScopeStr("differentScope");
        target.addText("other text");

        // ----- perform mirror -----
        target.mirror(source);

        // ----- verify that all fields were copied -----
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getBodyText(), target.getBodyText());

        // sub‑model list should have the same size and same content (reference copy)
        assertEquals(source.getSubModels().size(), target.getSubModels().size());
        assertSame(source.getSubModels().get(0), target.getSubModels().get(0));
        assertEquals("subModel", target.getSubModels().get(0).getName());
    }

    @Test
    public void testEqualsAndHashCode_SameValues() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setClassName("class");
        a.setTag("tag");
        a.setLineNumber(10);
        a.setScopeStr("scope");

        DefineModel b = new DefineModel();
        b.setName("name");
        b.setClassName("class");
        b.setTag("tag");
        b.setLineNumber(10);
        b.setScopeStr("scope");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric and transitive for equal objects
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // hash codes must match for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentScopeStr() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setScopeStr("scopeA");

        DefineModel b = new DefineModel();
        b.setName("name");
        b.setScopeStr("scopeB");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentSuperFields() {
        DefineModel a = new DefineModel();
        a.setName("nameA");
        a.setScopeStr("sharedScope");

        DefineModel b = new DefineModel();
        b.setName("nameB");
        b.setScopeStr("sharedScope");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentClass() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setScopeStr("scope");

        ComponentModel other = new ComponentModel();
        other.setName("name");
        // ComponentModel does not have scopeStr, but equals should return false
        assertFalse(a.equals(other));
    }

    @Test
    public void testEquals_NullAndOtherObject() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setScopeStr("scope");

        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        DefineModel a = new DefineModel();
        a.setName("name");
        a.setScopeStr("scope");

        DefineModel b = new DefineModel();
        b.setName("name");
        b.setScopeStr("scope");

        // equal objects must have same hash code
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // change a field -> hash code should likely change
        a.setScopeStr("different");
        assertNotEquals(a.hashCode(), b.hashCode());
    }
}
