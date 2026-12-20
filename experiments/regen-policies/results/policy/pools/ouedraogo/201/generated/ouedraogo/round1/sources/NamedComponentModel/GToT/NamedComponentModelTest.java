package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /*** 1. Basic getter / setter tests ***/

    @Test
    public void testSetAndGetName_NormalValue() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myComponent");
        assertEquals("myComponent", model.getName());
    }

    @Test
    public void testSetAndGetName_NullValue() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName(null);
        assertNull(model.getName());
    }

    /*** 2. toString tests ***/

    @Test
    public void testToString_DefaultValues() {
        NamedComponentModel model = new NamedComponentModel();
        // all fields are null by default (including those inherited from ComponentModel)
        String expected = "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]";
        assertEquals(expected, model.toString());
    }

    @Test
    public void testToString_WithAllFieldsSet() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        model.addText("myBody");

        String expected = "NamedComponentModel [name=myName, className=myClass, tag=myTag, bodyText=myBody]";
        assertEquals(expected, model.toString());
    }

    /*** 3. equals() tests ***/

    @Test
    public void testEquals_SameReference() {
        NamedComponentModel model = new NamedComponentModel();
        assertTrue(model.equals(model));
    }

    @Test
    public void testEquals_Null() {
        NamedComponentModel model = new NamedComponentModel();
        assertFalse(model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        NamedComponentModel model = new NamedComponentModel();
        ComponentModel other = new ComponentModel(); // different concrete class
        assertFalse(model.equals(other));
    }

    @Test
    public void testEquals_DifferentName() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("A");
        b.setName("B");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_SameName() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("same");
        b.setName("same");
        // also make sure inherited fields are equal (they are null by default)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_NameNullBoth() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        // both names are null
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_NameNullOneSide() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName(null);
        b.setName("notNull");
        assertFalse(a.equals(b));
    }

    /*** 4. hashCode() tests ***/

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("sameName");
        b.setName("sameName");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentWhenNameDiffers() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("name1");
        b.setName("name2");
        // hash codes may collide by chance, but most of the time they differ
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /*** 5. duplicate (via Model.duplicate) tests – validates protected mirror & makeNewInstance ***/

    @Test
    public void testDuplicate_CopiesAllRelevantFields() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.addText("dupBody");

        Model duplicated = Model.duplicate(original);
        assertTrue(duplicated instanceof NamedComponentModel);
        NamedComponentModel copy = (NamedComponentModel) duplicated;

        // verify that all fields were copied
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    /*** 6. mirror() indirect test – ensure that after mirroring, the source and target are equal ***/

    @Test
    public void testMirror_ResultsInEqualObjects() {
        NamedComponentModel source = new NamedComponentModel();
        source.setName("mirrorName");
        source.setClassName("mirrorClass");
        source.setTag("mirrorTag");
        source.addText("mirrorBody");

        NamedComponentModel target = new NamedComponentModel();
        // use protected mirror via reflection (since it's protected we can call via subclass)
        target.mirror(source); // allowed because test is in same package

        assertEquals(source, target);
        assertEquals(source.getClassName(), target.getClassName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getBodyText(), target.getBodyText());
    }
}
