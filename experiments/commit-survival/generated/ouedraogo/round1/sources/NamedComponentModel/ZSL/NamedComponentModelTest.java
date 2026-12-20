package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 tests for {@link NamedComponentModel}.
 */
public class NamedComponentModelTest {

    /** Helper to create a pre‑populated model */
    private NamedComponentModel createModel(String name,
                                            String className,
                                            String tag,
                                            String bodyText) {
        NamedComponentModel m = new NamedComponentModel();
        m.setName(name);
        m.setClassName(className);
        m.setTag(tag);
        m.addText(bodyText);
        return m;
    }

    @Test
    public void testGetSetName() {
        NamedComponentModel model = new NamedComponentModel();
        assertNull("Initial name should be null", model.getName());

        model.setName("myComponent");
        assertEquals("myComponent", model.getName());

        model.setName(null);
        assertNull("Name can be set back to null", model.getName());
    }

    @Test
    public void testMakeNewInstance() {
        NamedComponentModel original = new NamedComponentModel();
        original.setName("orig");
        original.setClassName("origClass");
        original.setTag("origTag");
        original.addText("origBody");

        NamedComponentModel newInstance = original.makeNewInstance();
        assertNotSame("makeNewInstance should create a new object", original, newInstance);
        assertTrue("Instance should be of type NamedComponentModel",
                newInstance instanceof NamedComponentModel);

        // All fields should be at their defaults (null / empty)
        assertNull("Name should be null in fresh instance", newInstance.getName());
        assertNull("className should be null in fresh instance", newInstance.getClassName());
        assertNull("tag should be null in fresh instance", newInstance.getTag());
        assertTrue("bodyText should be empty in fresh instance",
                newInstance.getBodyText() == null || newInstance.getBodyText().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        // source model with all fields set
        NamedComponentModel source = createModel("sourceName",
                "sourceClass",
                "sourceTag",
                "sourceBody");

        // target model with different initial values
        NamedComponentModel target = createModel("targetName",
                "targetClass",
                "targetTag",
                "targetBody");

        // invoke the protected mirror method (same package → accessible)
        target.mirror(source);

        // verify that all fields were copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("bodyText should be mirrored", source.getBodyText(), target.getBodyText());
    }

    @Test
    public void testEqualsAndHashCode() {
        NamedComponentModel a = createModel("sameName", "classA", "tagA", "bodyA");
        NamedComponentModel b = createModel("sameName", "classA", "tagA", "bodyA");
        NamedComponentModel c = createModel("sameName", "classA", "tagA", "bodyA"); // for transitivity
        NamedComponentModel diffName = createModel("otherName", "classA", "tagA", "bodyA");
        NamedComponentModel diffSuper = createModel("sameName", "classB", "tagA", "bodyA");

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // consistency with hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // different name → not equal
        assertFalse("Different name should make objects unequal", a.equals(diffName));

        // different super field → not equal (className differs)
        assertFalse("Different superclass field should make objects unequal", a.equals(diffSuper));

        // compare with null
        assertFalse("Object must not be equal to null", a.equals(null));

        // compare with different class
        assertFalse("Object must not be equal to instance of other class", a.equals(new Object()));
    }

    @Test
    public void testToStringContainsAllRelevantFields() {
        NamedComponentModel model = createModel("myName", "myClass", "myTag", "myBody");
        String str = model.toString();

        // Basic format check – ensure each field appears
        assertThat(str, allOf(
                containsString("NamedComponentModel"),
                containsString("name=myName"),
                containsString("className=myClass"),
                containsString("tag=myTag"),
                containsString("bodyText=myBody")
        ));

        // When fields are null, they should still appear with 'null' value
        NamedComponentModel empty = new NamedComponentModel();
        String emptyStr = empty.toString();
        assertThat(emptyStr, allOf(
                containsString("name=null"),
                containsString("className=null"),
                containsString("tag=null"),
                containsString("bodyText=null")
        ));
    }

    @Test
    public void testMirrorWithNullValues() {
        // source with null values
        NamedComponentModel source = new NamedComponentModel();
        source.setName(null);
        source.setClassName(null);
        source.setTag(null);
        source.addText(null); // addText may treat null as no-op; ensure bodyText stays null

        // target with non‑null values
        NamedComponentModel target = createModel("nonNull", "nonNullClass", "nonNullTag", "nonNullBody");

        target.mirror(source);

        // After mirroring, all fields should become null (or empty for bodyText)
        assertNull("Name should become null after mirroring null source", target.getName());
        assertNull("className should become null after mirroring null source", target.getClassName());
        assertNull("tag should become null after mirroring null source", target.getTag());

        // bodyText handling – Model.addText(null) typically leaves bodyText null
        assertTrue("bodyText should be null or empty after mirroring null source",
                target.getBodyText() == null || target.getBodyText().isEmpty());
    }
}
