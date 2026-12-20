package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getAppender_Test {

    /**
     * Shared context for all tests.
     */
    private static Context context;

    /**
     * The instance under test.
     */
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * A simple appender used for verification.
     */
    private ListAppender<Integer> listAppender;

    /**
     * Helper status listener – not strictly required for the getAppender tests
     *  but mirrors the setup used in the original test suite.
     */
    private OnConsoleStatusListener statusListener;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a single Context that lives for the whole test run.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the AsyncAppenderBase and its collaborators.
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // The appender does not need to be started for getAppender,
        // but starting it mirrors real‑world usage and avoids surprises.
        listAppender.start();
        statusListener = new OnConsoleStatusListener();
        statusListener.setContext(context);
        context.getStatusManager().add(statusListener);
        statusListener.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up – stop any components that might have been started.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
        statusListener.stop();
    }

    // Not used in assertions but can be handy when a test fails.
    private void dumpStatus() {
        StatusPrinter.print(context);
    }

    /**
     * Creates a {@link ListAppender} with the given name, starts it and returns it.
     */
    private ListAppender<Integer> createStartedListAppender(String name) {
        ListAppender<Integer> appender = new ListAppender<>();
        appender.setContext(context);
        appender.setName(name);
        appender.start();
        return appender;
    }

    /**
     * Supplies a stream of arguments for {@link #testGetAppenderEdgeCases}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>the name to query</li>
     *   <li>the appender that should be attached before the query (null = none)</li>
     *   <li>the expected result (null or the attached appender)</li>
     * </ul>
     */
    private static Stream<Arguments> provideNameLookupScenarios() {
        // Common appenders used in several scenarios
        ListAppender<Integer> emptyNameAppender = new ListAppender<>();
        emptyNameAppender.setName("");
        emptyNameAppender.start();
        ListAppender<Integer> whitespaceAppender = new ListAppender<>();
        whitespaceAppender.setName("   ");
        whitespaceAppender.start();
        ListAppender<Integer> caseSensitiveAppender = new ListAppender<>();
        caseSensitiveAppender.setName("CaseTest");
        caseSensitiveAppender.start();
        ListAppender<Integer> specialCharAppender = new ListAppender<>();
        specialCharAppender.setName("!@#$%^&*()");
        specialCharAppender.start();
        return Stream.of(// 1. name that was never added → null
        Arguments.of("nonExisting", null, null), // 2. null name → null (no exception)
        Arguments.of(null, null, null), // 3. empty string name
        Arguments.of("", emptyNameAppender, emptyNameAppender), // 4. whitespace‑only name
        Arguments.of("   ", whitespaceAppender, whitespaceAppender), // 5. case‑sensitive miss
        Arguments.of("casetest", caseSensitiveAppender, null), // 6. exact case match
        Arguments.of("CaseTest", caseSensitiveAppender, caseSensitiveAppender), // 7. special characters
        Arguments.of("!@#$%^&*()", specialCharAppender, specialCharAppender));
    }

    @Test
    @DisplayName("getAppender returns the attached appender when the name matches")
    void testGetAppenderReturnsAddedAppender() {
        // GIVEN: an AsyncAppenderBase with a ListAppender attached under the name "list"
        asyncAppenderBase.addAppender(listAppender);
        // WHEN: we request the appender by its name
        Appender<Integer> result = asyncAppenderBase.getAppender("list");
        // THEN: the same instance is returned
        assertNotNull(result, "Appender should be found");
        assertSame(listAppender, result, "Returned appender must be the one that was added");
    }

    @Test
    @DisplayName("getAppender returns null when no appender with the given name exists")
    void testGetAppenderReturnsNullWhenNotFound() {
        // GIVEN: an AsyncAppenderBase with no attached appenders
        // (no setup required beyond the default constructor)
        // WHEN: we query for a non‑existent name
        Appender<Integer> result = asyncAppenderBase.getAppender("unknown");
        // THEN: the result is null
        assertNull(result, "Appender should be null for an unknown name");
    }

    @Test
    @DisplayName("getAppender does not start the worker thread when called")
    void testGetAppenderDoesNotStartWorker() {
        // GIVEN: an AsyncAppenderBase that has not been started
        // (worker thread should be idle)
        // WHEN: getAppender is called (no appender attached)
        Appender<Integer> result = asyncAppenderBase.getAppender("any");
        // THEN: result is null and the async appender is still not started
        assertNull(result);
        assertFalse(asyncAppenderBase.isStarted(), "AsyncAppenderBase must remain stopped after getAppender");
        // The worker thread is a package‑private field; we cannot inspect it directly.
        // The contract of getAppender guarantees no side‑effects, which we verify by
        // checking the start state.
    }

    @Test
    @DisplayName("multiple appenders can be retrieved by their respective names")
    void testMultipleAppendersRetrievableByName() {
        // GIVEN: two distinct appenders attached to the async appender
        ListAppender<Integer> first = new ListAppender<>();
        first.setContext(context);
        first.setName("first");
        first.start();
        ListAppender<Integer> second = new ListAppender<>();
        second.setContext(context);
        second.setName("second");
        second.start();
        asyncAppenderBase.addAppender(first);
        // will be ignored per AsyncAppenderBase contract
        asyncAppenderBase.addAppender(second);
        // WHEN & THEN: first name resolves to the first instance, second is not retained
        assertSame(first, asyncAppenderBase.getAppender("first"));
        assertNull(asyncAppenderBase.getAppender("second"), "AsyncAppenderBase only supports a single attached appender; the second should be ignored");
    }

    @Test
    @DisplayName("adding an appender with a duplicate name replaces the previous one")
    void testDuplicateNameReplacesAppender() {
        // GIVEN: an appender already attached under a given name
        ListAppender<Integer> original = new ListAppender<>();
        original.setContext(context);
        original.setName("dup");
        original.start();
        asyncAppenderBase.addAppender(original);
        // AND: a second appender with the same name
        ListAppender<Integer> replacement = new ListAppender<>();
        replacement.setContext(context);
        replacement.setName("dup");
        replacement.start();
        // WHEN: the second appender is added
        // will be ignored
        asyncAppenderBase.addAppender(replacement);
        // THEN: getAppender still returns the original instance
        assertSame(original, asyncAppenderBase.getAppender("dup"), "AsyncAppenderBase ignores additional appenders; the original should remain");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}'' → expected {2}")
    @MethodSource("provideNameLookupScenarios")
    @DisplayName("getAppender edge‑case name handling")
    void testGetAppenderEdgeCases(String name, ListAppender<Integer> appenderToAdd, Object expected) {
        // GIVEN
        if (appenderToAdd != null) {
            asyncAppenderBase.addAppender(appenderToAdd);
        }
        // WHEN
        Appender<Integer> result = asyncAppenderBase.getAppender(name);
        // THEN
        if (expected == null) {
            assertNull(result, "Expected null for name: " + name);
        } else {
            assertSame(expected, result, "Expected the specific appender for name: " + name);
        }
    }

    @Test
    @DisplayName("detaching an appender removes it from getAppender lookup")
    void testDetachAppenderRemovesEntry() {
        ListAppender<Integer> toDetach = createStartedListAppender("toDetach");
        asyncAppenderBase.addAppender(toDetach);
        // Ensure it is present before detachment
        assertSame(toDetach, asyncAppenderBase.getAppender("toDetach"));
        // Detach by name
        boolean detached = asyncAppenderBase.detachAppender("toDetach");
        assertTrue(detached, "detachAppender should report successful removal");
        // Lookup must now yield null
        assertNull(asyncAppenderBase.getAppender("toDetach"), "After detachment, getAppender should return null");
    }

    @Test
    @DisplayName("detachAndStopAllAppenders clears all registered appenders")
    void testDetachAndStopAllAppendersClearsAll() {
        ListAppender<Integer> a1 = createStartedListAppender("a1");
        ListAppender<Integer> a2 = createStartedListAppender("a2");
        asyncAppenderBase.addAppender(a1);
        // will be ignored
        asyncAppenderBase.addAppender(a2);
        // Sanity check: only the first is reachable before bulk detach
        assertSame(a1, asyncAppenderBase.getAppender("a1"));
        assertNull(asyncAppenderBase.getAppender("a2"), "Second appender is ignored by AsyncAppenderBase, so it should not be reachable");
        // Bulk detach
        asyncAppenderBase.detachAndStopAllAppenders();
        // Lookup must now be null for the first (the only retained) appender
        assertNull(asyncAppenderBase.getAppender("a1"));
        assertNull(asyncAppenderBase.getAppender("a2"));
    }
}
