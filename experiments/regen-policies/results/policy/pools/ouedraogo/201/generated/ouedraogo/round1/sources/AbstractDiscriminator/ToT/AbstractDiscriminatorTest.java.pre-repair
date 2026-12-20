package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractDiscriminator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle management – {@code start()}, {@code stop()}, {@code isStarted()}</li>
 *   <li>Idempotency of {@code start()} / {@code stop()}</li>
 *   <li>Initial state before any lifecycle operation</li>
 *   <li>Basic {@link ContextAwareBase} behaviour – {@code setContext()} / {@code getContext()}</li>
 *   <li>That the class can be instantiated via a minimal concrete subclass</li>
 * </ul>
 *
 * No mocking of Logback abstract classes or interfaces is performed; only the
 * {@link Context} class (a concrete class) is mocked because it is not part of
 * the tested hierarchy.
 */
public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}
     * required for instantiation.  The generic type is {@code String}
     * because it is simple and does not require any external dependencies.
     */
    private static class TestStringDiscriminator extends AbstractDiscriminator<String> {
        @Override
        public String getDiscriminatingValue(String e) {
            // For testing we simply return the string itself (or null if input is null)
            return e;
        }

        @Override
        public String getKey() {
            return "testKey";
        }
    }

    /**
     * Helper to create a fresh instance for each test method.
     */
    private TestStringDiscriminator createDiscriminator() {
        return new TestStringDiscriminator();
    }

    @Test
    public void initialState_isNotStarted() {
        TestStringDiscriminator d = createDiscriminator();
        assertFalse("Discriminator should not be started after construction", d.isStarted());
    }

    @Test
    public void start_setsStartedTrue() {
        TestStringDiscriminator d = createDiscriminator();
        d.start();
        assertTrue("Discriminator should be started after calling start()", d.isStarted());
    }

    @Test
    public void stop_resetsStartedFlag() {
        TestStringDiscriminator d = createDiscriminator();
        d.start();               // first start it
        d.stop();                // then stop it
        assertFalse("Discriminator should not be started after stop()", d.isStarted());
    }

    @Test
    public void start_isIdempotent() {
        TestStringDiscriminator d = createDiscriminator();
        d.start();
        d.start();               // second call should leave state unchanged
        assertTrue("Repeated start() calls must keep the discriminator started", d.isStarted());
    }

    @Test
    public void stop_isIdempotent() {
        TestStringDiscriminator d = createDiscriminator();
        d.stop();                // stop without a prior start – should stay false
        assertFalse("Discriminator should remain not started after stop() without start()", d.isStarted());
        d.start();
        d.stop();
        d.stop();                // second stop – state must stay false
        assertFalse("Repeated stop() calls must keep the discriminator not started", d.isStarted());
    }

    @Test
    public void startStopCycle_canBeRepeated() {
        TestStringDiscriminator d = createDiscriminator();
        // first cycle
        d.start();
        assertTrue(d.isStarted());
        d.stop();
        assertFalse(d.isStarted());

        // second cycle
        d.start();
        assertTrue(d.isStarted());
        d.stop();
        assertFalse(d.isStarted());
    }

    @Test
    public void contextAware_setAndGetContext() {
        TestStringDiscriminator d = createDiscriminator();
        // By default the context is null
        assertNull("Context should be null before it is set", d.getContext());

        // Create a mock Context (concrete class, allowed to be mocked)
        Context mockContext = Mockito.mock(Context.class);
        d.setContext(mockContext);
        assertThat("Context returned by getContext() must be the one that was set",
                d.getContext(), sameInstance(mockContext));
    }

    @Test
    public void contextAware_addInfoDoesNotThrow() {
        TestStringDiscriminator d = createDiscriminator();
        // The addInfo methods are inherited from ContextAwareBase and should not
        // throw any exception even when passed null arguments.
        d.addInfo("simple message");
        d.addInfo(null);
        d.addInfo("msg with throwable", new RuntimeException("test"));
        d.addInfo(null, null);
        // No assertions – the test passes if no exception is thrown.
    }

    @Test
    public void discriminatingValue_behaviour() {
        TestStringDiscriminator d = createDiscriminator();
        String input = "sample";
        assertEquals("Discriminating value should be the same as the input string",
                input, d.getDiscriminatingValue(input));

        assertNull("Discriminating value should be null when input is null",
                d.getDiscriminatingValue(null));
    }

    @Test
    public void key_isReturnedCorrectly() {
        TestStringDiscriminator d = createDiscriminator();
        assertEquals("Key must match the implementation", "testKey", d.getKey());
    }
}
