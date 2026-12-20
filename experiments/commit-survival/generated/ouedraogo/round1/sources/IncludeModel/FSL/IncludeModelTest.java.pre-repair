package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class IncludeModelTest {

    /* --------------------------------------------------------------
     *  Simple getter / setter contract tests
     * -------------------------------------------------------------- */

    @Test
    public void defaultValuesShouldBeNull() {
        IncludeModel model = new IncludeModel();
        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

    @Test
    public void setAndGetOptional() {
        IncludeModel model = new IncludeModel();
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setOptional(null);
        assertNull(model.getOptional());

        model.setOptional("");
        assertEquals("", model.getOptional());
    }

    @Test
    public void setAndGetFile() {
        IncludeModel model = new IncludeModel();
        model.setFile("/tmp/config.xml");
        assertEquals("/tmp/config.xml", model.getFile());

        model.setFile(null);
        assertNull(model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    @Test
    public void setAndGetUrl() {
        IncludeModel model = new IncludeModel();
        model.setUrl("http://example.com/config");
        assertEquals("http://example.com/config", model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());

        model.setUrl("");
        assertEquals("", model.getUrl());
    }

    @Test
    public void setAndGetResource() {
        IncludeModel model = new IncludeModel();
        model.setResource("classpath:logback.xml");
        assertEquals("classpath:logback.xml", model.getResource());

        model.setResource(null);
        assertNull(model.getResource());

        model.setResource("");
        assertEquals("", model.getResource());
    }

    /* --------------------------------------------------------------
     *  Tests that involve behaviour inherited from Model
     * -------------------------------------------------------------- */

    @Test
    public void duplicateShouldCreateADeepCopy() {
        IncludeModel original = new IncludeModel();
        original.setOptional("true");
        original.setFile("file.xml");
        original.setUrl("http://example.com");
        original.setResource("resource.xml");
        original.setTag("include");
        original.setLineNumber(42);

        // duplicate is a static method defined in Model
        Model duplicated = Model.duplicate(original);

        assertNotSame("duplicate should return a new instance", original, duplicated);
        assertTrue("duplicate should be an IncludeModel", duplicated instanceof IncludeModel);

        IncludeModel copy = (IncludeModel) duplicated;
        assertEquals("optional field must be copied", original.getOptional(), copy.getOptional());
        assertEquals("file field must be copied", original.getFile(), copy.getFile());
        assertEquals("url field must be copied", original.getUrl(), copy.getUrl());
        assertEquals("resource field must be copied", original.getResource(), copy.getResource());

        // inherited properties
        assertEquals("tag must be copied", original.getTag(), copy.getTag());
        assertEquals("lineNumber must be copied", original.getLineNumber(), copy.getLineNumber());
    }

    @Test
    public void markAsSkippedAndIsSkippedBehaviour() {
        IncludeModel model = new IncludeModel();
        assertFalse("model should not be skipped initially", model.isSkipped());

        model.markAsSkipped();
        assertTrue("model should be marked as skipped", model.isSkipped());

        // deepMarkAsSkipped should also set the flag (no hierarchy in this test)
        IncludeModel another = new IncludeModel();
        another.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped should also mark as skipped", another.isSkipped());
    }

    @Test
    public void handlingStateTransitions() {
        IncludeModel model = new IncludeModel();

        assertFalse("initially not handled", model.isHandled());
        assertTrue("initially unhandled", model.isUnhandled());

        model.markAsHandled();
        assertTrue("should be handled after markAsHandled()", model.isHandled());
        assertFalse("should no longer be unhandled", model.isUnhandled());
    }

    @Test
    public void bodyTextAccumulation() {
        IncludeModel model = new IncludeModel();

        assertEquals("initial body text should be empty string", "", model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("body text should concatenate calls to addText", "first second", model.getBodyText());
    }

    @Test
    public void subModelManagement() {
        IncludeModel parent = new IncludeModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertEquals("parent should contain exactly two sub‑models", 2, parent.getSubModels().size());
        assertTrue("first sub‑model should be child1", parent.getSubModels().contains(child1));
        assertTrue("second sub‑model should be child2", parent.getSubModels().contains(child2));
    }

    @Test
    public void elementPathInteraction() {
        // ElementPath is part of the public API; we can create one and verify basic contract
        ElementPath path = new ElementPath();
        path.push("configuration");
        path.push("appender");
        path.push("file");

        assertEquals("size should reflect pushes", 3, path.size());
        assertEquals("peekLast should return last element", "file", path.peekLast());
        assertEquals("first element should be 'configuration'", "configuration", path.get(0));

        path.pop();
        assertEquals("size after pop", 2, path.size());
        assertEquals("new last element after pop", "appender", path.peekLast());

        // duplicate should give an equal but distinct instance
        ElementPath dup = path.duplicate();
        assertNotSame("duplicate must be a different object", path, dup);
        assertEquals("duplicate must be equal in content", path, dup);
    }

    @Test
    public void toStringNeverReturnsNull() {
        IncludeModel model = new IncludeModel();
        assertNotNull("toString must never return null", model.toString());
    }

    @Test
    public void idStringContainsClassName() {
        IncludeModel model = new IncludeModel();
        String id = model.idString();
        assertNotNull("idString should not be null", id);
        assertTrue("idString should contain simple class name", id.contains("IncludeModel"));
    }
}
