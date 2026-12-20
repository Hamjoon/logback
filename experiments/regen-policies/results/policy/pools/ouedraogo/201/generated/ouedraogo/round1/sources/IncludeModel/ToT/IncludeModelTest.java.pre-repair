package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeModel}.
 *
 * The class under test does not declare any behaviour of its own – it merely
 * inherits everything from {@link ResourceModel} → {@link Model}.  The tests
 * therefore verify that the inherited contract works correctly for an
 * {@code IncludeModel} instance and that edge‑cases (nulls, empty strings,
 * duplicate handling, etc.) are handled as expected.
 */
public class IncludeModelTest {

    /** Helper to create a fresh IncludeModel for each test. */
    private IncludeModel newModel() {
        return new IncludeModel();
    }

    /** Verify that a newly created model has all properties at their default values. */
    @Test
    public void testDefaultState() {
        IncludeModel m = newModel();

        // ResourceModel properties
        assertNull("optional should be null by default", m.getOptional());
        assertNull("file should be null by default", m.getFile());
        assertNull("url should be null by default", m.getUrl());
        assertNull("resource should be null by default", m.getResource());

        // Model properties
        assertNull("tag should be null by default", m.getTag());
        assertEquals("lineNumber should be 0 by default", 0, m.getLineNumber());
        assertTrue("subModels list should be empty", m.getSubModels().isEmpty());
        assertNull("bodyText should be null by default", m.getBodyText());

        // Skipping / handling flags
        assertFalse("should not be skipped initially", m.isSkipped());
        assertTrue("should be unhandled initially", m.isUnhandled());
        assertFalse("should not be handled initially", m.isHandled());
    }

    /** Test setters and getters for the four ResourceModel string properties. */
    @Test
    public void testResourceModelSettersAndGetters() {
        IncludeModel m = newModel();

        m.setOptional("optionalValue");
        assertEquals("optional getter", "optionalValue", m.getOptional());

        m.setFile("someFile.xml");
        assertEquals("file getter", "someFile.xml", m.getFile());

        m.setUrl("http://example.com");
        assertEquals("url getter", "http://example.com", m.getUrl());

        m.setResource("classpath:myResource");
        assertEquals("resource getter", "classpath:myResource", m.getResource());

        // Edge case: set to null again
        m.setOptional(null);
        assertNull("optional after setting null", m.getOptional());
    }

    /** Test tag and line number handling. */
    @Test
    public void testTagAndLineNumber() {
        IncludeModel m = newModel();

        m.setTag("include");
        assertEquals("tag getter", "include", m.getTag());

        m.setLineNumber(42);
        assertEquals("lineNumber getter", 42, m.getLineNumber());

        // Edge case: empty tag and negative line number (allowed by API)
        m.setTag("");
        assertEquals("empty tag", "", m.getTag());

        m.setLineNumber(-1);
        assertEquals("negative line number", -1, m.getLineNumber());
    }

