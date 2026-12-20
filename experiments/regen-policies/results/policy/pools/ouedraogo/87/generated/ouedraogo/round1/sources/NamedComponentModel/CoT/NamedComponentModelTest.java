package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /** 
     * Helper subclass to expose protected methods of NamedComponentModel for testing.
     */
    private static class TestableNamedComponentModel extends NamedComponentModel {
        public NamedComponentModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Public API extraction (for reference)                               */
    /* --------------------------------------------------------------------- */
    // String getName()
    // void setName(String name)
    // String toString()
    // int hashCode()
    // boolean equals(Object obj)

    /* --------------------------------------------------------------------- */
    /* 2. Basic functionality tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetNameAndSetName_Basic() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myComponent");
        assertEquals("Name should be set correctly", "myComponent", model.getName());

        model.setName(null);
        assertNull("Name can be set back to null", model.getName());
    }

    @Test
    public void testToString_IncludesAllFields() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("comp");
        model.setClassName("com.example.MyClass");
        model.setTag("myTag");
        model.addText("some body text");

        String str = model.toString();

        assertThat(str, containsString("name=comp"));
        assertThat(str, containsString("className=com.example.MyClass"));
        assertThat(str, containsString("tag=myTag"));
        assertThat(str, containsString("bodyText=some body text"));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();

        a.setName("same");
        b.setName("same");

        // same logical state => same hash code
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());

        // change one field
        b.setName("different");
        assertNotEquals("Hash codes should differ when objects differ", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_BasicScenarios() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("alpha");

        // reflexive
        assertTrue("Object must be equal to itself", model.equals(model));

        // null comparison
        assertFalse("Object must not be equal to null", model.equals(null));

        // different class
        assertFalse("Object must not be equal to instance of another class",
                model.equals(new ComponentModel()));

        // same name -> equal
        NamedComponentModel same = new NamedComponentModel();
        same.setName("alpha");
        assertTrue("Objects with same name should be equal", model.equals(same));
        assertTrue("Symmetric equality", same.equals(model));

        // different name -> not equal
        NamedComponentModel diff = new NamedComponentModel();
        diff.setName("beta");
        assertFalse("Objects with different name should not be equal", model.equals(diff));
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge cases & exception handling                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetName_EdgeCases() {
        NamedComponentModel model = new NamedComponentModel();

        // empty string
        model.setName("");
        assertEquals("Empty string should be stored as name", "", model.getName());

        // whitespace only
        model.setName("   ");
        assertEquals("Whitespace string should be stored as name", "   ", model.getName());

        // very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        model.setName(longName);
        assertEquals("Long string should be stored correctly", longName, model.getName());
    }

    @Test
    public void testEquals_WithDifferentSubClasses() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("test");

        // Using a subclass of NamedComponentModel (anonymous) – should still be considered equal
        NamedComponentModel subclassInstance = new NamedComponentModel() {
            // no extra fields
        };
        subclassInstance.setName("test");

        assertTrue("Subclass instance with same name should be equal", model.equals(subclassInstance));
    }

    @Test
    public void testMakeNewInstance_ReturnsFreshInstance() {
        TestableNamedComponentModel original = new TestableNamedComponentModel();
        original.setName("original");

        NamedComponentModel copy = original.callMakeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertNotSame("Returned instance must be a different object", original, copy);
        assertTrue("Returned instance must be of type NamedComponentModel", copy instanceof NamedComponentModel);
        assertNull("New instance should have null name by default", copy.getName());
    }

    @Test
    public void testMirror_CopiesAllRelevantFields() {
        TestableNamedComponentModel source = new TestableNamedComponentModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        TestableNamedComponentModel target = new TestableNamedComponentModel();
        target.setName("targetOld");
        target.setClassName("old.Class");
        target.setTag("oldTag");
        target.addText("oldBody");

        target.callMirror(source);

        // Verify that name was mirrored
        assertEquals("Name should be mirrored", source.getName(), target.getName());

        // Verify that inherited fields are also mirrored (ComponentModel / Model)
        assertEquals("Class name should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }

    @Test(expected = NullPointerException.class)
    public void testMirror_NullArgument_ShouldThrowNPE() {
        TestableNamedComponentModel target = new TestableNamedComponentModel();
        // Passing null should result in NPE because the method casts to NamedComponentModel
        target.callMirror(null);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Comprehensive equals/hashCode contract verification                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsHashCode_Contract() {
        NamedComponentModel a = new NamedComponentModel();
        NamedComponentModel b = new NamedComponentModel();
        NamedComponentModel c = new NamedComponentModel();

        a.setName("X");
        b.setName("X");
        c.setName("X");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency
        for (int i = 0; i < 5; i++) {
            assertTrue(a.equals(b));
        }

        // hashCode consistency with equals
        assertEquals(a.hashCode(), b.hashCode());
    }
}
