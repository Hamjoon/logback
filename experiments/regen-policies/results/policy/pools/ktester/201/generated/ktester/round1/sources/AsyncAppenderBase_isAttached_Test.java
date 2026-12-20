package ch.qos.logback.core;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_isAttached_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * The AsyncAppenderBase under test.
     */
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * A concrete appender used for verification.
     */
    private ListAppender<Integer> listAppender;

    /* --------------------------------------------------------------
     *  Helper – a minimal custom appender used by the JSON‑driven tests.
     * -------------------------------------------------------------- */
    private static class TestAppender extends AppenderBase<Integer> {

        TestAppender(String name) {
            setName(name);
        }

        @Override
        protected void append(Integer eventObject) {
            // No‑op: this test appender does not need to process events.
        }
    }

    /**
     * Container for a single parameterised scenario.
     */
    private static class BasicScenario {

        // "null", "appender1", or a new TestAppender(...)
        final String appenderExpression;

        final boolean expected;

        final String description;

        BasicScenario(String appenderExpression, boolean expected, String description) {
            this.appenderExpression = appenderExpression;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single Context instance that can be reused across tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh AsyncAppenderBase for every test method.
        asyncAppenderBase = new AsyncAppenderBase<>();
        // Configure the AsyncAppenderBase with the shared context.
        asyncAppenderBase.setContext(context);
        // Prepare a simple ListAppender that can be attached/detached.
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("listAppender");
        listAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leaks.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Stop the helper appender as also.
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the "basic attachment scenarios" group.
     * -------------------------------------------------------------- */
    private static Stream<BasicScenario> basicScenarios() {
        return Stream.of(// 1. No appender added yet → should be false
        new BasicScenario("new TestAppender(\"appender1\")", false, "When the AsyncAppenderBase has no attached appenders, isAttached() should return false for a newly created appender."), // 2. After adding → should be true
        new BasicScenario("appender1", true, "After adding an appender via addAppender(appender1), isAttached(appender1) must return true."), // 3. After detaching → should be false
        new BasicScenario("appender1", false, "After detaching the previously added appender with detachAppender(appender1), isAttached(appender1) should return false."), // 4. Null argument → should be false
        new BasicScenario("null", false, "Calling isAttached(null) should safely return false (no NullPointerException) according to AppenderAttachableImpl contract."));
    }

    @Test
    void isAttached_ShouldReturnFalse_WhenAppenderHasNotBeenAdded() {
        // GIVEN – an async appender with no attached appenders
        // (setup performed in @BeforeEach)
        // WHEN – we query the attachment status of a fresh appender
        boolean attached = asyncAppenderBase.isAttached(listAppender);
        // THEN – it should report that the appender is not attached
        assertFalse(attached, "Appender should not be reported as attached before addAppender()");
    }

    @Test
    void isAttached_ShouldReturnTrue_AfterAppenderIsAdded() {
        // GIVEN – an async appender with a ListAppender attached
        asyncAppenderBase.addAppender(listAppender);
        // WHEN – we query the attachment status of the same appender
        boolean attached = asyncAppenderBase.isAttached(listAppender);
        // THEN – it should be reported as attached
        assertTrue(attached, "Appender should be reported as attached after addAppender()");
    }

    @Test
    void isAttached_ShouldReturnFalse_AfterAppenderIsDetachedByInstance() {
        // GIVEN – an async appender with a ListAppender attached
        asyncAppenderBase.addAppender(listAppender);
        assertTrue(asyncAppenderBase.isAttached(listAppender), "Pre‑condition: appender must be attached before detaching");
        // WHEN – we detach the appender using the instance‑based method
        boolean detachResult = asyncAppenderBase.detachAppender(listAppender);
        // THEN – detach should succeed and the appender should no longer be attached
        assertTrue(detachResult, "detachAppender(instance) should return true for a previously attached appender");
        assertFalse(asyncAppenderBase.isAttached(listAppender), "Appender should not be reported as attached after detachAppender(instance)");
    }

    @Test
    void isAttached_ShouldReturnFalse_AfterAppenderIsDetachedByName() {
        // GIVEN – an async appender with a ListAppender attached (named "listAppender")
        asyncAppenderBase.addAppender(listAppender);
        assertTrue(asyncAppenderBase.isAttached(listAppender), "Pre‑condition: appender must be attached before detaching by name");
        // WHEN – we detach the appender using its name
        boolean detachResult = asyncAppenderBase.detachAppender("listAppender");
        // THEN – detach should succeed and the appender should no longer be attached
        assertTrue(detachResult, "detachAppender(name) should return true for a previously attached appender");
        assertFalse(asyncAppenderBase.isAttached(listAppender), "Appender should not be reported as attached after detachAppender(name)");
    }

    @Test
    void isAttached_ShouldReturnFalse_ForDifferentAppenderInstances() {
        // GIVEN – an async appender with one ListAppender attached
        asyncAppenderBase.addAppender(listAppender);
        // AND – a second, distinct appender that has never been added
        ListAppender<Integer> anotherAppender = new ListAppender<>();
        anotherAppender.setContext(context);
        anotherAppender.setName("anotherAppender");
        anotherAppender.start();
        // WHEN – we query the attachment status of the second appender
        boolean attached = asyncAppenderBase.isAttached(anotherAppender);
        // THEN – it should be reported as not attached
        assertFalse(attached, "A different appender instance should not be reported as attached");
        // Cleanup the second appender
        anotherAppender.stop();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicScenarios")
    void isAttached_BasicScenarios(BasicScenario scenario) {
        // --------------------------------------------------------------
        // Resolve the appender instance based on the expression in the scenario.
        // --------------------------------------------------------------
        Appender<Integer> appender;
        switch(scenario.appenderExpression) {
            case "null":
                appender = null;
                break;
            case "appender1":
                // reuse the ListAppender created in @BeforeEach as the "appender1"
                appender = listAppender;
                break;
            default:
                // expression like new TestAppender("appender1")
                // we extract the name between the quotes.
                String name = scenario.appenderExpression.replaceAll("new\\s+TestAppender\\(\"", "").replaceAll("\"\\)", "");
                appender = new TestAppender(name);
                ((TestAppender) appender).start();
                break;
        }
        // --------------------------------------------------------------
        // Set‑up specific to each expectation.
        // --------------------------------------------------------------
        if ("appender1".equals(scenario.appenderExpression) && !scenario.expected) {
            // For the "after detaching" case we need to add then detach first.
            asyncAppenderBase.addAppender(appender);
            boolean detachResult = asyncAppenderBase.detachAppender(appender);
            assertTrue(detachResult, "Pre‑condition: detach should succeed before verification");
        } else if ("appender1".equals(scenario.appenderExpression) && scenario.expected) {
            // For the "after adding" case we simply add the appender.
            asyncAppenderBase.addAppender(appender);
        } else if (scenario.appenderExpression.startsWith("new TestAppender")) {
            // For the "new appender not added" case we do nothing.
        }
        // null case needs no preparation.
        // --------------------------------------------------------------
        // Exercise the method under test.
        // --------------------------------------------------------------
        boolean attached = asyncAppenderBase.isAttached(appender);
        // --------------------------------------------------------------
        // Verify the outcome.
        // --------------------------------------------------------------
        assertEquals(scenario.expected, attached, scenario.description);
    }

    /* --------------------------------------------------------------
     *  Tests for the "multiple appenders" group.
     * -------------------------------------------------------------- */
    @Test
    void isAttached_MultipleAppenders_AttachedAppendersReturnTrue() {
        // GIVEN – two distinct appenders
        TestAppender appenderA = new TestAppender("appenderA");
        TestAppender appenderB = new TestAppender("appenderB");
        appenderA.start();
        appenderB.start();
        asyncAppenderBase.addAppender(appenderA);
        asyncAppenderBase.addAppender(appenderB);
        // WHEN – we query each of them
        boolean attachedA = asyncAppenderBase.isAttached(appenderA);
        boolean attachedB = asyncAppenderBase.isAttached(appenderB);
        // THEN – both must be reported as attached
        assertTrue(attachedA, "After adding appenderA, isAttached(appenderA) must return true.");
        assertTrue(attachedB, "After adding appenderB, isAttached(appenderB) must return true.");
        // Cleanup
        appenderA.stop();
        appenderB.stop();
    }

    @Test
    void isAttached_MultipleAppenders_UnattachedAppenderReturnsFalse() {
        // GIVEN – two attached appenders
        TestAppender appenderA = new TestAppender("appenderA");
        TestAppender appenderB = new TestAppender("appenderB");
        appenderA.start();
        appenderB.start();
        asyncAppenderBase.addAppender(appenderA);
        asyncAppenderBase.addAppender(appenderB);
        // AND – a third appender that is never added
        TestAppender unattached = new TestAppender("unattached");
        unattached.start();
        // WHEN – we query the unattached one
        boolean attached = asyncAppenderBase.isAttached(unattached);
        // THEN – it should be false
        assertFalse(attached, "When multiple appenders are attached, isAttached() should correctly return false for an appender that was never added.");
        // Cleanup
        appenderA.stop();
        appenderB.stop();
        unattached.stop();
    }
}