    /** Verify sub‑model collection behaviour. */
    @Test
    public void testSubModelManagement() {
        IncludeModel parent = newModel();
        IncludeModel child1 = newModel();
        IncludeModel child2 = newModel();

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertThat("subModels size", subs, hasSize(2));
        assertThat("contains child1", subs, hasItem(child1));
        assertThat("contains child2", subs, hasItem(child2));

        // Edge case: adding null should throw NPE (the implementation in Model does this)
        try {
            parent.addSubModel(null);
            fail("addSubModel(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /** Test body text handling via addText / getBodyText. */
    @Test
    public void testBodyText() {
        IncludeModel m = newModel();

        m.addText("first line");
        assertEquals("body after first add", "first line", m.getBodyText());

        m.addText("\nsecond line");
        assertEquals("body after second add", "first line\nsecond line", m.getBodyText());

        // Edge case: adding null should be a no‑op (Model treats null as empty)
        m.addText(null);
        assertEquals("body unchanged after adding null", "first line\nsecond line", m.getBodyText());
    }

    /** Verify skipping flags work as specified. */
    @Test
    public void testSkippingFlags() {
        IncludeModel m = newModel();

        m.markAsSkipped();
        assertTrue("isSkipped after markAsSkipped", m.isSkipped());

        // deepMarkAsSkipped should also set the flag (and affect sub‑models)
        IncludeModel child = newModel();
        m.addSubModel(child);
        m.deepMarkAsSkipped();
        assertTrue("parent still skipped after deepMarkAsSkipped", m.isSkipped());
        assertTrue("child skipped after deepMarkAsSkipped", child.isSkipped());
    }

    /** Verify handling flags and the unhandled/handled relationship. */
    @Test
    public void testHandlingFlags() {
        IncludeModel m = newModel();

        assertTrue("initially unhandled", m.isUnhandled());
        assertFalse("initially handled", m.isHandled());

        m.markAsHandled();
        assertFalse("no longer unhandled after handled", m.isUnhandled());
        assertTrue("isHandled after markAsHandled", m.isHandled());
    }

    /** Test that duplicate creates a distinct but equal model. */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IncludeModel original = newModel();
        original.setOptional("opt");
        original.setFile("file.xml");
        original.setUrl("http://url");
        original.setResource("res");
        original.setTag("inc");
        original.setLineNumber(7);
        original.addText("body");

        Model copy = Model.duplicate(original);
        assertNotSame("duplicate should be a different instance", original, copy);
        assertTrue("duplicate should be equal according to equals()", original.equals(copy));

        // Changing the copy must not affect the original (deep copy semantics)
        if (copy instanceof IncludeModel) {
            IncludeModel copyInc = (IncludeModel) copy;
            copyInc.setOptional("changed");
            assertEquals("original optional unchanged", "opt", original.getOptional());
            assertEquals("copy optional changed", "changed", copyInc.getOptional());
        }
    }

    /** Verify that makeNewInstance returns a fresh IncludeModel. */
    @Test
    public void testMakeNewInstance() throws Exception {
        IncludeModel m = newModel();
        Model fresh = m.makeNewInstance();

        assertNotSame("makeNewInstance should not return the same instance", m, fresh);
        assertTrue("fresh instance should be of type IncludeModel", fresh instanceof IncludeModel);
    }

    /** Verify that mirror copies all mutable properties from another model. */
    @Test
    public void testMirrorCopiesProperties() {
        IncludeModel source = newModel();
        source.setOptional("opt");
        source.setFile("file.xml");
        source.setUrl("http://url");
        source.setResource("res");
        source.setTag("srcTag");
        source.setLineNumber(99);
        source.addText("source body");

        IncludeModel target = newModel();
        target.mirror(source);

        // All properties should now match
        assertEquals(source.getOptional(), target.getOptional());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getUrl(), target.getUrl());
        assertEquals(source.getResource(), target.getResource());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
        assertEquals(source.getBodyText(), target.getBodyText());

        // Sub‑models are *not* copied by mirror (by design). Ensure they remain independent.
        assertTrue("target should have no sub‑models after mirror", target.getSubModels().isEmpty());
    }

    /** Verify idString never returns null and contains class name. */
    @Test
    public void testIdString() {
        IncludeModel m = newModel();
        String id = m.idString();
        assertNotNull("idString should not be null", id);
        assertThat("idString should contain class name", id, containsString(IncludeModel.class.getSimpleName()));
    }

    /** Basic sanity check for equals / hashCode contract. */
    @Test
    public void testEqualsAndHashCodeContract() {
        IncludeModel a = newModel();
        IncludeModel b = newModel();

        // Initially equal (both empty)
        assertEquals("empty models should be equal", a, b);
        assertEquals("hash codes should match for equal objects", a.hashCode(), b.hashCode());

        // Differ after mutating one field
        a.setFile("file1");
        assertNotEquals("models should differ after mutation", a, b);
        // hashCode may differ – not required to be equal when objects differ
    }

    /** Ensure toString returns a non‑null, readable representation. */
    @Test
    public void testToStringNotNull() {
        IncludeModel m = newModel();
        String s = m.toString();
        assertNotNull("toString must not return null", s);
        assertThat("toString should contain class name", s, containsString(IncludeModel.class.getSimpleName()));
    }
}
