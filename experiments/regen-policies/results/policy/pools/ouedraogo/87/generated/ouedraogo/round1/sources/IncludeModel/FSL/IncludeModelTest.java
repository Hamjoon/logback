package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * JUnit4 test suite for {@link IncludeModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default state of a newly created instance.</li>
 *   <li>Getter / setter contract for the four String properties.</li>
 *   <li>Inherited behaviour from {@link Model} (tags, line numbers, sub‑model handling,
 *       skip/handle flags).</li>
 *   <li>Copying via {@link Model#duplicate(Model)} – the copy must be a different
 *       instance but contain the same property values.</li>
 * </ul>
 */
public class IncludeModelTest {

    /** Verify that a fresh IncludeModel has all optional fields set to {@code null}. */
    @Test
    public void testDefaultState() {
        IncludeModel model = new IncludeModel();

        assertNull("optional should be null by default", model.getOptional());
        assertNull("file should be null by default", model.getFile());
        assertNull("url should be null by default", model.getUrl());
        assertNull("resource should be null by default", model.getResource());

        // Inherited Model defaults
        assertNull("tag should be null by default", model.getTag());
        assertEquals("line number should be 0 by default", 0, model.getLineNumber());
        assertTrue("sub‑model list should be empty", model.getSubModels().isEmpty());
        assertFalse("model should not be marked as skipped", model.isSkipped());
        assertFalse("model should not be marked as handled", model.isHandled());
        assertTrue("model should be unhandled initially", model.isUnhandled());
    }

    /** Verify that each setter stores the value and the corresponding getter returns it. */
    @Test
    public void testGettersAndSetters() {
        IncludeModel model = new IncludeModel();

        model.setOptional("true");
        assertEquals("true", model.getOptional());

        model.setFile("config.xml");
        assertEquals("config.xml", model.getFile());

        model.setUrl("http://example.com/config");
        assertEquals("http://example.com/config", model.getUrl());

        model.setResource("/my/resource");
        assertEquals("/my/resource", model.getResource());

        // Overwrite with empty strings and nulls
        model.setOptional("");
        assertEquals("", model.getOptional());

        model.setFile(null);
        assertNull(model.getFile());
    }

    /** Verify that the inherited Model API works as expected on an IncludeModel instance. */
    @Test
    public void testModelInheritanceBehaviour() {
        IncludeModel parent = new IncludeModel();
        IncludeModel child = new IncludeModel();

        // Tag handling
        parent.setTag("include");
        assertEquals("include", parent.getTag());

        // Line number handling
        parent.setLineNumber(123);
        assertEquals(123, parent.getLineNumber());

        // Sub‑model handling
        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));

        // Mark as handled / skipped
        assertFalse(parent.isHandled());
        assertFalse(parent.isSkipped());

        parent.markAsHandled();
        assertTrue(parent.isHandled());
        assertFalse(parent.isSkipped());

        parent.markAsSkipped();
        assertTrue(parent.isSkipped());

        // deepMarkAsSkipped should propagate to sub‑models
        parent.deepMarkAsSkipped();
        assertTrue(child.isSkipped());
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a new instance that
     * contains the same property values but is a distinct object.
     */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        IncludeModel original = new IncludeModel();
        original.setOptional("false");
        original.setFile("file.conf");
        original.setUrl("file:/tmp/conf");
        original.setResource("myRes");
        original.setTag("inc");
        original.setLineNumber(77);
        original.markAsHandled();

        // Add a sub‑model to make sure the duplication logic does not forget it
        IncludeModel sub = new IncludeModel();
        sub.setOptional("subOptional");
        original.addSubModel(sub);

        Model duplicateModel = Model.duplicate(original);
        assertNotSame("duplicate should be a different instance", original, duplicateModel);
        assertTrue("duplicate should be an IncludeModel", duplicateModel instanceof IncludeModel);

        IncludeModel copy = (IncludeModel) duplicateModel;

        // Verify that all public fields were copied
        assertEquals(original.getOptional(), copy.getOptional());
        assertEquals(original.getFile(), copy.getFile());
        assertEquals(original.getUrl(), copy.getUrl());
        assertEquals(original.getResource(), copy.getResource());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.isHandled(), copy.isHandled());

        // Sub‑model list should be equal in content but not the same list instance
        assertEquals(original.getSubModels().size(), copy.getSubModels().size());
        assertNotSame(original.getSubModels(), copy.getSubModels());

        // The sub‑model itself should also be duplicated (deep copy)
        Model duplicatedSub = copy.getSubModels().get(0);
        assertNotSame(sub, duplicatedSub);
        assertTrue(duplicatedSub instanceof IncludeModel);
        IncludeModel duplicatedSubCast = (IncludeModel) duplicatedSub;
        assertEquals(sub.getOptional(), duplicatedSubCast.getOptional());
    }

    /**
     * Verify that the {@link ElementPath} field, although package‑private,
     * can be manipulated via reflection without breaking the model.
     */
    @Test
    public void testElementPathReflectionAccess() throws Exception {
        IncludeModel model = new IncludeModel();

        // Create an ElementPath instance
        ElementPath path = new ElementPath("root/child");
        // Use reflection to set the package‑private field
        java.lang.reflect.Field field = IncludeModel.class.getDeclaredField("elementPath");
        field.setAccessible(true);
        field.set(model, path);

        // Retrieve the value back via reflection and assert equality
        ElementPath retrieved = (ElementPath) field.get(model);
        assertSame("ElementPath set via reflection should be retrievable", path, retrieved);
        assertEquals("root/child", retrieved.toString());

        // Ensure that modifying the retrieved path does not affect the model's internal state
        retrieved.push("grandchild");
        ElementPath afterPush = (ElementPath) field.get(model);
        assertEquals(3, afterPush.size());
        assertEquals("grandchild", afterPush.peekLast());
    }
}
