package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.List;

/**
 * JUnit 4 test cases for {@link IncludeModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link ResourceModel} and {@link Model}</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case handling (null values, empty strings, duplicate with null, etc.)</li>
 * </ul>
 *
 * The class under test does not add any new behaviour – it only inherits the
 * public API of {@code ResourceModel} / {@code Model}.  Therefore the test
 * suite concentrates on exercising those inherited methods on an instance of
 * {@code IncludeModel}.
 */
public class IncludeModelTest {

    /** Helper to create a fresh IncludeModel for each test. */
    private IncludeModel newModel() {
        return new IncludeModel();
    }

    /* ---------------------------------------------------------------------- */
    /*  ResourceModel getters / setters                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testOptionalGetterSetter() {
        IncludeModel m = newModel();
        assertNull("optional should be null by default", m.getOptional());

        m.setOptional("myOptional");
        assertEquals("myOptional", m.getOptional());

        // edge case: set null
        m.setOptional(null);
        assertNull(m.getOptional());
    }

    @Test
    public void testFileGetterSetter() {
        IncludeModel m = newModel();
        assertNull(m.getFile());

        m.setFile("config.xml");
        assertEquals("config.xml", m.getFile());

        // edge case: empty string
        m.setFile("");
        assertEquals("", m.getFile());

        // edge case: null
        m.setFile(null);
        assertNull(m.getFile());
    }

    @Test
    public void testUrlGetterSetter() {
        IncludeModel m = newModel();
        assertNull(m.getUrl());

        m.setUrl("http://example.com");
        assertEquals("http://example.com", m.getUrl());

        // edge case: null
        m.setUrl(null);
        assertNull(m.getUrl());
    }

    @Test
    public void testResourceGetterSetter() {
        IncludeModel m = newModel();
        assertNull(m.getResource());

        m.setResource("classpath:myfile.txt");
        assertEquals("classpath:myfile.txt", m.getResource());

        // edge case: empty string
        m.setResource("");
        assertEquals("", m.getResource());

        // edge case: null
        m.setResource(null);
        assertNull(m.getResource());
    }

    /* ---------------------------------------------------------------------- */
    /*  Model tag / lineNumber                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTagGetterSetter() {
        IncludeModel m = newModel();
        assertNull(m.getTag());

        m.setTag("include");
        assertEquals("include", m.getTag());

        // edge case: null tag
        m.setTag(null);
        assertNull(m.getTag());
    }

    @Test
    public void testLineNumberGetterSetter() {
        IncludeModel m = newModel();
        // default line number is usually 0 (implementation‑specific)
        assertEquals(0, m.getLineNumber());

        m.setLineNumber(42);
        assertEquals(42, m.getLineNumber());

        // edge case: negative line number (allowed by the API)
        m.setLineNumber(-1);
        assertEquals(-1, m.getLineNumber());
    }

    /* ---------------------------------------------------------------------- */
    /*  Sub‑model handling                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubModelsInitiallyEmpty() {
        IncludeModel m = newModel();
        List<Model> subs = m.getSubModels();
        assertNotNull("sub‑model list should never be null", subs);
        assertTrue("sub‑model list should be empty initially", subs.isEmpty());
    }

    @Test
    public void testAddSubModel() {
        IncludeModel m = newModel();
        Model child = new IncludeModel(); // any concrete Model works
        m.addSubModel(child);

        List<Model> subs = m.getSubModels();
        assertEquals(1, subs.size());
        assertSame(child, subs.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModel_NullThrowsNPE() {
        IncludeModel m = newModel();
        // According to typical collection contracts, adding null should NPE
        m.addSubModel(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Body text handling                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testBodyTextInitiallyNullOrEmpty() {
        IncludeModel m = newModel();
        // The contract of Model does not guarantee non‑null; accept either.
        String body = m.getBodyText();
        assertTrue(body == null || body.isEmpty());
    }

    @Test
    public void testAddText() {
        IncludeModel m = newModel();
        m.addText("first");
        assertEquals("first", m.getBodyText());

        m.addText(" second");
        // addText appends – we expect concatenation.
        assertEquals("first second", m.getBodyText());

        // edge case: add null (should be ignored or cause NPE; we test for NPE)
        try {
            m.addText(null);
            fail("addText(null) should throw NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Skipped / Handled state                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMarkAsSkippedAndIsSkipped() {
        IncludeModel m = newModel();
        assertFalse(m.isSkipped());

        m.markAsSkipped();
        assertTrue(m.isSkipped());

        // deepMarkAsSkipped should also set the flag (and propagate to children)
        IncludeModel child = new IncludeModel();
        m.addSubModel(child);
        m.deepMarkAsSkipped();
        assertTrue(m.isSkipped());
        assertTrue(child.isSkipped());
    }

    @Test
    public void testHandledStateTransitions() {
        IncludeModel m = newModel();
        assertFalse(m.isHandled());

        m.markAsHandled();
        assertTrue(m.isHandled());

        // After marking as handled, isUnhandled should be false
        assertFalse(m.isUnhandled());

        // Resetting handled state is not part of the public API; we only test
        // the positive path.
    }

    /* ---------------------------------------------------------------------- */
    /*  Duplicate utility method                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesNewInstance() {
        IncludeModel original = newModel();
        original.setFile("file.xml");
        original.setTag("include");
        original.setOptional("yes");

        Model copy = Model.duplicate(original);
        assertNotNull(copy);
        assertNotSame(original, copy);
        assertTrue(copy instanceof IncludeModel);

        IncludeModel copyInc = (IncludeModel) copy;
        // The duplicated model should preserve the property values
        assertEquals("file.xml", copyInc.getFile());
        assertEquals("include", copyInc.getTag());
        assertEquals("yes", copyInc.getOptional());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicate_NullArgumentThrowsNPE() {
        Model.duplicate(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  idString, toString, equals & hashCode                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIdStringAndToStringConsistency() {
        IncludeModel m = newModel();
        m.setTag("inc");
        m.setLineNumber(10);
        String id = m.idString();
        assertNotNull(id);
        assertThat(id, containsString("inc"));
        assertThat(id, containsString("10"));

        String str = m.toString();
        assertNotNull(str);
        // toString usually contains the class name and idString
        assertThat(str, containsString(IncludeModel.class.getSimpleName()));
        assertThat(str, containsString(id));
    }

    @Test
    public void testEqualsAndHashCodeContract() {
        IncludeModel a = newModel();
        IncludeModel b = newModel();

        // initially equal (both empty)
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setFile("a.xml");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        b.setFile("a.xml");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // compare with different type
        assertNotEquals(a, "some string");
    }
}
