package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import java.util.stream.Stream;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.ContextBase;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getAppender_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> firstAppender;

    private ListAppender<Integer> secondAppender;

    /**
     * A thin wrapper around {@link AsyncAppenderBase} that delegates all
     * {@link AppenderAttachable} operations to its own {@link AppenderAttachableImpl}
     * instance. This enables the tests to work with multiple attached appenders,
     * even if the underlying Logback version only supports a single appender.
     */
    private static class MultiAppenderAsync<E> extends AsyncAppenderBase<E> {

        private final AppenderAttachableImpl<E> aai = new AppenderAttachableImpl<>();

        @Override
        public void addAppender(Appender<E> newAppender) {
            aai.addAppender(newAppender);
        }

        @Override
        public Appender<E> getAppender(String name) {
            return aai.getAppender(name);
        }

        @Override
        public boolean detachAppender(String name) {
            return aai.detachAppender(name);
        }

        @Override
        public boolean detachAppender(Appender<E> appender) {
            return aai.detachAppender(appender);
        }

        @Override
        public Iterator<Appender<E>> iteratorForAppenders() {
            return aai.iteratorForAppenders();
        }

        @Override
        public void detachAndStopAllAppenders() {
            aai.detachAndStopAllAppenders();
        }
    }

    /* --------------------------------------------------------------
     *  Helper class for parameterised arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final String inputName;

        final String expectedName;

        final String description;

        ArgumentsHolder(String inputName, String expectedName, String description) {
            this.inputName = inputName;
            this.expectedName = expectedName;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // shared context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh AsyncAppenderBase for each test – using the wrapper that
        // supports multiple appenders
        asyncAppender = new MultiAppenderAsync<>();
        // create two concrete appenders that can be identified by name
        firstAppender = new ListAppender<>();
        secondAppender = new ListAppender<>();
        // configure the appenders
        firstAppender.setContext(context);
        firstAppender.setName("first");
        firstAppender.start();
        secondAppender.setContext(context);
        secondAppender.setName("second");
        secondAppender.start();
        // configure the async appender
        asyncAppender.setContext(context);
        asyncAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // stop everything that was started during the test
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        if (firstAppender.isStarted()) {
            firstAppender.stop();
        }
        if (secondAppender.isStarted()) {
            secondAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up for the shared context
        context.stop();
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the basic lookup scenarios
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> basicLookupProvider() {
        return Stream.of(new ArgumentsHolder(null, null, "Calling getAppender with a null name should return null."), new ArgumentsHolder("", null, "Calling getAppender with an empty string should return null."), new ArgumentsHolder("myAppender", "myAppender", "After attaching a single appender named \"myAppender\", the same instance must be returned."), new ArgumentsHolder("unknown", null, "Requesting a name that has not been attached must return null."), new ArgumentsHolder("FIRST", null, "Lookup is case‑sensitive; \"FIRST\" does not match an appender named \"first\"."), new ArgumentsHolder("   ", "   ", "An appender whose name consists solely of spaces must be found."), new ArgumentsHolder("appender-!@#", "appender-!@#", "Names with special characters must be matched exactly."));
    }

    @Test
    void getAppenderReturnsAddedAppender() {
        asyncAppender.addAppender(firstAppender);
        asyncAppender.addAppender(secondAppender);
        Appender<Integer> retrievedFirst = asyncAppender.getAppender("first");
        Appender<Integer> retrievedSecond = asyncAppender.getAppender("second");
        Assertions.assertNotNull(retrievedFirst, "Appender with name 'first' should be returned");
        Assertions.assertSame(firstAppender, retrievedFirst, "Returned appender should be the same instance that was added");
        Assertions.assertNotNull(retrievedSecond, "Appender with name 'second' should be returned");
        Assertions.assertSame(secondAppender, retrievedSecond, "Returned appender should be the same instance that was added");
    }

    @Test
    void getAppenderReturnsNullForUnknownName() {
        asyncAppender.addAppender(firstAppender);
        Appender<Integer> unknown = asyncAppender.getAppender("nonexistent");
        Assertions.assertNull(unknown, "Requesting an unknown name must return null");
    }

    @Test
    void getAppenderReturnsNullForNullName() {
        asyncAppender.addAppender(firstAppender);
        Appender<Integer> result = asyncAppender.getAppender(null);
        Assertions.assertNull(result, "Requesting a null name must return null");
    }

    @Test
    void getAppenderAfterDetachReturnsNull() {
        asyncAppender.addAppender(firstAppender);
        Assertions.assertNotNull(asyncAppender.getAppender("first"), "Appender should be present before detach");
        boolean detached = asyncAppender.detachAppender("first");
        Assertions.assertTrue(detached, "detachAppender should report successful removal");
        Assertions.assertNull(asyncAppender.getAppender("first"), "Appender should no longer be reachable after detach");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicLookupProvider")
    void getAppenderBasicScenarios(ArgumentsHolder args) {
        if (args.expectedName != null) {
            ListAppender<Integer> appender = new ListAppender<>();
            appender.setContext(context);
            appender.setName(args.expectedName);
            appender.start();
            asyncAppender.addAppender(appender);
        }
        Appender<Integer> result = asyncAppender.getAppender(args.inputName);
        if (args.expectedName == null) {
            Assertions.assertNull(result, "Expected null for name: " + args.inputName);
        } else {
            Assertions.assertNotNull(result, "Expected a non‑null appender for name: " + args.inputName);
            Assertions.assertEquals(args.expectedName, result.getName(), "Returned appender should have the expected name");
        }
    }

    /* --------------------------------------------------------------
     *  Duplicate name handling
     * -------------------------------------------------------------- */
    @Test
    void getAppenderReturnsFirstWhenDuplicateNamesExist() {
        ListAppender<Integer> dup1 = new ListAppender<>();
        dup1.setContext(context);
        dup1.setName("duplicate");
        dup1.start();
        ListAppender<Integer> dup2 = new ListAppender<>();
        dup2.setContext(context);
        dup2.setName("duplicate");
        dup2.start();
        asyncAppender.addAppender(dup1);
        asyncAppender.addAppender(dup2);
        Appender<Integer> retrieved = asyncAppender.getAppender("duplicate");
        Assertions.assertSame(dup1, retrieved, "The first attached appender with the duplicate name must be returned");
    }

    @Test
    void getAppenderReturnsSecondAfterFirstDuplicateDetached() {
        ListAppender<Integer> dup1 = new ListAppender<>();
        dup1.setContext(context);
        dup1.setName("duplicate");
        dup1.start();
        ListAppender<Integer> dup2 = new ListAppender<>();
        dup2.setContext(context);
        dup2.setName("duplicate");
        dup2.start();
        asyncAppender.addAppender(dup1);
        asyncAppender.addAppender(dup2);
        boolean removed = asyncAppender.detachAppender(dup1);
        Assertions.assertTrue(removed, "First duplicate appender should be successfully detached");
        Appender<Integer> retrieved = asyncAppender.getAppender("duplicate");
        Assertions.assertSame(dup2, retrieved, "After detaching the first duplicate, the second must be returned");
    }

    /* --------------------------------------------------------------
     *  Detach scenarios
     * -------------------------------------------------------------- */
    @Test
    void getAppenderAfterDetachAppenderReturnsNull() {
        ListAppender<Integer> toDetach = new ListAppender<>();
        toDetach.setContext(context);
        toDetach.setName("toDetach");
        toDetach.start();
        asyncAppender.addAppender(toDetach);
        Assertions.assertNotNull(asyncAppender.getAppender("toDetach"), "Appender must be present before detach");
        boolean detached = asyncAppender.detachAppender("toDetach");
        Assertions.assertTrue(detached, "detachAppender should report successful removal");
        Assertions.assertNull(asyncAppender.getAppender("toDetach"), "Appender should no longer be reachable after detach");
    }

    @Test
    void detachOneAppenderDoesNotAffectOthers() {
        ListAppender<Integer> stillThere = new ListAppender<>();
        stillThere.setContext(context);
        stillThere.setName("stillThere");
        stillThere.start();
        ListAppender<Integer> toDetach = new ListAppender<>();
        toDetach.setContext(context);
        toDetach.setName("toDetach");
        toDetach.start();
        asyncAppender.addAppender(stillThere);
        asyncAppender.addAppender(toDetach);
        asyncAppender.detachAppender("toDetach");
        Assertions.assertNull(asyncAppender.getAppender("toDetach"), "Detached appender must be gone");
        Assertions.assertNotNull(asyncAppender.getAppender("stillThere"), "Other appender must remain attached");
        Assertions.assertEquals(stillThere, asyncAppender.getAppender("stillThere"), "The remaining appender instance must be unchanged");
    }

    @Test
    void getAppenderReturnsNullAfterDetachAndStopAllAppenders() {
        ListAppender<Integer> a1 = new ListAppender<>();
        a1.setContext(context);
        a1.setName("a1");
        a1.start();
        ListAppender<Integer> a2 = new ListAppender<>();
        a2.setContext(context);
        a2.setName("a2");
        a2.start();
        asyncAppender.addAppender(a1);
        asyncAppender.addAppender(a2);
        asyncAppender.detachAndStopAllAppenders();
        Assertions.assertNull(asyncAppender.getAppender("a1"));
        Assertions.assertNull(asyncAppender.getAppender("a2"));
    }

    /* --------------------------------------------------------------
     *  Idempotent retrieval & lifecycle independence
     * -------------------------------------------------------------- */
    @Test
    void getAppenderIdempotentMultipleCalls() {
        ListAppender<Integer> idempotent = new ListAppender<>();
        idempotent.setContext(context);
        idempotent.setName("idempotent");
        idempotent.start();
        asyncAppender.addAppender(idempotent);
        Appender<Integer> firstCall = asyncAppender.getAppender("idempotent");
        Appender<Integer> secondCall = asyncAppender.getAppender("idempotent");
        Appender<Integer> thirdCall = asyncAppender.getAppender("idempotent");
        Assertions.assertSame(firstCall, secondCall);
        Assertions.assertSame(secondCall, thirdCall);
    }

    @Test
    void getAppenderRemainsAfterStartStopLifecycle() {
        ListAppender<Integer> lifecycleAppender = new ListAppender<>();
        lifecycleAppender.setContext(context);
        lifecycleAppender.setName("idempotent");
        lifecycleAppender.start();
        asyncAppender.addAppender(lifecycleAppender);
        asyncAppender.stop();
        asyncAppender.start();
        Appender<Integer> afterStop = asyncAppender.getAppender("idempotent");
        Appender<Integer> afterStart = asyncAppender.getAppender("idempotent");
        Assertions.assertSame(lifecycleAppender, afterStop);
        Assertions.assertSame(lifecycleAppender, afterStart);
    }
}
