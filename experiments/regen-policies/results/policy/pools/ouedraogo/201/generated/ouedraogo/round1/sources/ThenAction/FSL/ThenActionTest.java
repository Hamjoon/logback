package ch.qos.logback.core.joran.conditional;
import ch.qos.logback.core.joran.spi.ActionException;


import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ThenActionTest {

    /**
     * Very small {@link Attributes} implementation that lets us control
     * the number of attributes and the values returned for a given name.
     */
    private static class SimpleAttributes implements Attributes {

        private final String[] qNames;
        private final String[] values;

        SimpleAttributes(String... nameValuePairs) {
            // nameValuePairs must contain an even number of elements:
            // name1, value1, name2, value2, ...
            if (nameValuePairs.length % 2 != 0) {
                throw new IllegalArgumentException("Even number of arguments required");
            }
            int size = nameValuePairs.length / 2;
            this.qNames = new String[size];
            this.values = new String[size];
            for (int i = 0; i < size; i++) {
                qNames[i] = nameValuePairs[2 * i];
                values[i] = nameValuePairs[2 * i + 1];
            }
        }

        @Override
        public int getLength() {
            return qNames.length;
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return qNames[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return values[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            for (int i = 0; i < qNames.length; i++) {
                if (qNames[i].equals(qName)) {
                    return i;
                }
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            int idx = getIndex(qName);
            return idx == -1 ? null : values[idx];
        }
    }

    /**
     * Helper method to create a {@link SaxEventInterpretationContext}
     * with a {@code null} {@link ch.qos.logback.core.Context} and a
     * {@code null} {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     * The real Logback implementation tolerates nulls in the constructor,
     * which is sufficient for the unit‑tests that only exercise the
     * {@code ThenAction} logic.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void validPreconditionsShouldAcceptZeroAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new SimpleAttributes(); // zero attributes

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertTrue("validPreconditions must return true when there are no attributes", result);
    }

    @Test
    public void validPreconditionsShouldRejectNonZeroAttributes() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        // One attribute – the validator should flag this as invalid
        Attributes attrs = new SimpleAttributes("someAttr", "someValue");

        boolean result = action.validPreconditions(ctx, "then", attrs);
        assertFalse("validPreconditions must return false when attributes are present", result);
    }

    @Test
    public void buildCurrentModelShouldReturnANewThenModelInstance() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new SimpleAttributes(); // attributes are irrelevant for this method

        Model first = action.buildCurrentModel(ctx, "then", attrs);
        Model second = action.buildCurrentModel(ctx, "then", attrs);

        assertNotNull("buildCurrentModel must never return null", first);
        assertTrue("Returned model must be an instance of ThenModel",
                first instanceof ThenModel);

        // Ensure a fresh instance is created on each call
        assertNotSame("Two consecutive calls must return distinct objects", first, second);
    }

    @Test
    public void thenModelIsInitiallyNotSkippedOrHandled() {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new SimpleAttributes();

        Model model = action.buildCurrentModel(ctx, "then", attrs);
        assertFalse("New ThenModel should not be marked as skipped", model.isSkipped());
        assertFalse("New ThenModel should not be marked as handled", model.isHandled());
    }

    /**
     * Integration‑style test that exercises the protected methods through
     * the public {@code begin} API of {@link BaseModelAction}.
     *
     * The {@code begin} implementation in {@code BaseModelAction}
     * (as defined by Logback) first checks {@code validPreconditions}
     * and, if they succeed, pushes the model built by {@code buildCurrentModel}
     * onto the interpretation context's model stack.
     *
     * This test confirms that behaviour without having to know the exact
     * internals of {@code BaseModelAction}.
     */
    @Test
    public void beginShouldPushThenModelWhenPreconditionsAreSatisfied() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes emptyAttrs = new SimpleAttributes();

        // Preconditions are satisfied because we pass zero attributes
        action.begin(ctx, "then", emptyAttrs);

        // After begin, the context should contain a model on its stack
        assertFalse("Model stack must not be empty after a successful begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top of the model stack must be non‑null", top);
        assertTrue("Top of the stack must be a ThenModel", top instanceof ThenModel);
    }

    /**
     * Verify that {@code begin} throws an {@link ActionException}
     * when preconditions fail (i.e., when attributes are supplied).
     */
    @Test(expected = ActionException.class)
    public void beginShouldThrowWhenPreconditionsFail() throws Exception {
        ThenAction action = new ThenAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new SimpleAttributes("unexpected", "value");

        // This call must raise ActionException because the validator will
        // mark the attributes as invalid.
        action.begin(ctx, "then", attrs);
    }
}
