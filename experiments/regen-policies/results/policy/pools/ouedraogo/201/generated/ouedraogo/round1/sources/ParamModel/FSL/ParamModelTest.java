package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    /**
     * Helper subclass that exposes the protected members of {@link ParamModel}
     * so that they can be exercised from the test suite.
     */
    private static class TestableParamModel extends ParamModel {
        ParamModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }

        void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGetSetValue() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        pm.setValue("myValue");
        assertEquals("myValue", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableParamModel source = new TestableParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        ParamModel newInstance = source.exposeMakeNewInstance();

        assertNotSame("makeNewInstance should return a new object", source, newInstance);
        assertTrue("Returned object must be an instance of ParamModel", newInstance instanceof ParamModel);
        // All fields should be at their default (null / 0) state
        assertNull("Name of new instance should be null", newInstance.getName());
        assertNull("Value of new instance should be null", newInstance.getValue());
        assertNull("Tag of new instance should be null", newInstance.getTag());
        assertEquals("Line number of new instance should be 0", 0, newInstance.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        TestableParamModel source = new TestableParamModel();
        source.setName("paramName");
        source.setValue("paramValue");
        source.setTag("myTag");
        source.setLineNumber(123);
        source.addText("some body text");
        source.addSubModel(new ParamModel()); // just to have a submodel

        ParamModel target = new ParamModel();
        // Use the protected mirror via the testable subclass
        new TestableParamModel().exposeMirror(source);

        // Since mirror works on the *instance* on which it is invoked, we need to invoke it on the target:
        ((TestableParamModel) target).exposeMirror(source);

        // Verify that super fields have been copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Sub‑model list size should be mirrored", source.getSubModels().size(),
                target.getSubModels().size());

        // Verify that ParamModel specific field is mirrored
        assertEquals("Value should be mirrored", source.getValue(), target.getValue());
    }

    @Test
    public void testEqualsReflexiveSymmetricAndTransitive() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value");

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric
        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value");
        assertTrue("Symmetric equality failed", a.equals(b));
        assertTrue("Symmetric equality failed (reverse)", b.equals(a));

        // transitive
        ParamModel c = new ParamModel();
        c.setName("name");
        c.setValue("value");
        assertTrue("Transitive equality failed (a==b && b==c => a==c)", a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentNamesOrValues() {
        ParamModel base = new ParamModel();
        base.setName("commonName");
        base.setValue("commonValue");

        // Different name
        ParamModel diffName = new ParamModel();
        diffName.setName("differentName");
        diffName.setValue("commonValue");
        assertFalse("Objects with different names must not be equal", base.equals(diffName));

        // Different value
        ParamModel diffValue = new ParamModel();
        diffValue.setName("commonName");
        diffValue.setValue("differentValue");
        assertFalse("Objects with different values must not be equal", base.equals(diffValue));

        // Both different
        ParamModel bothDiff = new ParamModel();
        bothDiff.setName("differentName");
        bothDiff.setValue("differentValue");
        assertFalse("Objects with both name and value different must not be equal", base.equals(bothDiff));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        ParamModel pm = new ParamModel();
        pm.setName("n");
        pm.setValue("v");

        assertFalse("Object must not be equal to null", pm.equals(null));

        // Different class
        NamedModel other = new NamedModel();
        other.setName("n");
        assertFalse("Object must not be equal to instance of another class", pm.equals(other));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ParamModel x = new ParamModel();
        x.setName("hashName");
        x.setValue("hashValue");

        ParamModel y = new ParamModel();
        y.setName("hashName");
        y.setValue("hashValue");

        assertTrue("Objects that are equal must have same hashCode", x.equals(y));
        assertEquals("Hash codes must be equal for equal objects", x.hashCode(), y.hashCode());

        // Change value – hashCode must change
        y.setValue("different");
        assertFalse("Objects that are not equal must not be considered equal", x.equals(y));
        // Not a strict requirement, but very likely to differ
        assertNotEquals("Hash codes are expected to differ after mutation", x.hashCode(), y.hashCode());
    }
}
