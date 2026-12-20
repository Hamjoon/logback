package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.INamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit4 test suite for {@link ParamModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter for {@code value}</li>
 *   <li>Equality and hash‑code contracts (including inheritance fields)</li>
 *   <li>Protected {@code makeNewInstance()} behavior</li>
 *   <li>Protected {@code mirror(Model)} copying of both super‑class and own fields</li>
 * </ul>
 *
 * Reflection is used only to invoke the protected methods defined in {@link ParamModel}
 * because they are not part of the public API.
 */
public class ParamModelTest {

    /** Helper to invoke a protected method via reflection. */
    private static Object invokeProtected(Object target, String methodName, Class<?>[] paramTypes, Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    @Test
    public void testValueGetterSetter() {
        ParamModel pm = new ParamModel();
        assertNull("Initial value should be null", pm.getValue());

        String testValue = "someValue";
        pm.setValue(testValue);
        assertEquals("Getter should return the value set via setter", testValue, pm.getValue());

        pm.setValue(null);
        assertNull("Setter should allow null values", pm.getValue());
    }

    @Test
    public void testEqualsAndHashCode_SameContent() throws Exception {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        // set fields defined in NamedModel (superclass)
        a.setName("paramName");
        b.setName("paramName");

        // set fields defined in ParamModel
        a.setValue("value");
        b.setValue("value");

        // also set a few Model fields to ensure they are considered by super.equals()
        a.setTag("tag");
        b.setTag("tag");
        a.setLineNumber(42);
        b.setLineNumber(42);

        assertTrue("Objects with same state must be equal", a.equals(b));
        assertTrue("Symmetric equality", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentValue() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("param");
        b.setName("param");

        a.setValue("value1");
        b.setValue("value2");

        assertFalse("Objects differing in value must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_DifferentName() {
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("name1");
        b.setName("name2");

        a.setValue("shared");
        b.setValue("shared");

        assertFalse("Objects differing in name must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        ParamModel a = new ParamModel();
        a.setName("n");
        a.setValue("v");

        assertFalse("ParamModel must not be equal to null", a.equals(null));
        assertFalse("ParamModel must not be equal to an unrelated class", a.equals("some string"));
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyParamModel() throws Exception {
        ParamModel prototype = new ParamModel();
        prototype.setName("prototype");
        prototype.setValue("protoValue");
        prototype.setTag("tag");
        prototype.setLineNumber(99);

        // invoke protected makeNewInstance()
        ParamModel newInstance = (ParamModel) invokeProtected(prototype, "makeNewInstance", new Class<?>[0]);

        assertNotSame("makeNewInstance should return a new instance", prototype, newInstance);
        assertEquals("New instance must be of type ParamModel", ParamModel.class, newInstance.getClass());

        // New instance should have default (null/0) values
        assertNull("Name should be null in the fresh instance", newInstance.getName());
        assertNull("Value should be null in the fresh instance", newInstance.getValue());
        assertNull("Tag should be null in the fresh instance", newInstance.getTag());
        assertEquals("LineNumber should be 0 in the fresh instance", 0, newInstance.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() throws Exception {
        // Source model with a mixture of super‑class and own fields set
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.setName("sourceName"); // NamedModel field
        source.addText("some body text");

        // Target model with different initial state
        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("different text");

        // Perform mirror via reflection
        invokeProtected(target, "mirror", new Class<?>[]{Model.class}, source);

        // Verify that super‑class fields were copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("LineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // Verify that ParamModel's own field was copied
        assertEquals("Value should be mirrored", source.getValue(), target.getValue());
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        ParamModel pm = new ParamModel();
        pm.setName("initial");
        pm.setValue("val");
        int hash1 = pm.hashCode();

        // Mutate a field that participates in hashCode
        pm.setValue("newVal");
        int hash2 = pm.hashCode();

        assertNotEquals("Hash code must change when a contributing field changes", hash1, hash2);
    }

    @Test
    public void testEqualsConsidersSuperClassEquality() {
        // Two ParamModel objects with identical ParamModel fields but differing super fields
        ParamModel a = new ParamModel();
        ParamModel b = new ParamModel();

        a.setName("sameName");
        b.setName("sameName");
        a.setValue("sameValue");
        b.setValue("sameValue");

        a.setTag("tagA");
        b.setTag("tagB"); // different tag

        // Even though ParamModel fields match, super fields differ, so equals should be false
        assertFalse("Equality must respect super‑class fields", a.equals(b));
    }
}
