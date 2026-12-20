package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /* --------------------------------------------------------------
     *  makeNewInstance()
     * -------------------------------------------------------------- */
    @Test
    public void makeNewInstance_returnsFreshInstance() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.addText("originalBody");

        NamedComponentModel copy = original.makeNewInstance();

        // a new, distinct object is created
        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertTrue("Instance must be of type NamedComponentModel", copy instanceof NamedComponentModel);

        // the freshly created instance must have default (null) values
        assertNull(copy.getName());
        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertNull(copy.getBodyText());
    }

    /* --------------------------------------------------------------
     *  getName() / setName()
     * -------------------------------------------------------------- */
    @Test
    public void setName_and_getName_workForTypicalAndEdgeValues() {
        NamedComponentModel model = new NamedComponentModel();

        // typical value
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());

        // empty string
        model.setName("");
        assertEquals("", model.getName());

        // null value
        model.setName(null);
        assertNull(model.getName());
    }

    /* --------------------------------------------------------------
     *  mirror(Model)
     * -------------------------------------------------------------- */
    @Test
    public void mirror_copiesAllRelevantFieldsFromSource() {
        // ----- source model -----
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.addText("sourceBody");
        // add a sub‑model to verify that super.mirror also copies the list
        NamedComponentModel sub = new NamedComponentModel();
        sub.setName("subName");
        source.addSubModel(sub);

        // ----- target model (initially different) -----
        NamedComponentModel target = new NamedComponentModel();
        target.setName("targetName");
        target.setClassName("targetClass");
        target.setTag("targetTag");
        target.addText("targetBody");
        target.addSubModel(new NamedComponentModel()); // dummy sub‑model

        // ----- perform mirroring -----
        target.mirror(source);

        // ----- assertions on primitive fields -----
        assertEquals("Name should be mirrored", "sourceName", target.getName());
        assertEquals("Class name should be mirrored", "sourceClass", target.getClassName());
        assertEquals("Tag should be mirrored", "sourceTag", target.getTag());
        assertEquals("Body text should be mirrored", "sourceBody", target.getBodyText());

        // ----- assertions on sub‑models list -----
        assertEquals("Sub‑model list size must match source", source.getSubModels().size(),
                target.getSubModels().size());
        // verify that the sub‑model itself was mirrored (name field)
        Model mirroredSub = target.getSubModels().get(0);
        assertTrue("Mirrored sub‑model must be a NamedComponentModel", mirroredSub instanceof NamedComponentModel);
        assertEquals("subName", ((NamedComponentModel) mirroredSub).getName());
    }

    @Test(expected = NullPointerException.class)
    public void mirror_nullArgument_throwsNPE() {
        NamedComponentModel model = new NamedComponentModel();
        model.mirror(null); // should raise NPE because of cast inside the method
    }

    /* --------------------------------------------------------------
     *  toString()
     * -------------------------------------------------------------- */
    @Test
    public void toString_containsAllRelevantFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("testName");
        model.setClassName("testClass");
        model.setTag("testTag");
        model.addText("testBody");

        String result = model.toString();

        // Verify the exact format (order is important)
        String expectedPrefix = "NamedComponentModel [name=testName, className=testClass, tag=testTag, bodyText=testBody]";
        assertThat(result, startsWith(expectedPrefix));
    }

    /* --------------------------------------------------------------
     *  equals() and hashCode()
     * -------------------------------------------------------------- */
    @Test
    public void equals_and_hashCode_behaveAccordingToContract() {
        // Two objects with identical state
        NamedComponentModel a = new NamedComponentModel();
        a.setName("same");
        a.setClassName("cls");
        a.setTag("tg");
        a.addText("txt");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("same");
        b.setClassName("cls");
        b.setTag("tg");
        b.addText("txt");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different name -> not equal
        NamedComponentModel c = new NamedComponentModel();
        c.setName("different");
        c.setClassName("cls");
        c.setTag("tg");
        c.addText("txt");
        assertFalse(a.equals(c));

        // Different superclass field (className) -> not equal
        NamedComponentModel d = new NamedComponentModel();
        d.setName("same");
        d.setClassName("differentClass");
        d.setTag("tg");
        d.addText("txt");
        assertFalse(a.equals(d));

        // Comparison with null
        assertFalse(a.equals(null));

        // Comparison with different class
        ComponentModel other = new ComponentModel();
        other.setClassName("cls");
        other.setTag("tg");
        other.addText("txt");
        assertFalse(a.equals(other));
    }

    @Test
    public void equals_handlesNullNameGracefully() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName(null);
        a.setClassName("cls");
        a.setTag("tg");
        a.addText("txt");

        NamedComponentModel b = new NamedComponentModel();
        b.setName(null);
        b.setClassName("cls");
        b.setTag("tg");
        b.addText("txt");

        assertTrue("Both objects have null name but otherwise identical – should be equal", a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }
}
