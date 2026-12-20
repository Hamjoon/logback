package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link NamedModel}.
 */
public class NamedModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link NamedModel}
     * for testing purposes.
     */
    private static class TestableNamedModel extends NamedModel {

        public NamedModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void exposeMirror(NamedModel that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGetSetName() {
        NamedModel model = new NamedModel();
        assertNull("Initial name should be null", model.getName());

        String testName = "myModel";
        model.setName(testName);
        assertEquals("Name should be set correctly", testName, model.getName());

        // Setting to null again should be allowed
        model.setName(null);
        assertNull("Name should be null after resetting", model.getName());
    }

    @Test
    public void testMakeNewInstance() {
        TestableNamedModel model = new TestableNamedModel();
        NamedModel newInstance = model.exposeMakeNewInstance();

        assertNotNull("makeNewInstance should never return null", newInstance);
        assertNotSame("makeNewInstance should return a new object", model, newInstance);
        assertTrue("makeNewInstance should return a NamedModel", newInstance instanceof NamedModel);
        assertNull("New instance should have null name by default", newInstance.getName());

        // Ensure that the new instance is a distinct object with default Model state
        assertNull("Tag should be null by default", newInstance.getTag());
        assertEquals("Line number should be 0 by default", 0, newInstance.getLineNumber());
        assertTrue("Sub-model list should be empty", newInstance.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Prepare source model with a variety of fields set
        NamedModel source = new NamedModel();
        source.setName("sourceName");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");
        NamedModel subModel = new NamedModel();
        subModel.setName("sub");
        source.addSubModel(subModel);

        // Prepare target model with different initial values
        TestableNamedModel target = new TestableNamedModel();
        target.setName("targetName");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("different text");

        // Perform the mirror operation
        target.exposeMirror(source);

        // Verify that NamedModel specific field is copied
        assertEquals("Name should be mirrored from source", "sourceName", target.getName());

        // Verify that Model fields are also mirrored (behaviour defined in Model.mirror)
        assertEquals("Tag should be mirrored from source", "sourceTag", target.getTag());
        assertEquals("Line number should be mirrored from source", 42, target.getLineNumber());
        assertEquals("Body text should be mirrored from source", "some body text", target.getBodyText());

        // Verify sub‑models are mirrored (same references as Model.mirror copies the list)
        List<Model> targetSubs = target.getSubModels();
        assertEquals("There should be one sub‑model after mirroring", 1, targetSubs.size());
        assertSame("Sub‑model instance should be the same as the source's sub‑model",
                subModel, targetSubs.get(0));
    }

    @Test
    public void testEqualsAndHashCode() {
        // Base objects with identical state
        NamedModel a = new NamedModel();
        NamedModel b = new NamedModel();

        // Set identical super‑class fields
        a.setTag("tag");
        a.setLineNumber(10);
        b.setTag("tag");
        b.setLineNumber(10);

        // Set identical NamedModel field
        a.setName("modelName");
        b.setName("modelName");

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric & transitive (a equals b, b equals a)
        assertTrue("Objects with same state should be equal", a.equals(b));
        assertTrue("Objects with same state should be equal (reverse)", b.equals(a));

        // Consistent hashCode for equal objects
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());

        // Changing name should break equality
        b.setName("differentName");
        assertFalse("Objects with different name should not be equal", a.equals(b));
        assertNotEquals("Hash codes should differ when objects are not equal", a.hashCode(), b.hashCode());

        // Reset name and change a super‑class field
        b.setName("modelName");
        b.setTag("differentTag");
        assertFalse("Objects with different tag should not be equal", a.equals(b));

        // Compare with null and unrelated type
        assertFalse("Object should not be equal to null", a.equals(null));
        assertFalse("Object should not be equal to an instance of another class",
                a.equals("some string"));
    }

    @Test
    public void testEqualsConsistencyWithSuperClassBehaviour() {
        // Two models with same name but different Model state must not be equal
        NamedModel m1 = new NamedModel();
        NamedModel m2 = new NamedModel();

        m1.setName("shared");
        m2.setName("shared");

        // m1 is marked as handled, m2 is not
        m1.markAsHandled();
        // m2 remains unhandled

        assertFalse("Models differing in handled state (superclass) must not be equal",
                m1.equals(m2));

        // After mirroring super state, they become equal
        TestableNamedModel mirrorHelper = new TestableNamedModel();
        mirrorHelper.exposeMirror(m1); // copies handled state into mirrorHelper
        m2.exposeMirror(mirrorHelper); // now m2 gets same handled state as m1

        // Ensure both have same handled flag now
        assertTrue("Both should be handled after mirroring", m1.isHandled() && m2.isHandled());

        // Equality should now hold (names already identical)
        assertTrue("After mirroring super fields, objects should be equal", m1.equals(m2));
    }
}
