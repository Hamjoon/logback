package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class AppenderBase_isStarted_Test {

    @Mock
    private Context // Context is required by ContextAwareBase
    mockContext;

    private TestAppender appender;

    /**
     * Minimal concrete implementation required to instantiate the abstract class.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op – we only need a concrete class to test start/stop/isStarted.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test.
        appender = new TestAppender();
        // Provide a (mocked) Context so that the underlying ContextAwareBase does not
        // attempt to interact with a real logging context.
        appender.setContext(mockContext);
        // Give the appender a name – not strictly required for the isStarted logic,
        // but mirrors typical usage and avoids potential NPEs in base‑class code.
        appender.setName("testAppender");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Sets the protected volatile {@code started} field via reflection.
     */
    private static void setStartedViaReflection(AppenderBase<?> appender, boolean value) {
        try {
            Field startedField = AppenderBase.class.getDeclaredField("started");
            startedField.setAccessible(true);
            startedField.setBoolean(appender, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to modify 'started' field via reflection", e);
        }
    }

    /**
     * Supplies all cases belonging to the *isStarted() behavior* group.
     */
    private static Stream<Arguments> behaviorProvider() {
        return Stream.of(// 1. default – never started
        Arguments.of("When a newly instantiated AppenderBase has not been started, isStarted() should return false.", (Consumer<TestAppender>) a -> {
        }, /* no action */
        false), // 2. after start()
        Arguments.of("After calling start() on the appender, the internal 'started' flag should be true.", (Consumer<TestAppender>) TestAppender::start, true), // 3. after start() then stop()
        Arguments.of("After start() followed by stop(), isStarted() must return false.", (Consumer<TestAppender>) a -> {
            a.start();
            a.stop();
        }, false), // 4. setStartedViaReflection = true
        Arguments.of("Directly setting the volatile field 'started' to true via reflection should make isStarted() return true.", (Consumer<TestAppender>) a -> setStartedViaReflection(a, true), true), // 5. setStartedViaReflection = false
        Arguments.of("Directly setting the volatile field 'started' to false via reflection should make isStarted() return false.", (Consumer<TestAppender>) a -> setStartedViaReflection(a, false), false));
    }

    /**
     * Supplies all cases belonging to the *isStarted() additional scenarios* group.
     */
    private static Stream<Arguments> additionalScenariosProvider() {
        return Stream.of(// 1. invokeStartTwice
        Arguments.of("Calling start() twice should leave the flag true (idempotent start).", (Consumer<TestAppender>) a -> {
            a.start();
            a.start();
        }, true), // 2. invokeStopWithoutStart
        Arguments.of("Calling stop() without a prior start must keep the flag false.", (Consumer<TestAppender>) TestAppender::stop, false), // 3. invokeStartThenStopThenStart
        Arguments.of("Sequence start → stop → start should result in the flag being true again.", (Consumer<TestAppender>) a -> {
            a.start();
            a.stop();
            a.start();
        }, true), // 4. invokeStartThenReflectionSetFalse
        Arguments.of("After a normal start, forcibly setting the flag to false via reflection must be reflected by isStarted().", (Consumer<TestAppender>) a -> {
            a.start();
            setStartedViaReflection(a, false);
        }, false), // 5. invokeStopThenReflectionSetTrue
        Arguments.of("After a normal stop, forcibly setting the flag to true via reflection must be reflected by isStarted().", (Consumer<TestAppender>) a -> {
            a.stop();
            setStartedViaReflection(a, true);
        }, true), // 6. concurrentStartAndCheck
        Arguments.of("Start the appender in a separate thread and verify that isStarted() reports true after the thread joins.", (Consumer<TestAppender>) a -> {
            Thread t = new Thread(a::start);
            t.start();
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        }, true));
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN – a freshly created appender (handled in @BeforeEach)
        // WHEN
        boolean started = appender.isStarted();
        // THEN
        assertFalse(started, "Appender should not be started before start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN
        // (appender is freshly created and not started)
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started after invoking start()");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        // ensure it is started first
        appender.start();
        assertTrue(appender.isStarted(), "Precondition failed – appender should be started");
        // WHEN
        appender.stop();
        // THEN
        assertFalse(appender.isStarted(), "Appender should not be started after stop()");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorProvider")
    void isStarted_BehaviorGroup(String description, Consumer<TestAppender> action, boolean expected) {
        // GIVEN – the appender is freshly created by @BeforeEach
        // WHEN – perform the scenario‑specific action
        action.accept(appender);
        // THEN – verify the flag reflects the expected state
        assertEquals(expected, appender.isStarted(), () -> "Unexpected isStarted() result: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalScenariosProvider")
    void isStarted_AdditionalScenariosGroup(String description, Consumer<TestAppender> action, boolean expected) {
        // GIVEN – fresh appender from @BeforeEach
        // WHEN – execute the scenario‑specific actions
        action.accept(appender);
        // THEN – assert the observed state matches the expectation
        assertEquals(expected, appender.isStarted(), () -> "Unexpected isStarted() result: " + description);
    }
}
