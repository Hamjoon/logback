package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /* ----------------------------------------------------------------------
     *  Public methods of ParamModel (including overrides)
     * ----------------------------------------------------------------------
     *  public String getValue()
     *  public void setValue(String value)
     *  public int hashCode()
     *  public boolean equals(Object obj)
     * ---------------------------------------------------------------------- */

    /**
     * Verify that setValue()/getValue() work for a regular (non‑null) string.
     */
    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        String test = "someValue";
        pm.setValue(test);
        assertEquals("getValue should return the value that was set", test, pm.getValue());
    }

    /**
     * Verify that setValue()/getValue() correctly handle {@code null}.
     */
    @Test
    public void testGetSetValue_Null() {
        ParamModel pm = new ParamModel();
        pm.setValue(null);
        assertNull("getValue should return null when null was set", pm.getValue());
    }

    /**
     * Verify that two ParamModel instances with the same name and the same value
     * are considered equal and have identical hash codes.
     */
    @Test
    public void testEqualsAndHashCode_SameContent() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("param");
        b.setName("param");

        a.setValue("value");
        b.setValue("value");

        assertTrue("Objects with same name and value must be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    /**
     * Objects with different values must not be equal even if the name is the same.
     */
    @Test
    public void testEquals_DifferentValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("param");
        b.setName("param");

        a.setValue("value1");
        b.setValue("value2");

        assertFalse("Objects with different values must not be equal", a.equals(b));
    }

    /**
     * Objects with different names must not be equal even if the value is the same.
     */
    @Test
    public void testEquals_DifferentName() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("paramA");
        b.setName("paramB");

        a.setValue("sharedValue");
        b.setValue("sharedValue");

        assertFalse("Objects with different names must not be equal", a.equals(b));
    }

    /**
     * Equality must be reflexive and must return {@code false} when compared with {@code null}
     * or an object of another class.
     */
    @Test
    public void testEquals_EdgeCases() {
        ParamModel pm = new ParamModel();
        pm.setName("name");
        pm.setValue("value");

        // reflexive
        assertTrue("Object must be equal to itself", pm.equals(pm));

        // null comparison
        assertFalse("Object must not be equal to null", pm.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", pm.equals("some string"));
    }

    /**
     * Verify that hashCode changes when the internal state (value) changes.
     */
    @Test
    public void testHashCode_ChangesWithState() {
        ParamModel pm = new ParamModel();
        pm.setName("name");
        pm.setValue("value1");
        int hash1 = pm.hashCode();

        pm.setValue("value2");
        int hash2 = pm.hashCode();

        assertNotEquals("hashCode should change when the value changes", hash1, hash2);
    }

    /**
     * Verify that an empty string is treated like any other string.
     */
    @Test
    public void testGetSetValue_EmptyString() {
        ParamModel pm = new ParamModel();
        pm.setValue("");
        assertEquals("Empty string should be stored and returned unchanged", "", pm.getValue());
    }

    /**
     * Verify that two objects with the same name but one having a null value
     * and the other a non‑null value are not equal.
     */
    @Test
    public void testEquals_NullVsNonNullValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("param");
        b.setName("param");

        a.setValue(null);
        b.setValue("notNull");

        assertFalse("Objects with null vs non‑null value must not be equal", a.equals(b));
    }

    /**
     * Verify that two objects both having {@code null} values and the same name are equal.
     */
    @Test
    public void testEquals_BothNullValues() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("param");
        b.setName("param");

        a.setValue(null);
        b.setValue(null);

        assertTrue("Objects with same name and both null values must be equal", a.equals(b));
        assertEquals("Hash codes must match for equal objects with null values", a.hashCode(), b.hashCode());
    }
}
