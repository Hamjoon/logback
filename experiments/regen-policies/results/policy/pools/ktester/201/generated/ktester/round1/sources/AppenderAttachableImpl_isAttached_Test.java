package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.AppenderBase;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_isAttached_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used only for the generic type parameter.
     */
    private static class TestEvent {
        // No fields required for the tests
    }

    /**
     * Minimal concrete {@link Appender} implementation used in the tests.
     *
     * <p>It extends {@link AppenderBase} so that all {@link
     * ch.qos.logback.core.spi.ContextAware} methods are already implemented.
     * The {@code append} method is a no‑op because the tests focus solely on
     * attachment semantics.</p>
     */
    private static class TestAppender<E> extends AppenderBase<E> {

        @Override
        protected void append(E eventObject) {
            // No‑op – we never actually append anything in these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Supplies the arguments for {@link #isAttached_scenarios(String, Appender[], boolean, Appender, boolean)}.
     *
     * <p>The mapping between the symbolic names used in the JSON (e.g. {@code appenderA})
     * and concrete {@link TestAppender} instances is performed here.</p>
     */
    private static Stream<Arguments> isAttachedScenarios() {
        // reusable appender instances
        TestAppender<TestEvent> appenderA = new TestAppender<>();
        TestAppender<TestEvent> appenderB = new TestAppender<>();
        TestAppender<TestEvent> appenderAClone = new TestAppender<>();
        appenderA.setName("A");
        appenderB.setName("B");
        // same logical name, different reference
        appenderAClone.setName("A");
        Appender<TestEvent>[] empty = new Appender[0];
        return Stream.of(// 1. Null argument – should always return false
        Arguments.of("Passing a null appender should always return false, regardless of the internal list state.", empty, false, null, false), // 2. No appender added, query non‑null -> false
        Arguments.of("When no appender has been added, isAttached should return false for any non‑null appender.", empty, false, appenderA, false), // 3. Single appender added, query same instance -> true
        Arguments.of("After adding appenderA, isAttached should return true for the exact same instance.", new Appender[] { appenderA }, false, appenderA, true), // 4. Single appender added, query different instance -> false
        Arguments.of("When appenderB (not added) is queried, isAttached must return false even though appenderA is attached.", new Appender[] { appenderA }, false, appenderB, false), // 5. Two appenders added, query appenderA -> true
        Arguments.of("Both appenderA and appenderB are added. isAttached should return true for appenderA.", new Appender[] { appenderA, appenderB }, false, appenderA, true), // 6. Two appenders added, query appenderB -> true
        Arguments.of("Both appenderA and appenderB are added. isAttached should return true for appenderB.", new Appender[] { appenderA, appenderB }, false, appenderB, true), // 7. Appender added then detached, query -> false
        Arguments.of("AppenderA is added and then detached; subsequent isAttached should return false.", new Appender[] { appenderA }, true, appenderA, false), // 8. Clone object (same logical state but different reference) -> false
        Arguments.of("Two distinct objects with identical internal state are created. Only the original is added; querying with the clone should return false because equality is reference‑based.", new Appender[] { appenderA }, false, appenderAClone, false));
    }

    @Test
    void isAttached_returnsFalse_whenArgumentIsNull() {
        assertFalse(aai.isAttached(null), "isAttached(null) should return false");
    }

    @Test
    void isAttached_returnsTrue_whenAppenderIsAlreadyAttached() {
        Appender<TestEvent> appender = new TestAppender<>();
        aai.addAppender(appender);
        assertTrue(aai.isAttached(appender), "Appender that was added should be reported as attached");
    }

    @Test
    void isAttached_returnsFalse_whenAppenderWasNotAdded() {
        Appender<TestEvent> attachedAppender = new TestAppender<>();
        Appender<TestEvent> notAttachedAppender = new TestAppender<>();
        aai.addAppender(attachedAppender);
        assertFalse(aai.isAttached(notAttachedAppender), "Appender that was not added should be reported as not attached");
    }

    /**
     * Parameterised test that iterates over all scenarios defined in the JSON
     * test cases.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isAttachedScenarios")
    void isAttached_scenarios(String description, Appender<TestEvent>[] toAdd, boolean detachBeforeCheck, Appender<TestEvent> query, boolean expected) {
        // add the required appenders
        for (Appender<TestEvent> appender : toAdd) {
            aai.addAppender(appender);
        }
        // optional detach step
        if (detachBeforeCheck && query != null) {
            aai.detachAppender(query);
        }
        boolean actual = aai.isAttached(query);
        assertEquals(expected, actual, () -> String.format("Scenario \"%s\" failed: expected %s but got %s", description, expected, actual));
    }
}
