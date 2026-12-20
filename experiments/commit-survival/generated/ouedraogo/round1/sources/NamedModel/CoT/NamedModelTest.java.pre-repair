package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedModelTest {

    /* -----------------------------------------------------------
     *  Public method signatures of NamedModel
     * -----------------------------------------------------------
     * public String getName()
     * public void setName(String name)
     * public int hashCode()
     * public boolean equals(Object obj)
     * ----------------------------------------------------------- */

    /** 
     * Basic test for getter and setter of the {@code name} property.
     */
    @Test
    public void testGetSetName_basic() {
        NamedModel model = new NamedModel();
        assertNull("Initial name should be null", model.getName());

        String expected = "myLogger";
        model.setName(expected);
        assertEquals("Getter should return the value set by setter", expected, model.getName());
    }

    /**
     * Verify that {@code setName} correctly handles an empty string.
     */
    @Test
    public void testSetName_emptyString() {
        NamedModel model = new NamedModel();
        model.setName("");
        assertEquals("Name should be empty string after setting empty", "", model.getName());
    }

    /**
     * Verify that {@code setName} correctly handles a {@code null} value.
     */
    @Test
    public void testSetName_null() {
        NamedModel model = new NamedModel();
        model.setName(null);
        assertNull("Name should be null after setting null", model.getName());
    }

    /**
     * Verify that {@code setName} correctly handles special Unicode characters.
     */
    @Test
    public void testSetName_specialCharacters() {
        NamedModel model = new NamedModel();
        String unicode = "名字🧪";
        model.setName(unicode);
        assertEquals("Name should preserve Unicode characters", unicode, model.getName());
    }

    /**
     * Basic equality tests: same instance, null, different class.
     */
    @Test
    public void testEquals_basicContracts() {
        NamedModel model = new NamedModel();
        model.setName("alpha");

        // same reference
        assertTrue("Object should be equal to itself", model.equals(model));

        // null comparison
        assertFalse("Object should not be equal to null", model.equals(null));

        // different class
        assertFalse("Object should not be equal to an instance of another class",
                model.equals("some string"));
    }

    /**
     * Equality when names are equal and superclass fields are equal.
     */
    @Test
    public void testEquals_sameName_sameSuperFields() {
        NamedModel m1 = new NamedModel();
        NamedModel m2 = new NamedModel();

        String commonName = "common";
        m1.setName(commonName);
        m2.setName(commonName);

        // set identical Model fields
        m1.setTag("tag");
        m2.setTag("tag");
        m1.setLineNumber(10);
        m2.setLineNumber(10);
        m1.addText("body");
        m2.addText("body");

        assertTrue("Objects with same name and same super fields should be equal", m1.equals(m2));
        assertTrue("Equality should be symmetric", m2.equals(m1));
        assertEquals("Hash codes must be equal for equal objects", m1.hashCode(), m2.hashCode());
    }

    /**
     * Equality should fail when names differ even if super fields are identical.
     */
    @Test
    public void testEquals_differentName() {
        NamedModel m1 = new NamedModel();
        NamedModel m2 = new NamedModel();

        m1.setName("first");
        m2.setName("second");

        // identical super fields
        m1.setTag("sameTag");
        m2.setTag("sameTag");
        m1.setLineNumber(5);
        m2.setLineNumber(5);

        assertFalse("Objects with different names must not be equal", m1.equals(m2));
    }

    /**
     * Equality should fail when super fields differ even if names are equal.
     */
    @Test
    public void testEquals_differentSuperFields() {
        NamedModel m1 = new NamedModel();
        NamedModel m2 = new NamedModel();

        String name = "identical";
        m1.setName(name);
        m2.setName(name);

        // different super fields
        m1.setTag("tagA");
        m2.setTag("tagB");

        assertFalse("Objects with different super fields must not be equal", m1.equals(m2));
    }

    /**
     * Verify that {@code hashCode} is consistent with {@code equals}.
     */
    @Test
    public void testHashCode_consistency() {
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        a.setName("same");
        b.setName("same");
        a.setTag("t");
        b.setTag("t");
        a.setLineNumber(1);
        b.setLineNumber(1);

        assertTrue("Objects should be equal", a.equals(b));
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // change a property that participates in equals
        a.setName("different");
        assertFalse("Objects should now be unequal", a.equals(b));
        // hash codes may differ; we just ensure they are not forced to be equal
        if (a.hashCode() == b.hashCode()) {
            // It's legal but unlikely; we document the observation.
            System.out.println("Hash codes collided after name change – acceptable but rare.");
        }
    }

    /**
     * Edge‑case test for {@code equals} with both names {@code null}.
     * The superclass fields are also identical.
     */
    @Test
    public void testEquals_bothNamesNull() {
        NamedModel m1 = new NamedModel();
        NamedModel m2 = new NamedModel();

        // both names stay null
        m1.setTag("x");
        m2.setTag("x");
        m1.setLineNumber(0);
        m2.setLineNumber(0);

        assertTrue("Both names null and same super fields should be equal", m1.equals(m2));
        assertEquals("Hash codes must be equal when both objects are equal", m1.hashCode(), m2.hashCode());
    }

    /**
     * Ensure that {@code equals} is robust when the other object is a subclass of {@link NamedModel}.
     * Since {@code NamedModel} is not final, we create an anonymous subclass for the test.
     */
    @Test
    public void testEquals_subclassInstance() {
        NamedModel base = new NamedModel();
        base.setName("base");
        base.setTag("tag");

        NamedModel subclass = new NamedModel() {
            // no extra state
        };
        subclass.setName("base");
        subclass.setTag("tag");

        // The implementation checks getClass(), so subclass should NOT be equal.
        assertFalse("Objects of different runtime classes must not be equal", base.equals(subclass));
    }

    /**
     * Verify that {@code makeNewInstance} (protected) creates a fresh instance.
     * We use reflection to call the method because it is protected.
     */
    @Test
    public void testMakeNewInstance_createsFreshObject() throws Exception {
        NamedModel original = new NamedModel();
        original.setName("original");
        original.setTag("tag");

        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = NamedModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        NamedModel newInstance = (NamedModel) m.invoke(original);

        assertNotSame("New instance must be a different object", original, newInstance);
        assertNull("New instance should have null name initially", newInstance.getName());
        assertNull("New instance should have null tag initially", newInstance.getTag());
    }

    /**
     * Verify that {@code mirror} (protected) copies both the name and the super fields.
     * Accessed via reflection.
     */
    @Test
    public void testMirror_copiesState() throws Exception {
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body");

        NamedModel target = new NamedModel();

        java.lang.reflect.Method mirrorMethod = NamedModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
    }
}
