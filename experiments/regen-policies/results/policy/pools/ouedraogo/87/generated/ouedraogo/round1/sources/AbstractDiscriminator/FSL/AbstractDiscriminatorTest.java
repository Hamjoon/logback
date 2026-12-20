package ch.qos.logback.core.sift;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractDiscriminatorTest {

    /**
     * Minimal concrete implementation of {@link AbstractDiscriminator} used only for
     * exercising the lifecycle methods defined in {@link AbstractDiscriminator}.
     */
    private static final class ConcreteDiscriminator extends AbstractDiscriminator<Object> {
        @Override
        public String getDiscriminatingValue(Object e) {
            // simple deterministic implementation for testing
            return e == null ? null : e.toString();
        }

        @Override
        public String getKey() {
            return "testKey";
        }
    }

    @Test
    public void newlyCreatedInstanceIsNotStarted() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        assertFalse("A freshly constructed discriminator should not be started", d.isStarted());
    }

    @Test
    public void startSetsStartedFlag() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        d.start();
        assertTrue("After calling start(), isStarted() should return true", d.isStarted());
    }

    @Test
    public void stopResetsStartedFlag() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        d.start();
        assertTrue("Precondition: discriminator must be started before stop()", d.isStarted());

        d.stop();
        assertFalse("After calling stop(), isStarted() should return false", d.isStarted());
    }

    @Test
    public void startIsIdempotent() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        d.start();
        assertTrue(d.isStarted());

        // invoking start again must not change the state
        d.start();
        assertTrue("Calling start() multiple times should keep the discriminator started", d.isStarted());
    }

    @Test
    public void stopIsIdempotent() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        // stopping before a start should simply keep it stopped
        d.stop();
        assertFalse(d.isStarted());

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());

        // second stop call must leave it stopped
        d.stop();
        assertFalse("Calling stop() multiple times should keep the discriminator stopped", d.isStarted());
    }

    @Test
    public void lifecycleSequenceBehavesAsExpected() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();

        // sequence: start -> stop -> start -> stop
        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());

        d.start();
        assertTrue(d.isStarted());

        d.stop();
        assertFalse(d.isStarted());
    }

    @Test
    public void getDiscriminatingValueHandlesNullGracefully() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        assertNull("getDiscriminatingValue(null) should return null", d.getDiscriminatingValue(null));
    }

    @Test
    public void getDiscriminatingValueReturnsToString() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        Object payload = new Object() {
            @Override
            public String toString() {
                return "payloadString";
            }
        };
        assertEquals("payloadString", d.getDiscriminatingValue(payload));
    }

    @Test
    public void getKeyReturnsConstant() {
        ConcreteDiscriminator d = new ConcreteDiscriminator();
        assertEquals("testKey", d.getKey());
    }
}
