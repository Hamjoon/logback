package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Test suite for {@link NamedModel}.
 *
 * Public methods extracted from {@link NamedModel} (including inherited ones):
 *
 * <pre>
 * public String getName()
 * public void setName(String name)
 * public int hashCode()
 * public boolean equals(Object obj)
 * // Inherited from Model (public)
 * public static Model duplicate(Model that)
 * public void markAsSkipped()
 * public void deepMarkAsSkipped()
 * public boolean isSkipped()
 * public boolean isUnhandled()
 * public boolean isHandled()
 * public void markAsHandled()
 * public String getTag()
 * public void setTag(String tag)
 * public int getLineNumber()
 * public void setLineNumber(int lineNumber)
 * public List<Model> getSubModels()
 * public void addSubModel(Model m)
 * public String getBodyText()
 * public void addText(String bodytext)
 * public String idString()
 * public String toString()
 * </pre>
 *
 * The tests below focus on the behaviour that {@link NamedModel}
 * adds/overrides: {@code getName()}, {@code setName(String)},
 * {@code equals(Object)} and {@code hashCode()}, plus the protected
 * {@code mirror(Model)} method which is exercised via package‑private
 * access.
 */
public class NamedModelTest {

    /** Helper to create a fresh NamedModel instance. */
    private NamedModel newModel() {
        return new NamedModel();
    }

    /* --------------------------------------------------------------------- *
     * Basic getter / setter tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetSetName_basic() {
        NamedModel model = newModel();
        assertNull("Initial name should be null", model.getName());

        String testName = "myLogger";
        model.setName(testName);
        assertEquals("Getter should return the name set via setter", testName, model.getName());
    }

    @Test
    public void testSetName_null() {
        NamedModel model = newModel();
        model.setName(null);
        assertNull("Name should be null after setting null", model.getName());
    }

    @Test
    public void testSetName_emptyString() {
        NamedModel model = newModel();
        model.setName("");
        assertEquals("Name should be empty string after setting empty", "", model.getName());
    }

    @Test
    public void testSetName_longString() {
        NamedModel model = newModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        model.setName(longName);
        assertEquals("Name should handle long strings", longName, model.getName());
    }

    /* --------------------------------------------------------------------- *
     * Equality tests
     * --------------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        NamedModel model = newModel();
        model.setName("alpha");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_null() {
        NamedModel model = newModel();
        model.setName("beta");
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        NamedModel model = newModel();
        model.setName("gamma");
        Object other = new Object();
        assertFalse("Object must not be equal to an instance of a different class", model.equals(other));
    }

    @Test
    public void testEquals_differentName() {
        NamedModel a = newModel();
        a.setName("delta");
        NamedModel b = newModel();
        b.setName("epsilon");
        assertFalse("Models with different names should not be equal", a.equals(b));
    }

    @Test
    public void testEquals_sameName() {
        NamedModel a = newModel();
        a.setName("zeta");
        NamedModel b = newModel();
        b.setName("zeta");
        assertTrue("Models with the same name should be equal", a.equals(b));
        assertTrue("Equality should be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_bothNamesNull() {
        NamedModel a = newModel();
        NamedModel b = newModel();
        // both names remain null
        assertTrue("Both names null -> objects should be equal", a.equals(b));
    }

    @Test
    public void testEquals_oneNameNull() {
        NamedModel a = newModel();
        a.setName("theta");
        NamedModel b = newModel(); // name stays null
        assertFalse("One name null and the other non‑null -> not equal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    /* --------------------------------------------------------------------- *
     * hashCode tests – must be consistent with equals()
     * --------------------------------------------------------------------- */

    @Test
    public void testHashCode_consistency() {
        NamedModel model = newModel();
        model.setName("iota");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals("hashCode must return same value on repeated calls", first, second);
    }

    @Test
    public void testHashCode_equalityContract() {
        NamedModel a = newModel();
        a.setName("kappa");
        NamedModel b = newModel();
        b.setName("kappa");
        assertTrue("Objects equal => hashCodes must be equal", a.equals(b));
        assertEquals("Equal objects must have identical hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_nullName() {
        NamedModel a = newModel(); // name null
        NamedModel b = newModel(); // name null
        assertTrue("Both null names -> objects equal", a.equals(b));
        assertEquals("HashCodes must match for null names", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- *
     * mirror() – protected method exercised from same package
     * --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesName() {
        NamedModel source = newModel();
        source.setName("lambda");
        NamedModel target = newModel();
        target.setName("different"); // ensure it gets overwritten

        // invoke protected mirror via package access
        target.mirror(source);

        assertEquals("mirror should copy the name from source to target", source.getName(), target.getName());
    }

    @Test
    public void testMirrorWithNullName() {
        NamedModel source = newModel(); // name stays null
        NamedModel target = newModel();
        target.setName("nonNull");

        target.mirror(source);
        assertNull("mirror should set target name to null when source name is null", target.getName());
    }

    /* --------------------------------------------------------------------- *
     * Additional edge case: name with special characters
     * --------------------------------------------------------------------- */

    @Test
    public void testNameWithSpecialCharacters() {
        NamedModel model = newModel();
        String special = "name_!@# $%^&*()_+|~`";
        model.setName(special);
        assertEquals("Name containing special characters should be preserved", special, model.getName());

        NamedModel copy = newModel();
        copy.mirror(model);
        assertEquals("Mirrored model must retain special characters in name", special, copy.getName());
    }
}
