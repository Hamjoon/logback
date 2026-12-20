package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeModel}.
 *
 * The class itself does not declare any public behaviour – it inherits all
 * public methods from {@link ResourceModel} and {@link Model}.  The test suite
 * therefore exercises every inherited public method, checks normal use
 * cases, and adds edge‑case / exceptional scenarios (null values, duplicate
 * handling, state‑propagation, etc.).
 *
 * No external libraries (apart from JUnit, Hamcrest and the classes under test)
 * are used – no mocking or subclassing of library abstractions.
 */
public class IncludeModelTest {

    /* --------------------------------------------------------------------- *
     * Helper factory methods
     * --------------------------------------------------------------------- */

    private IncludeModel newIncludeModel() {
        return new IncludeModel();
    }

    private ResourceModel newResourceModel() {
        return new ResourceModel();
    }

    /* --------------------------------------------------------------------- *
     * Tests for getters / setters defined in ResourceModel
     * --------------------------------------------------------------------- */

    @Test
    public void testOptionalGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertNull("optional should be null by default", model.getOptional());

        model.setOptional("someOptional");
        assertEquals("someOptional", model.getOptional());

        model.setOptional(null);
        assertNull("optional may be set back to null", model.getOptional());
    }

    @Test
    public void testFileGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertNull(model.getFile());

        model.setFile("myFile.xml");
        assertEquals("myFile.xml", model.getFile());

        model.setFile("");
        assertEquals("", model.getFile());
    }

    @Test
    public void testUrlGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertNull(model.getUrl());

        model.setUrl("http://example.com/config.xml");
        assertEquals("http://example.com/config.xml", model.getUrl());

        model.setUrl(null);
        assertNull(model.getUrl());
    }

    @Test
    public void testResourceGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertNull(model.getResource());

        model.setResource("classpath:myresource.xml");
        assertEquals("classpath:myresource.xml", model.getResource());

        model.setResource("");
        assertEquals("", model.getResource());
    }

    /* --------------------------------------------------------------------- *
     * Tests for getters / setters defined in Model
     * --------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertNull(model.getTag());

        model.setTag("include");
        assertEquals("include", model.getTag());

        model.setTag(null);
        assertNull(model.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        IncludeModel model = newIncludeModel();
        assertEquals(0, model.getLineNumber());

        model.setLineNumber(42);
        assertEquals(42, model.getLineNumber());

        model.setLineNumber(-1);
        assertEquals(-1, model.getLineNumber());
    }

    @Test
    public void testBodyTextAddAndGet() {
        IncludeModel model = newIncludeModel();
        assertEquals("", model.getBodyText());

        model.addText("first");
        assertEquals("first", model.getBodyText());

        model.addText("second");
        assertEquals("firstsecond", model.getBodyText());

        model.addText("");
        assertEquals("firstsecond", model.getBodyText());
    }

    @Test
    public void testSubModelAddAndRetrieve() {
        IncludeModel parent = newIncludeModel();
        ResourceModel child = newResourceModel();

        assertTrue("initial sub‑model list should be empty", parent.getSubModels().isEmpty());

        parent.addSubModel(child);
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertSame(child, subs.get(0));

        // Adding the same instance again should increase the list size
        parent.addSubModel(child);
        assertThat(parent.getSubModels(), hasSize(2));
    }

    /* --------------------------------------------------------------------- *
     * Tests for state handling (skip / handle) defined in Model
     * --------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        IncludeModel model = newIncludeModel();
        assertFalse(model.isSkipped());

        model.markAsSkipped();
        assertTrue(model.isSkipped());
    }

    @Test
    public void testDeepMarkAsSkippedPropagatesToSubModels() {
        IncludeModel parent = newIncludeModel();
        IncludeModel child = newIncludeModel();
        parent.addSubModel(child);

        assertFalse(parent.isSkipped());
        assertFalse(child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledStateTransitions() {
        IncludeModel model = newIncludeModel();

        assertFalse(model.isHandled());
        assertTrue(model.isUnhandled());

        model.markAsHandled();
        assertTrue(model.isHandled());
        assertFalse(model.isUnhandled());
    }

    /* --------------------------------------------------------------------- *
     * Tests for the static duplicate method (Model)
     * --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IncludeModel original = newIncludeModel();
        original.setOptional("opt");
        original.setFile("file.xml");
        original.setTag("inc");
        original.setLineNumber(7);
        original.addText("body");

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate must be a different object", original, copy);
        assertTrue("duplicate should be equal to original", original.equals(copy));
        assertEquals(original.hashCode(), copy.hashCode());

        // Mutating the copy must not affect the original
        if (copy instanceof IncludeModel) {
            ((IncludeModel) copy).setOptional("changed");
            assertNotEquals(original.getOptional(), ((IncludeModel) copy).getOptional());
        }
    }

    @Test
    public void testDuplicateWithNullReturnsNull() {
        assertNull("duplicate(null) should return null", Model.duplicate(null));
    }

    /* --------------------------------------------------------------------- *
     * Tests for equals / hashCode / toString contracts
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeContract() {
        IncludeModel a = newIncludeModel();
        IncludeModel b = newIncludeModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field – equality should break
        a.setTag("different");
        assertFalse(a.equals(b));
        // hashCodes may diverge – not required but we check that they are not forced equal
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithDifferentClassAndNull() {
        IncludeModel model = newIncludeModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testToStringContainsClassName() {
        IncludeModel model = newIncludeModel();
        String s = model.toString();
        assertNotNull(s);
        assertThat(s, containsString(IncludeModel.class.getSimpleName()));
    }

    @Test
    public void testIdStringIsNonNullAndContainsTagIfSet() {
        IncludeModel model = newIncludeModel();
        model.setTag("myTag");
        String id = model.idString();

        assertNotNull(id);
        // The exact format is implementation dependent; we only require that the tag appears.
        assertThat(id, containsString("myTag"));
    }

    /* --------------------------------------------------------------------- *
     * Edge‑case tests for text handling and sub‑model list mutability
     * --------------------------------------------------------------------- */

    @Test
    public void testAddTextWithNullIsIgnored() {
        IncludeModel model = newIncludeModel();
        model.addText(null);
        assertEquals("", model.getBodyText());
    }

    @Test
    public void testAddSubModelWithNullDoesNotThrow() {
        IncludeModel model = newIncludeModel();
        // The API does not forbid null – we verify that adding null does not crash
        model.addSubModel(null);
        assertThat(model.getSubModels(), hasSize(1));
        assertNull(model.getSubModels().get(0));
    }

    @Test
    public void testDeepMarkAsSkippedWithMixedNullSubModels() {
        IncludeModel parent = newIncludeModel();
        parent.addSubModel(null); // null sub‑model
        IncludeModel child = newIncludeModel();
        parent.addSubModel(child);

        parent.deepMarkAsSkipped();

        assertTrue(parent.isSkipped());
        assertTrue(child.isSkipped());
        // No NPE should have been thrown for the null entry
    }
}
