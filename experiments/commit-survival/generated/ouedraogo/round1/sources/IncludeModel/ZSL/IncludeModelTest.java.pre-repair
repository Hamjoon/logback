package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IncludeModelTest {

    /**
     * Verify that a freshly created IncludeModel has all its own fields set to {@code null}.
     */
    @Test
    public void testDefaultValues() {
        IncludeModel model = new IncludeModel();
        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    /**
     * Simple getter / setter sanity check for each property defined in IncludeModel.
     */
    @Test
    public void testSettersAndGetters() {
        IncludeModel model = new IncludeModel();

        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setFile("config.xml");
        assertEquals("config.xml", model.getFile());

        model.setUrl("http://example.com/config");
        assertEquals("http://example.com/config", model.getUrl());

        model.setResource("classpath:/default.xml");
        assertEquals("classpath:/default.xml", model.getResource());

        // change values to make sure mutability works
        model.setOptional(null);
        assertNull(model.getOptional());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    /**
     * The static {@code Model.duplicate} method should create a new instance that
     * contains the same property values as the original IncludeModel.
     */
    @Test
    public void testDuplicateCopiesAllProperties() {
        IncludeModel original = new IncludeModel();
        original.setOptional("false");
        original.setFile("file1.xml");
        original.setUrl("http://host/file1");
        original.setResource("resource1");

        // also set some inherited fields to make the copy more realistic
        original.setTag("include");
        original.setLineNumber(42);
        original.addText("some body text");

        Model dupModel = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, dupModel);
        assertTrue("duplicate should be an instance of IncludeModel", dupModel instanceof IncludeModel);

        IncludeModel copy = (IncludeModel) dupModel;

        // verify IncludeModel specific fields
        assertEquals(original.getOptional(), copy.getOptional());
        assertEquals(original.getFile(), copy.getFile());
        assertEquals(original.getUrl(), copy.getUrl());
        assertEquals(original.getResource(), copy.getResource());

        // verify inherited fields
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    /**
     * Test that sub‑models can be added and retrieved correctly.
     */
    @Test
    public void testSubModelManagement() {
        IncludeModel parent = new IncludeModel();
        IncludeModel child1 = new IncludeModel();
        IncludeModel child2 = new IncludeModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertThat(subModels, hasSize(2));
        assertThat(subModels, contains((Model) child1, (Model) child2));
        assertSame("first sub‑model should be child1", child1, subModels.get(0));
        assertSame("second sub‑model should be child2", child2, subModels.get(1));
    }

    /**
     * Verify tag handling (inherited from Model).
     */
    @Test
    public void testTagHandling() {
        IncludeModel model = new IncludeModel();
        assertNull("initial tag should be null", model.getTag());

        model.setTag("myTag");
        assertEquals("myTag", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());
    }

    /**
     * Verify line number handling (inherited from Model).
     */
    @Test
    public void testLineNumberHandling() {
        IncludeModel model = new IncludeModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(123);
        assertEquals(123, model.getLineNumber());

        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    /**
     * Verify the skip / handled flags work as documented in Model.
     */
    @Test
    public void testSkipAndHandledFlags() {
        IncludeModel model = new IncludeModel();

        // default state
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        // mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());
        assertFalse(model.isUnhandled());

        // deepMarkAsSkipped should also set the flag (same behaviour for leaf nodes)
        IncludeModel another = new IncludeModel();
        another.deepMarkAsSkipped();
        assertTrue(another.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue(model.isHandled());
        // a model that is handled is not considered skipped nor unhandled
        assertFalse(model.isSkipped());
        assertFalse(model.isUnhandled());
    }

    /**
     * Verify that body text can be built incrementally.
     */
    @Test
    public void testBodyTextAccumulation() {
        IncludeModel model = new IncludeModel();

        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText(" second");
        assertEquals("first second", model.getBodyText());
    }

    /**
     * Ensure that {@code equals} and {@code hashCode} are consistent for IncludeModel.
     * Two models with the same property values (including inherited ones) should be equal
     * and must have identical hash codes.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        IncludeModel a = new IncludeModel();
        a.setOptional("opt");
        a.setFile("file");
        a.setUrl("url");
        a.setResource("res");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("body");

        IncludeModel b = new IncludeModel();
        b.setOptional("opt");
        b.setFile("file");
        b.setUrl("url");
        b.setResource("res");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("body");

        assertEquals("Objects with same state should be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // change one field and verify inequality
        b.setFile("different");
        assertNotEquals("Objects with different state should not be equal", a, b);
    }

    /**
     * Verify that the {@code toString} method does not return {@code null}
     * and contains the class name (a minimal sanity check).
     */
    @Test
    public void testToStringNotNullAndContainsClassName() {
        IncludeModel model = new IncludeModel();
        String str = model.toString();
        assertNotNull("toString must not return null", str);
        assertThat(str, containsString(IncludeModel.class.getSimpleName()));
    }

    /**
     * Although {@code ElementPath} is not directly exposed by IncludeModel,
     * we can still construct one and ensure its basic contract works,
     * demonstrating that the class can be used together with IncludeModel
     * without side effects.
     */
    @Test
    public void testElementPathBasicUsage() {
        ElementPath path = new ElementPath();
        assertEquals(0, path.size());

        path.push("configuration");
        path.push("appender");
        assertEquals(2, path.size());
        assertEquals("appender", path.peekLast());
        assertEquals("configuration", path.get(0));

        path.pop();
        assertEquals(1, path.size());
        assertEquals("configuration", path.peekLast());

        ElementPath duplicate = path.duplicate();
        assertNotSame(path, duplicate);
        assertEquals(path, duplicate);
    }
}
