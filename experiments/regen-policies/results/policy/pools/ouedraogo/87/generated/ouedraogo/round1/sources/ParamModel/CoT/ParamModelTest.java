package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * JUnit 4 test cases for {@link ParamModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API (getValue, setValue, hashCode, equals)</li>
 *   <li>Edge‑case handling such as {@code null} values</li>
 *   <li>Contractual behavior of {@code equals} and {@code hashCode}</li>
 *   <li>Protected methods {@code mirror} and {@code makeNewInstance} exercised via reflection</li>
 *   <li>Exception scenarios (e.g., invoking {@code mirror} with an incompatible type)</li>
 * </ul>
 */
public class ParamModelTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Public method signatures (extracted from ParamModel)              */
    /* --------------------------------------------------------------------- */
    // public String getValue()
    // public void setValue(String value)
    // public int hashCode()
    // public boolean equals(Object obj)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        String testValue = "someValue";
        pm.setValue(testValue);
        assertEquals("Getter should return the value set via setter", testValue, pm.getValue());
    }

    @Test
    public void testHashCodeWithNonNullValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setValue("value");
        b.setValue("value");

        // Objects that are equal must have the same hash code
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        ParamModel a = new ParamModel(); // value == null
        ParamModel b = new ParamModel(); // value == null

        assertEquals("Hash codes must match when both values are null", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsSelf() {
        ParamModel pm = new ParamModel();
        pm.setValue("self");
        assertTrue("Object must be equal to itself", pm.equals(pm));
    }

    @Test
    public void testEqualsNull() {
        ParamModel pm = new ParamModel();
        pm.setValue("something");
        assertFalse("Object must not be equal to null", pm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        ParamModel pm = new ParamModel();
        pm.setValue("value");
        NamedModel other = new NamedModel(); // a different concrete class
        assertFalse("ParamModel must not be equal to an instance of another class", pm.equals(other));
    }

    @Test
    public void testEqualsSameValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setValue("common");
        b.setValue("common");

        assertTrue("Objects with same name (inherited) and same value must be equal", a.equals(b));
        assertTrue("Symmetric: b should also equal a", b.equals(a));
    }

    @Test
    public void testEqualsDifferentValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setValue("first");
        b.setValue("second");

        assertFalse("Objects with different values must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothValuesNull() {
        ParamModel a = new ParamModel(); // value == null
        ParamModel b = new ParamModel(); // value == null

        assertTrue("Objects with both values null should be equal (provided names are also equal)", a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Protected method tests (via reflection)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesValue() throws Exception {
        // source with a defined value
        ParamModel source = new ParamModel();
        source.setValue("mirrored");

        // target with a different initial value
        ParamModel target = new ParamModel();
        target.setValue("original");

        // Access the protected mirror method
        Method mirrorMethod = ParamModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        assertEquals("After mirroring, target's value must match source's value",
                source.getValue(), target.getValue());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithIncompatibleModelThrowsException() throws Exception {
        ParamModel target = new ParamModel();
        NamedModel incompatible = new NamedModel(); // not a ParamModel

        Method mirrorMethod = ParamModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        // This should raise a ClassCastException because mirror casts to ParamModel
        mirrorMethod.invoke(target, incompatible);
    }

    @Test
    public void testMakeNewInstanceCreatesParamModel() throws Exception {
        // Access the protected makeNewInstance method
        Method makeNewInstanceMethod = ParamModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object newInstance = makeNewInstanceMethod.invoke(new ParamModel());

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return an instance of ParamModel",
                newInstance instanceof ParamModel);
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Additional edge‑case tests                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetValueWithEmptyString() {
        ParamModel pm = new ParamModel();
        pm.setValue("");
        assertEquals("Empty string should be stored correctly", "", pm.getValue());
    }

    @Test
    public void testSetValueWithSpecialCharacters() {
        ParamModel pm = new ParamModel();
        String special = "äöüß€\n\t\r\\\"'";
        pm.setValue(special);
        assertEquals("Special characters must be preserved", special, pm.getValue());
    }

    @Test
    public void testEqualsIgnoresOtherFieldsFromSuperClassWhenValuesEqual() {
        // NamedModel adds a 'name' field. Ensure equality still works when names differ
        // but values are equal – according to super.equals, name matters, so we set same name.
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("sameName");
        b.setName("sameName");
        a.setValue("val");
        b.setValue("val");

        assertTrue("Objects with same name and same value must be equal", a.equals(b));
    }

    @Test
    public void testEqualsFailsWhenSuperClassFieldsDiffer() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("nameA");
        b.setName("nameB"); // different name
        a.setValue("val");
        b.setValue("val");

        assertFalse("Objects with different super‑class fields must not be equal", a.equals(b));
    }

}
