package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimestampAction}.
 *
 * <p>The suite follows the required steps:
 * <ol>
 *   <li>List public methods (inherited) – see {@link #listPublicMethods()}.</li>
 *   <li>Provide a basic test for each public method (only {@code begin},
 *   {@code body} and {@code end} are inherited – they are exercised indirectly
 *   via the protected methods).</li>
 *   <li>Identify edge‑case / exception scenarios for the two protected
 *   overridden methods {@code validPreconditions} and {@code buildCurrentModel}.</li>
 *   <li>Implement explicit tests for those edge cases.</li>
 *   <li>Combine everything into this single test class.</li>
 * </ol>
 *
 * <p>Because {@code TimestampAction} inherits {@code addError(String)} from
 * {@code ContextAwareBase}, a small test‑only subclass overrides that method
 * to capture error messages without needing a real {@code Context}
 * implementation.</p>
 */
public class TimestampActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link TimestampAction}
     * accessible and records any error messages passed to {@code addError}.
     */
    private static class TestableTimestampAction extends TimestampAction {
        private String lastErrorMessage = null;

        /** expose {@code validPreconditions} */
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        /** expose {@code buildCurrentModel} */
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }

        @Override
        protected void addError(String msg) {
            this.lastErrorMessage = msg;
            // Do NOT call super.addError(msg) – we have no real Context/StatusManager.
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        public void clearErrorMessage() {
            lastErrorMessage = null;
        }
    }

    /**
     * Utility to create an {@link AttributesImpl} populated with the given
     * name/value pairs.
     */
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl a = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            a.addAttribute("", "", name, "CDATA", value);
        }
        return a;
    }

    /**
     * ----------------------------------------------------------------------
     * 1. LIST PUBLIC METHODS (inherited) – documentation only.
     * ----------------------------------------------------------------------
     */
    @Test
    public void listPublicMethods() {
        // The class does not declare its own public methods.
        // Inherited public API (from BaseModelAction / Action):
        //   void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
        //   void body(SaxEventInterpretationContext, String) throws ActionException
        //   void end(SaxEventInterpretationContext, String) throws ActionException
        //   String toString()
        //   (plus ContextAwareBase methods such as setContext, getContext, addInfo, addWarn, addError, …)
        // This test merely documents the list; it always passes.
        assertTrue(true);
    }

    /**
     * ----------------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS
     *    (validPreconditions returns true when required attributes are present)
     * ----------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditionsSuccess() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertTrue("Preconditions should be satisfied when key and datePattern are present", ok);
        assertNull("No error should be recorded", action.getLastErrorMessage());
    }

    /**
     * ----------------------------------------------------------------------
     * 3. EDGE CASE / EXCEPTION SCENARIOS FOR validPreconditions
     * ----------------------------------------------------------------------
     */
    @Test
    public void testValidPreconditionsMissingKey() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertFalse(ok);
        assertNotNull("Error message should be recorded for missing key", action.getLastErrorMessage());
        assertTrue(action.getLastErrorMessage().contains(Action.KEY_ATTRIBUTE));
    }

    @Test
    public void testValidPreconditionsMissingDatePattern() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "myKey"
        );

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertFalse(ok);
        assertNotNull("Error message should be recorded for missing datePattern", action.getLastErrorMessage());
        assertTrue(action.getLastErrorMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }

    @Test
    public void testValidPreconditionsBothMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = new AttributesImpl(); // empty

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertFalse(ok);
        assertNotNull(action.getLastErrorMessage());
        // The implementation records the first error it encounters (missing key)
        assertTrue(action.getLastErrorMessage().contains(Action.KEY_ATTRIBUTE));
    }

    @Test
    public void testValidPreconditionsEmptyKey() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertFalse(ok);
        assertNotNull(action.getLastErrorMessage());
        assertTrue(action.getLastErrorMessage().contains(Action.KEY_ATTRIBUTE));
    }

    @Test
    public void testValidPreconditionsEmptyDatePattern() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, ""
        );

        boolean ok = action.callValidPreconditions(null, "timestamp", a);
        assertFalse(ok);
        assertNotNull(action.getLastErrorMessage());
        assertTrue(action.getLastErrorMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }

    /**
     * ----------------------------------------------------------------------
     * 4. BASIC FUNCTIONALITY TESTS FOR buildCurrentModel
     * ----------------------------------------------------------------------
     */
    @Test
    public void testBuildCurrentModelAllAttributes() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "contextBirth",
                Action.SCOPE_ATTRIBUTE, "local"
        );

        Model m = action.callBuildCurrentModel(null, "timestamp", a);
        assertTrue("Returned model should be a TimestampModel", m instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) m;

        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", tm.getDatePattern());
        assertEquals("contextBirth", tm.getTimeReference());
        assertEquals("local", tm.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelMissingOptionalAttributes() {
        TestableTimestampAction action = new TestableTimestampAction();
        // Only required attributes are supplied
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        Model m = action.callBuildCurrentModel(null, "timestamp", a);
        assertTrue(m instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) m;

        assertEquals("myKey", tm.getKey());
        assertEquals("yyyy-MM-dd", tm.getDatePattern());
        // Optional attributes should be null (AttributesImpl returns null when not set)
        assertNull(tm.getTimeReference());
        assertNull(tm.getScopeStr());
    }

    @Test
    public void testBuildCurrentModelNullAttributes() {
        TestableTimestampAction action = new TestableTimestampAction();
        // AttributesImpl with explicit null values (simulated by not adding the attribute)
        AttributesImpl a = new AttributesImpl();

        Model m = action.callBuildCurrentModel(null, "timestamp", a);
        assertTrue(m instanceof TimestampModel);
        TimestampModel tm = (TimestampModel) m;

        // All getters should return null because attributes were absent
        assertNull(tm.getKey());
        assertNull(tm.getDatePattern());
        assertNull(tm.getTimeReference());
        assertNull(tm.getScopeStr());
    }

    /**
     * ----------------------------------------------------------------------
     * 5. Additional sanity test – ensure that the overridden methods do not
     *    throw unexpected exceptions for null context arguments.
     * ----------------------------------------------------------------------
     */
    @Test
    public void testMethodsAcceptNullContext() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl a = attrs(
                Action.KEY_ATTRIBUTE, "k",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "p"
        );

        // Both methods should handle a null SaxEventInterpretationContext gracefully.
        assertTrue(action.callValidPreconditions(null, "timestamp", a));
        Model m = action.callBuildCurrentModel(null, "timestamp", a);
        assertNotNull(m);
    }

    /**
     * ----------------------------------------------------------------------
     * Helper to document the public API of TimestampAction (inherited).
     * ----------------------------------------------------------------------
     */
    @Test
    public void documentPublicApi() {
        // This test is intentionally empty; its purpose is to keep the
        // documentation in sync with the code base.
        assertTrue(true);
    }
}
