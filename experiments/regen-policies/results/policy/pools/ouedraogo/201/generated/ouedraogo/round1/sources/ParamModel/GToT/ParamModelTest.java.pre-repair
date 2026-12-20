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
            return super.makeNewInstance();
        }

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    /** --------------------------------------------------------------------
     *  1.  getValue() / setValue(String)
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetSetValue_Normal() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        pm.setValue("testValue");
        assertEquals("Getter should return the value set by setter", "testValue", pm.getValue());
    }

    @Test
    public void testSetValue_Null() {
        ParamModel pm = new ParamModel();
        pm.setValue(null);
        assertNull("Setting null should result in a null value", pm.getValue());
    }

    /** --------------------------------------------------------------------
     *  2.  makeNewInstance()
     *  ------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance_ReturnsNewParamModel() {
        TestableParamModel pm = new TestableParamModel();
        ParamModel newInstance = pm.makeNewInstance();

        assertNotSame("makeNewInstance should return a different instance", pm, newInstance);
        assertTrue("Returned instance must be of type ParamModel", newInstance instanceof ParamModel);
        // default fields should be null / default
        assertNull("New instance should have null value", newInstance.getValue());
        assertNull("New instance should have null name (inherited)", ((NamedModel) newInstance).getName());
    }

    /** --------------------------------------------------------------------
     *  3.  mirror(Model)
     *  ------------------------------------------------------------------- */
    @Test
    public void testMirror_CopiesAllRelevantFields() {
        TestableParamModel source = new TestableParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");

        TestableParamModel target = new TestableParamModel();
        target.setName("targetName");
        target.setValue("targetValue");

        // perform the mirror
        target.callMirror(source);

        // fields defined in ParamModel
        assertEquals("Value should be copied from source", "sourceValue", target.getValue());
        // fields defined in NamedModel (mirrored via super.mirror)
        assertEquals("Name should be copied from source", "sourceName", target.getName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_WithWrongModelType_ThrowsException() {
        TestableParamModel target = new TestableParamModel();
        Model wrongModel = new Model() {}; // anonymous subclass of Model, not ParamModel
        // This should throw because ParamModel.mirror casts to ParamModel
        target.callMirror(wrongModel);
    }

    /** --------------------------------------------------------------------
     *  4.  equals(Object) and hashCode()
     *  ------------------------------------------------------------------- */
    @Test
    public void testEquals_SymmetricAndConsistent() {
        ParamModel a = new ParamModel();
        a.setName("sameName");
        a.setValue("sameValue");

        ParamModel b = new ParamModel();
        b.setName("sameName");
        b.setValue("sameValue");

        // reflexive
        assertTrue("Object should be equal to itself", a.equals(a));

        // symmetric
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));

        // transitive (c is a copy of a)
        ParamModel c = new ParamModel();
        c.setName("sameName");
        c.setValue("sameValue");
        assertTrue("a should equal c", a.equals(c));
        assertTrue("b should equal c", b.equals(c));
    }

    @Test
    public void testEquals_DifferentValues() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value1");

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value2");

        assertFalse("Objects with different values should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_DifferentNames() {
        ParamModel a = new ParamModel();
        a.setName("name1");
        a.setValue("value");

        ParamModel b = new ParamModel();
        b.setName("name2");
        b.setValue("value");

        assertFalse("Objects with different names should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value");

        assertFalse("Comparing with null must return false", a.equals(null));
        assertFalse("Comparing with different class must return false", a.equals("someString"));
    }

    @Test
    public void testHashCode_EqualityContract() {
        ParamModel a = new ParamModel();
        a.setName("hashName");
        a.setValue("hashValue");

        ParamModel b = new ParamModel();
        b.setName("hashName");
        b.setValue("hashValue");

        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentValuesProduceDifferentHashCodes() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value1");

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value2");

        // Not a strict requirement, but highly likely for this implementation
        assertThat("Different values should lead to different hashCodes", a.hashCode(),
                not(equalTo(b.hashCode())));
    }

    /** --------------------------------------------------------------------
     *  5.  Interaction between equals and null fields
     *  ------------------------------------------------------------------- */
    @Test
    public void testEquals_BothNullValuesAndNames() {
        ParamModel a = new ParamModel(); // name and value are null
        ParamModel b = new ParamModel(); // name and value are null

        assertTrue("Both objects have null name/value and should be equal", a.equals(b));
        assertEquals("HashCodes must also match for null fields", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_OneNullValue() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue(null);

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("notNull");

        assertFalse("Objects where one value is null and the other not should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_OneNullName() {
        ParamModel a = new ParamModel();
        a.setName(null);
        a.setValue("value");

        ParamModel b = new ParamModel();
        b.setName("notNull");
        b.setValue("value");

        assertFalse("Objects where one name is null and the other not should not be equal", a.equals(b));
    }
}
