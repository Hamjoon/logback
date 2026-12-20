package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link IncludeModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default state of a newly created instance.</li>
 *   <li>All getter / setter pairs defined in {@code IncludeModel}.</li>
 *   <li>Behaviour inherited from {@link Model} such as tagging, line numbers,
 *       sub‑model handling and the {@code duplicate} utility.</li>
 *   <li>State‑changing methods like {@code markAsSkipped} and {@code markAsHandled}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; all objects are real instances
 * created via their public constructors.
 */
public class IncludeModelTest {

    /** Verify that a freshly instantiated IncludeModel has all its fields null. */
    @Test
    public void testDefaultValues() {
        IncludeModel model = new IncludeModel();
        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());

        // Inherited Model defaults
        assertFalse("should not be marked as skipped by default", model.isSkipped());
        assertFalse("should not be marked as handled by default", model.isHandled());
        assertNull("tag should be null by default", model.getTag());
        assertEquals("line number should be 0 by default", 0, model.getLineNumber());
        assertTrue("sub‑model list should be empty by default", model.getSubModels().isEmpty());
        assertTrue("body text should be empty by default", model.getBodyText().isEmpty());
    }

    /** Verify that the optional property can be set and retrieved correctly. */
    @Test
    public void testSetAndGetOptional() {
        IncludeModel model = new IncludeModel();
        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setOptional(null);
        assertNull(model.getOptional());
    }

    /** Verify that the file property can be set and retrieved correctly. */
    @Test
    public void testSetAndGetFile() {
        IncludeModel model = new IncludeModel();
        String path = "/tmp/config.xml";
        model.setFile(path);
        assertEquals(path, model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    /** Verify that the url property can be set and retrieved correctly. */
    @Test
    public void testSetAndGetUrl() {
        IncludeModel model = new IncludeModel();
        String url = "http://example.com/config.xml";
        model.setUrl(url);
        assertEquals(url, model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());
    }

    /** Verify that the resource property can be set and retrieved correctly. */
    @Test
    public void testSetAndGetResource() {
        IncludeModel model = new IncludeModel();
        String resource = "classpath:logback.xml";
        model.setResource(resource);
        assertEquals(resource, model.getResource());

        model.setResource("another/resource");
        assertEquals("another/resource", model.getResource());
    }

    /** Verify that setting all properties together works and does not interfere with each other. */
    @Test
    public void testMultipleProperties() {
        IncludeModel model = new IncludeModel();
        model.setOptional("false");
        model.setFile("file.conf");
        model.setUrl("http://host/config");
        model.setResource("myResource");

        assertEquals("false", model.getOptional());
        assertEquals("file.conf", model.getFile());
        assertEquals("http://host/config", model.getUrl());
        assertEquals("myResource", model.getResource());
    }

    /** Verify that {@link Model#duplicate(Model)} creates a deep copy preserving IncludeModel fields. */
    @Test
    public void testDuplicateCopiesAllFields() {
        IncludeModel original = new IncludeModel();
        original.setOptional("yes");
        original.setFile("orig.xml");
        original.setUrl("http://orig");
        original.setResource("origRes");

        // also set some inherited state
        original.setTag("includeTag");
        original.setLineNumber(42);
        original.addText("some body text");

        Model duplicate = Model.duplicate(original);
        assertNotSame("duplicate should be a different instance", original, duplicate);
        assertTrue("duplicate should be an IncludeModel", duplicate instanceof IncludeModel);

        IncludeModel copy = (IncludeModel) duplicate;
        // Verify IncludeModel specific fields
        assertEquals(original.getOptional(), copy.getOptional());
        assertEquals(original.getFile(), copy.getFile());
        assertEquals(original.getUrl(), copy.getUrl());
        assertEquals(original.getResource(), copy.getResource());

        // Verify inherited fields
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());
    }

    /** Verify that the skip/handle state flags work as expected. */
    @Test
    public void testMarkSkippedAndHandled() {
        IncludeModel model = new IncludeModel();

        // Initially false
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        model.markAsSkipped();
        assertTrue("model should be marked as skipped", model.isSkipped());

        model.markAsHandled();
        assertTrue("model should be marked as handled", model.isHandled());

        // deepMarkAsSkipped should also set the flag (no sub‑models yet)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped should also set skipped flag", model.isSkipped());
    }

    /** Verify that sub‑model handling works (add, retrieve). */
    @Test
    public void testSubModelManagement() {
        IncludeModel parent = new IncludeModel();
        Model child1 = new Model(); // Model is concrete
        Model child2 = new Model();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(2));
        assertThat(subs, contains(child1, child2));
    }

    /** Verify tag and line number setters/getters inherited from Model. */
    @Test
    public void testTagAndLineNumber() {
        IncludeModel model = new IncludeModel();
        model.setTag("myTag");
        model.setLineNumber(123);

        assertEquals("myTag", model.getTag());
        assertEquals(123, model.getLineNumber());
    }

    /** Verify body text handling (addText / getBodyText). */
    @Test
    public void testBodyText() {
        IncludeModel model = new IncludeModel();
        model.addText("first");
        model.addText(" second");

        assertEquals("first second", model.getBodyText());
    }

    /** Verify that the ElementPath field does not interfere with getters/setters. */
    @Test
    public void testElementPathFieldIsIndependent() {
        IncludeModel model = new IncludeModel();

        // Directly manipulate the ElementPath field via reflection (since there is no public accessor)
        // This test ensures the field exists and can hold a value without affecting other behaviour.
        try {
            java.lang.reflect.Field epField = IncludeModel.class.getDeclaredField("elementPath");
            epField.setAccessible(true);
            ElementPath path = new ElementPath();
            path.push("root");
            epField.set(model, path);

            ElementPath retrieved = (ElementPath) epField.get(model);
            assertEquals("root", retrieved.peekLast());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on elementPath failed: " + e.getMessage());
        }
    }
}
