package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /** 
     * Helper subclass that makes the protected methods of {@link ParamModel}
     * accessible for testing.
     */
    private static class TestableParamModel extends ParamModel {
        @Override
        public ParamModel makeNewInstance() {
            // expose the protected method as public for the test
            return super.makeNewInstance();
        }

        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    /* ----------------------------------------------------------------------
     *  List of public methods in ParamModel (including inherited ones)
     * ----------------------------------------------------------------------
     *  String getValue()
     *  void setValue(String value)
     *  int hashCode()
     *  boolean equals(Object obj)
     *  // inherited public methods from NamedModel / Model are not listed here
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        pm.setValue("test");
        assertEquals("Getter should return the value set via setter", "test", pm.getValue());

        pm.setValue(null);
        assertNull("Setter should accept null and getter should return null", pm.getValue());

        pm.setValue("");
        assertEquals("Empty string should be stored correctly", "", pm.getValue());
    }

    @Test
    public void testEqualsSameObject() {
        ParamModel pm = new ParamModel();
        pm.setName("param");
        pm.setValue("value");
        assertTrue("Object must be equal to itself", pm.equals(pm));
    }

    @Test
    public void testEqualsDifferentObjectSameProperties() {
        ParamModel a = new ParamModel();
        a.setName("param");
        a.setValue("value");

        ParamModel b = new ParamModel();
        b.setName("param");
        b.setValue("value");

        assertTrue("Objects with same name and value must be equal", a.equals(b));
        assertTrue("Symmetry: b should also equal a", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentName() {
        ParamModel a = new ParamModel();
        a.setName("paramA");
        a.setValue("value");

        ParamModel b = new ParamModel();
        b.setName("paramB");
        b.setValue("value");

        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        ParamModel a = new ParamModel();
        a.setName("param");
        a.setValue("valueA");

        ParamModel b = new ParamModel();
        b.setName("param");
        b.setValue("valueB");

        assertFalse("Objects with different values must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsNullValue() {
        ParamModel a = new ParamModel();
        a.setName("param");
        a.setValue(null);

        ParamModel b = new ParamModel();
        b.setName("param");
        b.setValue(null);

        assertTrue("Both values null – objects should be equal", a.equals(b));
    }

    @Test
    public void testEqualsNullObject() {
        ParamModel pm = new ParamModel();
        assertFalse("Object must not be equal to null", pm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        ParamModel pm = new ParamModel();
        String other = "I am not a ParamModel";
        assertFalse("ParamModel must not be equal to an instance of a different class", pm.equals(other));
    }

    @Test
    public void testHashCodeConsistency() {
        ParamModel pm = new ParamModel();
        pm.setName("hashTest");
        pm.setValue("value");

        int first = pm.hashCode();
        int second = pm.hashCode();

        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model
        ParamModel src = new ParamModel();
        src.setName("sourceName");
        src.setValue("sourceValue");
        src.setTag("tag");               // from Model
        src.setLineNumber(42);           // from Model

        // target model (initially different)
        TestableParamModel target = new TestableParamModel();
        target.setName("targetName");
        target.setValue("targetValue");
        target.setTag("differentTag");
        target.setLineNumber(99);

        // invoke protected mirror via the helper subclass
        target.invokeMirror(src);

        // verify that fields defined in ParamModel are copied
        assertEquals("Name should be mirrored", src.getName(), target.getName());
        assertEquals("Value should be mirrored", src.getValue(), target.getValue());

        // verify that fields from the superclass Model are also mirrored
        assertEquals("Tag should be mirrored", src.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", src.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableParamModel original = new TestableParamModel();
        original.setName("orig");
        original.setValue("origValue");

        ParamModel copy = original.makeNewInstance();

        // The new instance should be a ParamModel but not the same reference
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("Returned object must be of type ParamModel", copy instanceof ParamModel);

        // New instance should have default (null) fields – not the values of the original
        assertNull("New instance name should be null", copy.getName());
        assertNull("New instance value should be null", ((ParamModel) copy).getValue());
    }
}
