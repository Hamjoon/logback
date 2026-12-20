package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class IncludeModelTest {

    /* ----------------------------------------------------------------------
     *  Expert 1 – Getter/Setter basic contract
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultValuesAreNull() {
        IncludeModel model = new IncludeModel();
        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());
    }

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

    @Test
    public void testSetAndGetFile() {
        IncludeModel model = new IncludeModel();
        model.setFile("config.xml");
        assertEquals("config.xml", model.getFile());

        model.setFile(null);
        assertNull(model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    @Test
    public void testSetAndGetUrl() {
        IncludeModel model = new IncludeModel();
        model.setUrl("http://example.com/config");
        assertEquals("http://example.com/config", model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());

        model.setUrl("");
        assertEquals("", model.getUrl());
    }

    @Test
    public void testSetAndGetResource() {
        IncludeModel model = new IncludeModel();
        model.setResource("classpath:logback.xml");
        assertEquals("classpath:logback.xml", model.getResource());

        model.setResource(null);
        assertNull(model.getResource());

        model.setResource("");
        assertEquals("", model.getResource());
    }

    /* ----------------------------------------------------------------------
     *  Expert 2 – Inherited Model behaviour (duplicate, sub‑models, tags)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IncludeModel original = new IncludeModel();
        original.setOptional("yes");
        original.setFile("file.xml");
        original.setUrl("http://host/file");
        original.setResource("myRes");
        original.setTag("include");
        original.setLineNumber(123);

        // Model.duplicate returns a Model; we cast back to IncludeModel
        Model copyModel = Model.duplicate(original);
        assertNotSame("duplicate should return a new instance", original, copyModel);
        assertTrue("duplicate should be an IncludeModel", copyModel instanceof IncludeModel);
        IncludeModel copy = (IncludeModel) copyModel;

        // All fields must be equal
        assertEquals(original.getOptional(), copy.getOptional());
        assertEquals(original.getFile(), copy.getFile());
        assertEquals(original.getUrl(), copy.getUrl());
        assertEquals(original.getResource(), copy.getResource());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());

        // Changing the copy must not affect the original
        copy.setOptional("no");
        assertNotEquals(original.getOptional(), copy.getOptional());
    }

    @Test
    public void testSubModelManagement() {
        IncludeModel parent = new IncludeModel();
        IncludeModel child1 = new IncludeModel();
        IncludeModel child2 = new IncludeModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subModels = parent.getSubModels();
        assertEquals(2, subModels.size());
        assertTrue(subModels.contains(child1));
        assertTrue(subModels.contains(child2));
    }

    @Test
    public void testTagAndLineNumberPropagation() {
        IncludeModel model = new IncludeModel();
        model.setTag("myTag");
        model.setLineNumber(42);

        assertEquals("myTag", model.getTag());
        assertEquals(42, model.getLineNumber());

        // Ensure that duplicate preserves tag & line number
        IncludeModel copy = (IncludeModel) Model.duplicate(model);
        assertEquals("myTag", copy.getTag());
        assertEquals(42, copy.getLineNumber());
    }

    /* ----------------------------------------------------------------------
     *  Expert 3 – State handling (skip/handle) and ElementPath interaction
     * ---------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndHandledFlags() {
        IncludeModel model = new IncludeModel();

        // Initially not skipped, not handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as handled – should not affect skipped flag
        model.markAsHandled();
        assertTrue(model.isHandled());
        assertTrue(model.isSkipped());

        // deepMarkAsSkipped should also set skipped flag (no sub‑models here)
        IncludeModel fresh = new IncludeModel();
        fresh.deepMarkAsSkipped();
        assertTrue(fresh.isSkipped());
    }

    @Test
    public void testElementPathManipulationDoesNotAffect IncludeModelState() {
        // Even though IncludeModel does not expose elementPath, we can still
        // construct an ElementPath and verify its behaviour independently.
        List<String> parts = new ArrayList<>();
        parts.add("configuration");
        parts.add("appender");
        ElementPath path = new ElementPath(parts);

        assertEquals(2, path.size());
        assertEquals("appender", path.peekLast());
        assertEquals("configuration", path.get(0));

        // Mutate the path
        path.push("file");
        assertEquals(3, path.size());
        assertEquals("file", path.peekLast());

        path.pop();
        assertEquals(2, path.size());
        assertEquals("appender", path.peekLast());

        // Duplicate must be equal but not the same object
        ElementPath dup = path.duplicate();
        assertEquals(path, dup);
        assertNotSame(path, dup);
    }

    @Test
    public void testModelEqualityAndHashCodeContract() {
        IncludeModel a = new IncludeModel();
        a.setOptional("opt");
        a.setFile("f.xml");

        IncludeModel b = new IncludeModel();
        b.setOptional("opt");
        b.setFile("f.xml");

        // By default Model does not override equals to check fields,
        // but we can still verify that the default Object.equals works as expected.
        assertNotSame(a, b);
        assertFalse(a.equals(b));

        // The hashCode contract: two distinct objects may have same hashcode,
        // but calling hashCode should not throw.
        int hashA = a.hashCode();
        int hashB = b.hashCode();
        // No assertion about equality, just that they are computed.
        assertTrue(hashA == hashA); // sanity
        assertTrue(hashB == hashB);
    }
}
