package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NamedComponentModelTest {

    /**
     * Verify basic getter/setter for the {@code name} property.
     */
    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Default name should be null", model.getName());

        String testName = "myAppender";
        model.setName(testName);
        assertEquals("Getter should return the value set by setter", testName, model.getName());
    }

    /**
     * The protected {@code makeNewInstance()} method should create a fresh,
     * empty instance of {@link NamedComponentModel}.
     */
    @Test
    public void testMakeNewInstance() {
        NamedComponentModel prototype = new NamedComponentModel();
        prototype.setName("prototype");
        prototype.setClassName("proto.Class");
        prototype.setTag("protoTag");
        prototype.addText("protoBody");

        NamedComponentModel fresh = prototype.makeNewInstance();
        assertNotNull("makeNewInstance must not return null", fresh);
        assertTrue("Instance must be of type NamedComponentModel", fresh instanceof NamedComponentModel);

        // All fields should be at their defaults (null / empty)
        assertNull("Name should be null in a fresh instance", fresh.getName());
        assertNull("className should be null in a fresh instance", fresh.getClassName());
        assertNull("tag should be null in a fresh instance", fresh.getTag());
        assertNull("bodyText should be null in a fresh instance", fresh.getBodyText());
    }

    /**
     * {@code mirror()} must copy both the fields declared in this class
     * and those inherited from {@link ComponentModel}.
     */
    @Test
    public void testMirrorCopiesAllFields() {
        NamedComponentModel source = new NamedComponentModel();
        source.setName("sourceName");
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.addText("sourceBody");

        NamedComponentModel target = new NamedComponentModel();
        // Ensure target starts with different values
        target.setName("targetName");
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.addText("targetBody");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that every field now matches the source
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("bodyText should be mirrored", source.getBodyText(), target.getBodyText());
    }

    /**
     * {@code toString()} must contain the values of all relevant fields.
     */
    @Test
    public void testToStringContainsAllParts() {
        NamedComponentModel model = new NamedComponentModel();
        model.setName("myName");
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.addText("myBody");

        String result = model.toString();

        // Expected format: NamedComponentModel [name=..., className=..., tag=..., bodyText=...]
        assertThat("toString should start with class name", result, startsWith("NamedComponentModel ["));
        assertThat(result, containsString("name=myName"));
        assertThat(result, containsString("className=my.Class"));
        assertThat(result, containsString("tag=myTag"));
        assertThat(result, containsString("bodyText=myBody"));
        assertThat(result, endsWith("]"));
    }

    /**
     * Comprehensive tests for {@code equals()} and {@code hashCode()}.
     */
    @Test
    public void testEqualsAndHashCode() {
        NamedComponentModel a = new NamedComponentModel();
        a.setName("sameName");
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.addText("sameBody");

        NamedComponentModel b = new NamedComponentModel();
        b.setName("sameName");
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.addText("sameBody");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric and transitive (a == b)
        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetry: b equals a", b.equals(a));

        // Hash codes must match for equal objects
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a property that participates in super.equals (className)
        NamedComponentModel c = new NamedComponentModel();
        c.setName("sameName");
        c.setClassName("different.Class"); // different
        c.setTag("sameTag");
        c.addText("sameBody");

        assertFalse("Objects differing in super fields must not be equal", a.equals(c));
        // Hash codes may differ, but the contract only requires equality to imply same hash.
        // We just check that they are not accidentally equal for different state.
        assertNotEquals("Hash codes should differ when objects are not equal", a.hashCode(), c.hashCode());

        // Change only the name
        NamedComponentModel d = new NamedComponentModel();
        d.setName("differentName");
        d.setClassName("same.Class");
        d.setTag("sameTag");
        d.addText("sameBody");

        assertFalse("Objects differing in name must not be equal", a.equals(d));

        // Comparison with null and different class
        assertFalse("Should not be equal to null", a.equals(null));
        assertFalse("Should not be equal to an instance of a different class", a.equals(new ComponentModel()));
    }

    /**
     * Ensure that {@code equals()} respects the contract when the
     * compared object is of a subclass (which cannot happen here because
     * the class is final in the test environment, but we still verify the
     * class check).
     */
    @Test
    public void testEqualsWithSubclassInstance() {
        NamedComponentModel base = new NamedComponentModel();
        base.setName("base");

        // Create an anonymous subclass (still within the same package)
        ComponentModel subclass = new ComponentModel() {
            @Override
            protected Model makeNewInstance() {
                return this;
            }
        };
        subclass.setClassName("subClass");
        subclass.setTag("subTag");
        subclass.addText("subBody");

        // The subclass does not implement INamedModel, so setName is unavailable;
        // we only test that equals returns false due to class mismatch.
        assertFalse("Equals must return false when classes differ", base.equals(subclass));
    }
}
