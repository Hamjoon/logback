package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IncludeModelTest {

    /**
     * Verify that a freshly created IncludeModel has all its
     * properties initialised to {@code null}.
     */
    @Test
    public void testDefaultValues() {
        IncludeModel model = new IncludeModel();

        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());

        // elementPath is package‑private; we can access it directly because the test
        // resides in the same package.
        assertNull("elementPath should be null by default", model.elementPath);
    }

    /**
     * Simple getter / setter round‑trip for the {@code optional} property.
     */
    @Test
    public void testSetAndGetOptional() {
        IncludeModel model = new IncludeModel();

        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setOptional(null);
        assertNull(model.getOptional());

        model.setOptional("");
        assertEquals("", model.getOptional());
    }

    /**
     * Simple getter / setter round‑trip for the {@code file} property.
     */
    @Test
    public void testSetAndGetFile() {
        IncludeModel model = new IncludeModel();

        String path = "/var/log/app.log";
        model.setFile(path);
        assertEquals(path, model.getFile());

        model.setFile(null);
        assertNull(model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    /**
     * Simple getter / setter round‑trip for the {@code url} property.
     */
    @Test
    public void testSetAndGetUrl() {
        IncludeModel model = new IncludeModel();

        String url = "http://example.com/config.xml";
        model.setUrl(url);
        assertEquals(url, model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());

        model.setUrl("");
        assertEquals("", model.getUrl());
    }

    /**
     * Simple getter / setter round‑trip for the {@code resource} property.
     */
    @Test
    public void testSetAndGetResource() {
        IncludeModel model = new IncludeModel();

        String resource = "classpath:logback.xml";
        model.setResource(resource);
        assertEquals(resource, model.getResource());

        model.setResource(null);
        assertNull(model.getResource());

        model.setResource("");
        assertEquals("", model.getResource());
    }

    /**
     * Verify that the {@code elementPath} field can be set and that its
     * behaviour (push / pop / peek) works as expected.
     */
    @Test
    public void testElementPathManipulation() {
        IncludeModel model = new IncludeModel();

        // Build an ElementPath from a list of elements
        List<String> parts = new ArrayList<>();
        parts.add("configuration");
        parts.add("appender");
        ElementPath path = new ElementPath(parts);

        // Assign directly (package‑private field)
        model.elementPath = path;

        // Verify the stored path is the same instance
        assertSame(path, model.elementPath);

        // Verify basic operations on the path
        assertEquals(2, model.elementPath.size());
        assertEquals("appender", model.elementPath.peekLast());

        model.elementPath.push("encoder");
        assertEquals(3, model.elementPath.size());
        assertEquals("encoder", model.elementPath.peekLast());

        model.elementPath.pop();
        assertEquals(2, model.elementPath.size());
        assertEquals("appender", model.elementPath.peekLast());

        // Duplicate the path and ensure it is equal but not the same object
        ElementPath duplicate = model.elementPath.duplicate();
        assertNotSame(model.elementPath, duplicate);
        assertThat(duplicate.getCopyOfPartList(), is(model.elementPath.getCopyOfPartList()));
        assertEquals(model.elementPath.toString(), duplicate.toString());
    }

    /**
     * Exercise a few methods inherited from {@link Model} to ensure that
     * IncludeModel behaves correctly as a concrete subclass.
     */
    @Test
    public void testModelInheritanceBehaviour() {
        IncludeModel model = new IncludeModel();

        // Tag handling
        assertNull("Initial tag should be null", model.getTag());
        model.setTag("include");
        assertEquals("include", model.getTag());

        // Line number handling
        assertEquals(0, model.getLineNumber());
        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        // Sub‑model handling
        Model child = new Model(); // direct instance of Model is allowed
        assertTrue(model.getSubModels().isEmpty());
        model.addSubModel(child);
        assertEquals(1, model.getSubModels().size());
        assertSame(child, model.getSubModels().get(0));

        // Body text handling
        assertNull(model.getBodyText());
        model.addText("some text");
        assertEquals("some text", model.getBodyText());

        // Skipping / handling flags
        assertFalse(model.isSkipped());
        model.markAsSkipped();
        assertTrue(model.isSkipped());

        assertFalse(model.isHandled());
        model.markAsHandled();
        assertTrue(model.isHandled());

        // Unhandled flag (default is false)
        assertFalse(model.isUnhandled());
    }

    /**
     * Ensure that calling the static {@code Model.duplicate} method with an
     * {@link IncludeModel} instance does not throw and returns a distinct
     * {@link Model} object. The exact type of the returned object depends on
     * the library implementation; we only assert that it is not the original
     * reference and that {@code equals} behaves as defined by {@code Model}.
     */
    @Test
    public void testModelDuplicateDoesNotReturnSameInstance() {
        IncludeModel original = new IncludeModel();
        original.setOptional("true");
        original.setFile("path/to/file");
        original.setTag("include");
        original.setLineNumber(7);

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a new instance", original, copy);
        // The copy should be equal according to Model's equals implementation
        // (which typically checks tag, line number and sub‑models).
        // We cannot guarantee deep field equality for subclass fields,
        // but we can verify that the tag and line number were copied.
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
    }

    /**
     * Verify that {@code Model.deepMarkAsSkipped()} marks the model and any
     * nested sub‑models as skipped.
     */
    @Test
    public void testDeepMarkAsSkippedPropagates() {
        IncludeModel parent = new IncludeModel();
        Model child1 = new Model();
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        assertFalse(parent.isSkipped());
        assertFalse(child1.isSkipped());
        assertFalse(child2.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child1.isSkipped());
        assertTrue(child2.isSkipped());
    }
}
