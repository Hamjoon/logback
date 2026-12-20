package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link AbstractDiscriminator}.
 *
 * <p>The tests focus on the lifecycle management provided by
 * {@link AbstractDiscriminator}: {@code start()}, {@code stop()} and
 * {@code isStarted()}.  A minimal concrete subclass is defined inside the test
 * suite so that we can instantiate the abstract class without using any
 * external mocking frameworks.</p>
 */
public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator}.
     * The generic type is {@link Object} because the discriminating value is
     * irrelevant for the lifecycle tests.
     */
    private static final class TestDiscriminator extends AbstractDiscriminator<Object> {
        private static final String KEY = "testKey";

        @Override
        public String getDiscriminatingValue(Object event) {
            // Simple deterministic implementation – not used in lifecycle tests.
            return event == null ? "null" : event.toString();
        }

        @Override
        public String getKey() {
            return KEY;
        }
    }

    /**
     * Helper factory method to create a fresh instance for each test.
     */
    private TestDiscriminator newDiscriminator() {
        return new TestDiscriminator();
    }

    @Test
    public void newlyCreatedDiscriminatorShouldNotBeStarted() {
        TestDiscriminator d = newDiscriminator();

        // The discriminator has just been instantiated – it must be stopped.
        assertThat("Initially not started", d.isStarted(), is(false));
    }

    @Test
    public void startShouldMarkDiscriminatorAsStarted() {
        TestDiscriminator d = newDiscriminator();

        d.start();

        assertThat("After start()", d.isStarted(), is(true));
    }

    @Test
    public void stopShouldMarkDiscriminatorAsStopped() {
        TestDiscriminator d = newDiscriminator();

        d.start();          // first put it into the started state
        d.stop();           // then stop it

        assertThat("After stop()", d.isStarted(), is(false));
    }

    @Test
    public void startCanBeCalledMultipleTimesWithoutSideEffect() {
        TestDiscriminator d = newDiscriminator();

        d.start();
        assertTrue(d.isStarted());

        // second call – should remain started and not throw
        d.start();
        assertTrue(d.isStarted());
    }

    @Test
    public void stopCanBeCalledMultipleTimesWithoutSideEffect() {
        TestDiscriminator d = newDiscriminator();

        // stop before start – should stay stopped
        d.stop();
        assertFalse(d.isStarted());

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());

        // second stop – still stopped, no exception
        d.stop();
        assertFalse(d.isStarted());
    }

    @Test
    public void startStopStartSequenceShouldToggleStateCorrectly() {
        TestDiscriminator d = newDiscriminator();

        // 1️⃣ start
        d.start();
        assertTrue(d.isStarted());

        // 2️⃣ stop
        d.stop();
        assertFalse(d.isStarted());

        // 3️⃣ start again
        d.start();
        assertTrue(d.isStarted());
    }

    @Test
    public void getKeyAndDiscriminatingValueAreUnaffectedByLifecycle() {
        TestDiscriminator d = newDiscriminator();

        // Before any lifecycle change
        assertEquals("testKey", d.getKey());
        assertEquals("null", d.getDiscriminatingValue(null));

        d.start();
        assertEquals("testKey", d.getKey());
        assertEquals("null", d.getDiscriminatingValue(null));

        d.stop();
        assertEquals("testKey", d.getKey());
        assertEquals("null", d.getDiscriminatingValue(null));
    }
}
