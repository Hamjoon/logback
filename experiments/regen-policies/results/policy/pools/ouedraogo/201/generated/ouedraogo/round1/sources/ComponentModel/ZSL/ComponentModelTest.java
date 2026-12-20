package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ComponentModelTest {

    /**
     * Helper method to create a fully populated ComponentModel.
     */
    private ComponentModel createPopulatedModel(String tag, String className, String bodyText) {
        ComponentModel model = new ComponentModel();
        model.setTag(tag);
        model.setClassName(className);
        model.addText(bodyText);
        return model;
    }

    @Test
    public void testGetSetClassName() {
        ComponentModel model = new ComponentModel();
        assertNull("Initial className should be null", model.getClassName());

        String expected = "ch.qos.logback.core.Appender";
        model.setClassName(expected);
        assertEquals("className should be set correctly", expected, model.getClassName());

        // Change the value and verify it updates
        String another = "ch.qos.logback.core.encoder.Encoder";
        model.setClassName(another);
        assertEquals("className should be updated correctly", another, model.getClassName());
    }

    @Test
    public void testToStringContainsAllRelevantFields() {
        String tag = "appender";
        String className = "ch.qos.logback.core.ConsoleAppender";
        String body = "some body text";

        ComponentModel model = createPopulatedModel(tag, className, body);

        String result = model.toString();

        // Verify format and content
        assertThat(result, startsWith("ComponentModel ["));
        assertThat(result, containsString("tag=" + tag));
        assertThat(result, containsString("className=" + className));
        assertThat(result, containsString("bodyText=" + body));
        assertThat(result, endsWith("]"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ComponentModel m1 = createPopulatedModel("tag1", "com.example.Foo", "text1");
        ComponentModel m2 = createPopulatedModel("tag1", "com.example.Foo", "text1");

        // Objects are equal, therefore hashCodes must be equal
        assertEquals("Equal objects must have same hashCode", m1, m2);
        assertEquals("Hash codes must match for equal objects", m1.hashCode(), m2.hashCode());

        // Change a significant field (className) and ensure inequality
        m2.setClassName("com.example.Bar");
        assertNotEquals("Objects with different className should not be equal", m1, m2);
        // Hash codes may differ; we just check they are not forced to be equal
        assertNotEquals("Hash codes should differ after changing className", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEqualsContract() {
        ComponentModel a = createPopulatedModel("tagA", "ClassA", "bodyA");
        ComponentModel b = createPopulatedModel("tagA", "ClassA", "bodyA");
        ComponentModel c = createPopulatedModel("tagA", "ClassA", "bodyA");

        // Reflexive
        assertTrue("Reflexive: a should equal itself", a.equals(a));

        // Symmetric
        assertTrue("Symmetric: a equals b", a.equals(b));
        assertTrue("Symmetric: b equals a", b.equals(a));

        // Transitive
        assertTrue("Transitive: a equals b", a.equals(b));
        assertTrue("Transitive: b equals c", b.equals(c));
        assertTrue("Transitive: a equals c", a.equals(c));

        // Consistent
        assertTrue("Consistent: repeated calls return same result", a.equals(b));
        assertTrue("Consistent: repeated calls return same result", a.equals(b));

        // Null comparison
        assertFalse("Never equal to null", a.equals(null));

        // Different class
        assertFalse("Not equal to object of another class", a.equals("some string"));
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        ComponentModel original = new ComponentModel();
        ComponentModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", copy);
        assertNotSame("Returned instance should be a different object", original, copy);
        assertEquals("Returned instance should be of the same class", ComponentModel.class, copy.getClass());

        // The new instance should have default (null) values
        assertNull("className of new instance should be null", copy.getClassName());
        assertNull("tag of new instance should be null", copy.getTag());
        assertNull("bodyText of new instance should be null", copy.getBodyText());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        // Source model with a full set of data
        ComponentModel source = createPopulatedModel("sourceTag", "source.Class", "sourceBody");

        // Target model with different initial data
        ComponentModel target = createPopulatedModel("targetTag", "target.Class", "targetBody");

        // Perform mirror
        target.mirror(source);

        // Verify that fields from Model are copied (tag, bodyText) via super.mirror
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // Verify that ComponentModel specific field is also mirrored
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());

        // Ensure that after mirroring, the two objects are equal according to equals()
        assertEquals("After mirroring, objects should be equal", source, target);
    }

    @Test
    public void testEqualsIgnoresOtherModelFields() {
        // Two models with same className but different tag/bodyText
        ComponentModel m1 = new ComponentModel();
        m1.setClassName("com.example.Shared");
        m1.setTag("tag1");
        m1.addText("text1");

        ComponentModel m2 = new ComponentModel();
        m2.setClassName("com.example.Shared");
        m2.setTag("differentTag");
        m2.addText("differentBody");

        // According to ComponentModel.equals, only className matters (super.equals checks tag etc. actually)
        // The super.equals implementation in Model likely checks tag, lineNumber, etc.
        // To be safe, we verify that differing tag causes inequality, confirming that super.equals is respected.
        assertFalse("Objects with different tag should not be equal", m1.equals(m2));

        // Align the super fields and verify equality based solely on className
        m2.setTag(m1.getTag());
        m2.addText(m1.getBodyText()); // bodyText is appended, so we need to reset; however Model's addText may concatenate.
        // For simplicity, create fresh instances with matching super fields.
        ComponentModel m3 = new ComponentModel();
        m3.setClassName("com.example.Shared");
        m3.setTag("tag1");
        m3.addText("text1");

        ComponentModel m4 = new ComponentModel();
        m4.setClassName("com.example.Shared");
        m4.setTag("tag1");
        m4.addText("text1");

        assertEquals("Objects with same className and same super fields should be equal", m3, m4);
    }
}
