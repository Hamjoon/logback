package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link NamedComponentModel}
     * accessible for testing.
     */
    private static class TestableNamedComponentModel extends NamedComponentModel {
        public NamedComponentModel makeNewInstancePublic() {
            return super.makeNewInstance();
        }

        public void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    /* -------------------------------------------------------------
     *  Tests for getName / setName
     * ------------------------------------------------------------- */
    @Test
    public void testSetAndGetName_NormalValue() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myComponent");
        assertEquals("myComponent", model.getName());
    }

    @Test
    public void testSetAndGetName_NullValue() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName(null);
        assertNull("Name should be null after setting null", model.getName());
    }

    @Test
    public void testSetAndGetName_EmptyString() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("");
        assertEquals("Empty string should be stored unchanged", "", model.getName());
    }

    @Test
    public void testSetAndGetName_LongString() {
        NamedComponentModel model = new NamedComponentModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a' + (i % 26));
        }
        String longName = sb.toString();
        model.setName(longName);
        assertEquals(longName, model.getName());
    }

    /* -------------------------------------------------------------
     *  Tests for toString()
     * ------------------------------------------------------------- */
    @Test
    public void testToString_IncludesAllRelevantFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("myClass");
        model.setTag("myTag");
        model.addText("some body text");

        String result = model.toString();

        assertThat(result, allOf(
                containsString("name=myName"),
                containsString("className=myClass"),
                containsString("tag=myTag"),
                containsString("bodyText=some body text")
        ));
    }

    @Test
    public void testToString_WithNullFields() {
        NamedComponentModel model = new NamedComponentModel(); // everything stays null
        String result = model.toString();

        // The string should still be well‑formed and contain the literal "null" for each field
        assertThat(result, allOf(
                containsString("name=null"),
                containsString("className=null"),
                containsString("tag=null"),
                containsString("bodyText=null")
        ));
    }

    /* -------------------------------------------------------------
     *  Tests for equals() and hashCode()
     * ------------------------------------------------------------- */
    @Test
    public void testEquals_Reflexive() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("same");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEquals_SymmetricAndConsistent() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("x");
        b.setName("x");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentNames() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("a");
        b.setName("b");

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_NullNameBoth() {
        NamedComponentModel a = new NamedComponentModel(); // name == null
        NamedComponentModel b = new NamedComponentModel(); // name == null

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_NullArgument() {
        NamedComponentModel model = new NamedComponentModel();
        assertFalse(model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        NamedComponentModel model = new NamedComponentModel();
        ComponentModel other = new ComponentModel(); // not a NamedComponentModel
        assertFalse(model.equals(other));
    }

    @Test
    public void testHashCode_Consistency() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("consistent");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCode_DifferentWhenNameDiffers() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        a.setName("first");
        b.setName("second");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------------------
     *  Tests for makeNewInstance() (protected)
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance_CreatesFreshInstance() {
        TestableNamedComponentModel wrapper = new TestableNamedComponentModel();
        NamedComponentModel fresh = wrapper.makeNewInstancePublic();

        assertNotNull("makeNewInstance should return a non‑null object", fresh);
        assertTrue("Returned object must be an instance of NamedComponentModel",
                fresh instanceof NamedComponentModel);
        assertNull("Name of a freshly created instance should be null", fresh.getName());
        assertNull("ClassName of a freshly created instance should be null", fresh.getClassName());
        assertNull("Tag of a freshly created instance should be null", fresh.getTag());
        assertNull("BodyText of a freshly created instance should be null", fresh.getBodyText());
    }

    /* -------------------------------------------------------------
     *  Tests for mirror(Model) (protected)
     * ------------------------------------------------------------- */
    @Test
    public void testMirror_CopiesAllRelevantProperties() {
        // source model – fully populated
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        // target model – initially empty
        TestableNamedComponentModel target = new TestableNamedComponentModel();

        // perform mirroring
        target.mirrorPublic(source);

        // verify that every field has been copied
        assertEquals("sourceName", target.getName());
        assertEquals("sourceClass", target.getClassName());
        assertEquals("sourceTag", target.getTag());
        assertEquals("sourceBody", target.getBodyText());
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_WithIncompatibleModel_ThrowsClassCastException() {
        // source is a plain ComponentModel (not a NamedComponentModel)
        ComponentModel incompatible = new ComponentModel();
        incompatible.setClassName("incompatibleClass");
        incompatible.setTag("incompatibleTag");
        incompatible.addText("incompatibleBody");

        TestableNamedComponentModel target = new TestableNamedComponentModel();

        // This should fail because mirror expects a NamedComponentModel and casts it
        target.mirrorPublic(incompatible);
    }

    /* -------------------------------------------------------------
     *  Additional sanity test: duplicate() from Model should work
     *  (not strictly required for NamedComponentModel, but ensures the
     *   inherited behaviour does not interfere with our overrides)
     * ------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("dupName");
        original.setClassName("dupClass");
        original.setTag("dupTag");
        original.addText("dupBody");

        Model copy = Model.duplicate(original);
        assertTrue("Duplicated model should be equal to original", original.equals(copy));
        assertEquals(original.hashCode(), copy.hashCode());
    }
}
