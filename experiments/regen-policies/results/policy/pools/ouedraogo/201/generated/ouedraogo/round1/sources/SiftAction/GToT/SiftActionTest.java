package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SiftAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public (inherited) API – indirectly exercised via the protected overrides.</li>
 *   <li>Correct creation of a {@link SiftModel} by {@code buildCurrentModel}.</li>
 *   <li>Pre‑condition validation logic in {@code validPreconditions} for
 *       both the normal (zero attributes) and edge (one or more attributes) cases.</li>
 *   <li>Behaviour when {@code null} is supplied as the {@link Attributes}
 *       argument (expected to throw {@link NullPointerException}).</li>
 * </ul>
 *
 * Because {@code validPreconditions} and {@code buildCurrentModel} are
 * {@code protected} in the base class, a small concrete subclass is used to
 * expose them as public methods for testing purposes.  No mocking or
 * subclassing of abstract library classes is performed – only concrete
 * classes supplied by the library and standard JDK types are instantiated.
 */
public class SiftActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link SiftAction}
     * accessible to the test code.
     */
    private static class TestableSiftAction extends SiftAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Minimal {@link Attributes} implementation representing an empty attribute
     * list (zero attributes).  All methods return values consistent with an
     * empty list.
     */
    private static class EmptyAttributes implements Attributes {
        @Override public int getLength() { return 0; }
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) { return null; }
    }

    /**
     * Minimal {@link Attributes} implementation containing a single attribute.
     * The concrete values are irrelevant – only the non‑zero length matters.
     */
    private static class OneAttribute implements Attributes {
        @Override public int getLength() { return 1; }
        @Override public String getURI(int index) { return "uri"; }
        @Override public String getLocalName(int index) { return "local"; }
        @Override public String getQName(int index) { return "qName"; }
        @Override public String getType(int index) { return "type"; }
        @Override public String getValue(int index) { return "value"; }
        @Override public int getIndex(String uri, String localName) { return 0; }
        @Override public int getIndex(String qName) { return 0; }
        @Override public String getType(String uri, String localName) { return "type"; }
        @Override public String getType(String qName) { return "type"; }
        @Override public String getValue(String uri, String localName) { return "value"; }
        @Override public String getValue(String qName) { return "value"; }
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} with a {@code null}
     * {@link ch.qos.logback.core.Context} and {@link SaxEventInterpreter}.
     * The {@code SiftAction} implementation does not dereference these
     * arguments in the methods we test, so using {@code null} is safe and
     * avoids the need for additional library objects.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /*** -----------------------------------------------------------------
     *  Test: buildCurrentModel should always return a fresh SiftModel.
     * ----------------------------------------------------------------- ***/
    @Test
    public void testBuildCurrentModelCreatesSiftModel() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        Model model = action.callBuildCurrentModel(ctx, "sift", new EmptyAttributes());

        assertNotNull("buildCurrentModel must not return null", model);
        assertTrue("Returned model should be an instance of SiftModel",
                model instanceof SiftModel);
    }

    /*** -----------------------------------------------------------------
     *  Test: validPreconditions returns true when no attributes are supplied.
     * ----------------------------------------------------------------- ***/
    @Test
    public void testValidPreconditionsAcceptsZeroAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.callValidPreconditions(ctx, "sift", new EmptyAttributes());

        assertTrue("validPreconditions should be true for zero attributes", result);
    }

    /*** -----------------------------------------------------------------
     *  Test: validPreconditions returns false when at least one attribute is present.
     * ----------------------------------------------------------------- ***/
    @Test
    public void testValidPreconditionsRejectsNonZeroAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        boolean result = action.callValidPreconditions(ctx, "sift", new OneAttribute());

        assertFalse("validPreconditions should be false when attributes are present", result);
    }

    /*** -----------------------------------------------------------------
     *  Edge‑case test: passing a null Attributes reference should result in
     *  a NullPointerException (the implementation dereferences the argument).
     * ----------------------------------------------------------------- ***/
    @Test(expected = NullPointerException.class)
    public void testValidPreconditionsWithNullAttributesThrowsNPE() {
        TestableSiftAction action = new TestableSiftAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // This call is expected to throw NPE because the method accesses the
        // Attributes object without null‑checking.
        action.callValidPreconditions(ctx, "sift", null);
    }
}
