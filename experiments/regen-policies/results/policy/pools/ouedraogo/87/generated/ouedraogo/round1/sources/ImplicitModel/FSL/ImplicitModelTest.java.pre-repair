package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelTest {

    /* -------------------------------------------------------------
     *  Basic object creation and makeNewInstance()
     * ------------------------------------------------------------- */
    @Test
    public void makeNewInstanceCreatesNewImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        ImplicitModel copy = original.makeNewInstance();

        assertNotNull(copy);
        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertTrue("Instance must be of type ImplicitModel", copy instanceof ImplicitModel);
    }

    /* -------------------------------------------------------------
     *  Property getters / setters inherited from ComponentModel / Model
     * ------------------------------------------------------------- */
    @Test
    public void classNameGetterSetterWorks() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getClassName());

        m.setClassName("com.example.Foo");
        assertEquals("com.example.Foo", m.getClassName());

        // change value
        m.setClassName("com.example.Bar");
        assertEquals("com.example.Bar", m.getClassName());
    }

    @Test
    public void tagGetterSetterWorks() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getTag());

        m.setTag("myTag");
        assertEquals("myTag", m.getTag());

        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void lineNumberGetterSetterWorks() {
        ImplicitModel m = new ImplicitModel();
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());
    }

    @Test
    public void bodyTextAddAndRetrieveWorks() {
        ImplicitModel m = new ImplicitModel();
        assertNull(m.getBodyText());

        m.addText("first");
        m.addText(" second");
        assertEquals("first second", m.getBodyText());
    }

    @Test
    public void subModelAddAndRetrieveWorks() {
        ImplicitModel parent = new ImplicitModel();
        ImplicitModel child = new ImplicitModel();

        assertTrue(parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        assertEquals(1, parent.getSubModels().size());
        assertSame(child, parent.getSubModels().get(0));
    }

    /* -------------------------------------------------------------
     *  Skip / Handle flags
     * ------------------------------------------------------------- */
    @Test
    public void skipAndHandleFlagsBehaviour() {
        ImplicitModel m = new ImplicitModel();

        // initially nothing is marked
        assertFalse(m.isSkipped());
        assertFalse(m.isHandled());
        assertTrue(m.isUnhandled());

        // mark as handled
        m.markAsHandled();
        assertTrue(m.isHandled());
        assertFalse(m.isUnhandled());

        // mark as skipped (should not affect handled flag)
        m.markAsSkipped();
        assertTrue(m.isSkipped());
        assertTrue(m.isHandled()); // handled stays true
        assertFalse(m.isUnhandled());

        // deep mark as skipped (same effect for leaf node)
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());
    }

    /* -------------------------------------------------------------
     *  mirror() copies state from another Model
     * ------------------------------------------------------------- */
    @Test
    public void mirrorCopiesAllRelevantFields() {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("source body");
        ImplicitModel child = new ImplicitModel();
        source.addSubModel(child);

        ImplicitModel target = new ImplicitModel();
        // set different initial state to ensure it changes
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("target body");

        target.mirror(source);

        // verify primitive / simple fields
        assertEquals("source.Class", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals(123, target.getLineNumber());
        assertEquals("source body", target.getBodyText());

        // verify sub‑model list was copied (shallow copy of list elements)
        assertEquals(1, target.getSubModels().size());
        assertSame(child, target.getSubModels().get(0));
    }

    /* -------------------------------------------------------------
     *  duplicate() static method creates a deep copy
     * ------------------------------------------------------------- */
    @Test
    public void duplicateCreatesEqualButDistinctInstance() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("dup body");
        ImplicitModel sub = new ImplicitModel();
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        assertNotSame(original, copy);
        assertTrue(copy instanceof ImplicitModel);
        ImplicitModel copyImp = (ImplicitModel) copy;

        // fields must be equal
        assertEquals(original.getClassName(), copyImp.getClassName());
        assertEquals(original.getTag(), copyImp.getTag());
        assertEquals(original.getLineNumber(), copyImp.getLineNumber());
        assertEquals(original.getBodyText(), copyImp.getBodyText());

        // sub‑model list must contain the same element (duplicate uses shallow copy of sub‑models)
        assertEquals(1, copyImp.getSubModels().size());
        assertSame(sub, copyImp.getSubModels().get(0));
    }

    /* -------------------------------------------------------------
     *  equals() and hashCode() contract
     * ------------------------------------------------------------- */
    @Test
    public void equalsAndHashCodeRespectState() {
        ImplicitModel a = new ImplicitModel();
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.setLineNumber(5);
        a.addText("same body");

        ImplicitModel b = new ImplicitModel();
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.setLineNumber(5);
        b.addText("same body");

        // equality and hashCode must match
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change a field -> not equal any more
        b.setTag("differentTag");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equalsHandlesNullAndDifferentTypes() {
        ImplicitModel model = new ImplicitModel();

        assertFalse(model.equals(null));
        assertFalse(model.equals("a String"));
        assertTrue(model.equals(model)); // reflexive
    }

    /* -------------------------------------------------------------
     *  toString() should contain class name – basic sanity check
     * ------------------------------------------------------------- */
    @Test
    public void toStringContainsClassName() {
        ImplicitModel m = new ImplicitModel();
        m.setClassName("my.Class");

        String s = m.toString();
        assertNotNull(s);
        assertThat(s, containsString("my.Class"));
    }

    /* -------------------------------------------------------------
     *  idString() should never be null and should reflect tag when set
     * ------------------------------------------------------------- */
    @Test
    public void idStringIsNeverNullAndReflectsTag() {
        ImplicitModel m = new ImplicitModel();
        assertNotNull(m.idString());

        m.setTag("myTag");
        String id = m.idString();
        assertNotNull(id);
        assertThat(id, containsString("myTag"));
    }
}
