package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myName");
        assertEquals("myName", model.getName());

        model.setName("");
        assertEquals("", model.getName());

        model.setName(null);
        assertNull(model.getName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("original");
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.addText("originalBody");

        NamedComponentModel fresh = original.makeNewInstance();
        assertNotSame("makeNewInstance should return a different instance", original, fresh);
        assertTrue("Returned instance must be of type NamedComponentModel", fresh instanceof NamedComponentModel);
        assertNull("Fresh instance should have null name", fresh.getName());
        assertNull("Fresh instance should have null className", fresh.getClassName());
        assertNull("Fresh instance should have null tag", fresh.getTag());
        assertNull("Fresh instance should have null bodyText", fresh.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with populated fields
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        // target model (initially empty)
        NamedComponentModel target = source.makeNewInstance(); // fresh instance
        // invoke protected mirror (allowed because test is in same package)
        target.mirror(source);

        // verify that all fields have been copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Class name should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testToStringContainsAllState() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        model.addText("myBody");

        String s = model.toString();

        // The toString implementation is defined in NamedComponentModel, verify the format
        assertThat(s, startsWith("NamedComponentModel [name=myName"));
        assertThat(s, containsString("className=myClass"));
        assertThat(s, containsString("tag=myTag"));
        assertThat(s, containsString("bodyText=myBody"));
        assertThat(s, endsWith("]"));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("same");
        a.setClassName("classA");
        a.setTag("tagA");
        a.addText("bodyA");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("same");
        b.setClassName("classA");
        b.setTag("tagA");
        b.addText("bodyA");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        NamedComponentModel c = new NamedComponentModel();
        c.setName("same");
        c.setClassName("classA");
        c.setTag("tagA");
        c.addText("bodyA");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(a.hashCode(), c.hashCode());

        // Different name -> not equal
        NamedComponentModel diffName = new NamedComponentModel();
        diffName.setName("different");
        diffName.setClassName("classA");
        diffName.setTag("tagA");
        diffName.addText("bodyA");
        assertFalse(a.equals(diffName));

        // Different superclass field (className) -> not equal even if name same
        NamedComponentModel diffClass = new NamedComponentModel();
        diffClass.setName("same");
        diffClass.setClassName("differentClass");
        diffClass.setTag("tagA");
        diffClass.addText("bodyA");
        assertFalse(a.equals(diffClass));

        // Different type
        ComponentModel otherType = new ComponentModel();
        otherType.setClassName("classA");
        otherType.setTag("tagA");
        otherType.addText("bodyA");
        assertFalse(a.equals(otherType));

        // Null comparison
        assertFalse(a.equals(null));
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.addText("dupBody");

        Model duplicate = Model.duplicate(original);
        assertNotSame("duplicate should be a different instance", original, duplicate);
        assertTrue("duplicate should be equal to original", original.equals(duplicate));
        assertTrue("original should be equal to duplicate", duplicate.equals(original));

        // Ensure that modifying the duplicate does not affect the original
        if (duplicate instanceof NamedComponentModel) {
            NamedComponentModel dupModel = (NamedComponentModel) duplicate;
            dupModel.setName("changed");
            assertNotEquals("After change, names should differ", original.getName(), dupModel.getName());
        }
    }
}
