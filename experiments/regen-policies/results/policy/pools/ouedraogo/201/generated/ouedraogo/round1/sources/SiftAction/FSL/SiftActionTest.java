package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SiftActionTest {

    /**
     * A concrete subclass that exposes the protected methods of {@link SiftAction}
     * so that they can be invoked from the test code.
     */
    private static class TestableSiftAction extends SiftAction {
        Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                          String name,
                                          Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Minimal {@link Attributes} implementation that reports zero attributes.
     */
    private static class ZeroAttributes implements Attributes {
        @Override public int getLength() { return 0; }
        @Override public String getURI(int index) { throw new UnsupportedOperationException(); }
        @Override public String getLocalName(int index) { throw new UnsupportedOperationException(); }
        @Override public String getQName(int index) { throw new UnsupportedOperationException(); }
        @Override public String getType(int index) { throw new UnsupportedOperationException(); }
        @Override public String getValue(int index) { throw new UnsupportedOperationException(); }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { throw new UnsupportedOperationException(); }
        @Override public String getType(String qName) { throw new UnsupportedOperationException(); }
        @Override public String getValue(String uri, String localName) { throw new UnsupportedOperationException(); }
        @Override public String getValue(String qName) { throw new UnsupportedOperationException(); }
    }

    /**
     * Minimal {@link Attributes} implementation that reports a single attribute.
     */
    private static class OneAttribute implements Attributes {
        @Override public int getLength() { return 1; }
        @Override public String getURI(int index) { return ""; }
        @Override public String getLocalName(int index) { return ""; }
        @Override public String getQName(int index) { return "attr"; }
        @Override public String getType(int index) { return "CDATA"; }
        @Override public String getValue(int index) { return "value"; }
        @Override public int getIndex(String uri, String localName) { return 0; }
        @Override public int getIndex(String qName) { return 0; }
        @Override public String getType(String uri, String localName) { return "CDATA"; }
        @Override public String getType(String qName) { return "CDATA"; }
        @Override public String getValue(String uri, String localName) { return "value"; }
        @Override public String getValue(String qName) { return "value"; }
    }

    /**
     * Test that {@code buildCurrentModel} creates a non‑null {@link SiftModel}
     * instance and that the returned object is of the expected type.
     */
    @Test
    public void testBuildCurrentModelCreatesSiftModel() {
        TestableSiftAction action = new TestableSiftAction();

        // Both interpretation context and attributes are irrelevant for this method,
        // therefore we pass {@code null}.
        Model model = action.exposeBuildCurrentModel(null, "sift", null);

        assertNotNull("The model returned by buildCurrentModel must not be null", model);
        assertTrue("The model must be an instance of SiftModel", model instanceof SiftModel);
    }

    /**
     * Test that {@code validPreconditions} returns {@code true} when the
     * supplied {@link Attributes} object has zero attributes (the only
     * pre‑condition required by {@link SiftAction}).
     */
    @Test
    public void testValidPreconditionsWithZeroAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        Attributes attrs = new ZeroAttributes();

        // The context is not used by the current validation logic, so {@code null}
        // is acceptable.
        boolean result = action.exposeValidPreconditions(null, "sift", attrs);

        assertTrue("validPreconditions should succeed when there are zero attributes", result);
    }

    /**
     * Test that {@code validPreconditions} returns {@code false} when the
     * supplied {@link Attributes} object contains at least one attribute.
     */
    @Test
    public void testValidPreconditionsWithNonZeroAttributes() {
        TestableSiftAction action = new TestableSiftAction();
        Attributes attrs = new OneAttribute();

        boolean result = action.exposeValidPreconditions(null, "sift", attrs);

        assertFalse("validPreconditions should fail when attributes are present", result);
    }

    /**
     * Verify that the {@code SiftModel} created by {@code buildCurrentModel}
     * behaves like a regular {@link Model} with respect to the default
     * properties (e.g., it is not marked as skipped immediately after creation).
     */
    @Test
    public void testSiftModelInitialState() {
        TestableSiftAction action = new TestableSiftAction();
        Model model = action.exposeBuildCurrentModel(null, "sift", null);

        assertFalse("Newly created SiftModel must not be marked as skipped",
                model.isSkipped());
        assertFalse("Newly created SiftModel must not be marked as handled",
                model.isHandled());
        assertTrue("Newly created SiftModel must be unhandled",
                model.isUnhandled());
    }
}
