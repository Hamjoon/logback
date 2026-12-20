package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampActionTest {

    /**
     * Helper subclass that makes the protected methods of {@link TimestampAction}
     * visible for testing.
     */
    private static class TestableTimestampAction extends TimestampAction {
        boolean invokeValidPreconditions(SaxEventInterpretationContext ctx,
                                         String name,
                                         AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String name,
                                      AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Utility method to create an {@link AttributesImpl} populated with the
     * supplied attribute name/value pairs.
     */
    private AttributesImpl attributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // uri, localName, qName, type, value – we only need qName and value.
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /*** --------------------------------------------------------------------- ***
     *  Tests for {@link TimestampAction#validPreconditions(...)}                *
     *-----------------------------------------------------------------------***/

    @Test
    public void validPreconditionsSucceedsWhenKeyAndDatePatternPresent() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );
        // context and element name are irrelevant for the logic under test
        boolean result = action.invokeValidPreconditions(null, "timestamp", attrs);
        assertTrue("Preconditions should be valid when both required attributes are set", result);
    }

    @Test
    public void validPreconditionsFailsWhenKeyMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );
        boolean result = action.invokeValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the key attribute is missing", result);
    }

    @Test
    public void validPreconditionsFailsWhenKeyEmpty() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );
        boolean result = action.invokeValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the key attribute is empty", result);
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey"
        );
        boolean result = action.invokeValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the datePattern attribute is missing", result);
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternEmpty() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, ""
        );
        boolean result = action.invokeValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the datePattern attribute is empty", result);
    }

    /*** --------------------------------------------------------------------- ***
     *  Tests for {@link TimestampAction#buildCurrentModel(...)}                *
     *-----------------------------------------------------------------------***/

    @Test
    public void buildCurrentModelPopulatesAllFields() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        Model model = action.invokeBuildCurrentModel(null, "timestamp", attrs);
        assertThat("Returned model should be a TimestampModel", model, instanceOf(TimestampModel.class));

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy/MM/dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("now", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModelHandlesMissingOptionalAttributesGracefully() {
        TestableTimestampAction action = new TestableTimestampAction();
        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "onlyKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "MM-dd"
                // TIME_REFERENCE_ATTRIBUTE and SCOPE_ATTRIBUTE are omitted on purpose
        );

        Model model = action.invokeBuildCurrentModel(null, "timestamp", attrs);
        assertThat(model, instanceOf(TimestampModel.class));

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("onlyKey", tsModel.getKey());
        assertEquals("MM-dd", tsModel.getDatePattern());
        assertNull("timeReference should be null when not supplied", tsModel.getTimeReference());
        assertNull("scopeStr should be null when not supplied", tsModel.getScopeStr());
    }

    /*** --------------------------------------------------------------------- ***
     *  Integration‑style test exercising the public {@code begin} method to   *
     *  ensure that no unexpected exception is thrown when preconditions are *
     *  satisfied.                                                            *
     *-----------------------------------------------------------------------***/

    @Test
    public void beginDoesNotThrowWhenPreconditionsAreMet() throws Exception {
        // Minimal, functional Context implementation – we only need a non‑null instance.
        Context dummyContext = new Context() {
            public String getName() { return "dummy"; }
            public void setName(String name) {}
            public Context getParent() { return null; }
            public void setParent(Context parent) {}
            public StatusManager getStatusManager() { return null; }
            public void addStatus(Status status) {}
            public void addInfo(String msg) {}
            public void addInfo(String msg, Throwable ex) {}
            public void addWarn(String msg) {}
            public void addWarn(String msg, Throwable ex) {}
            public void addError(String msg) {}
            public void addError(String msg, Throwable ex) {}
            public void reset() {}
            public void start() {}
            public void stop() {}
            public boolean isStarted() { return true; }
            public void register(Object obj) {}
        };

        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter() {
            // all abstract methods are no‑ops for this test
        };

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
        TimestampAction action = new TimestampAction();
        action.setContext(dummyContext);

        AttributesImpl attrs = attributes(
                Action.KEY_ATTRIBUTE, "k",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy"
        );

        // The begin method internally calls validPreconditions and buildCurrentModel.
        // If preconditions are satisfied, no ActionException should be thrown.
        action.begin(ctx, "timestamp", attrs);
        // If we reach here, the test passes.
    }
}
