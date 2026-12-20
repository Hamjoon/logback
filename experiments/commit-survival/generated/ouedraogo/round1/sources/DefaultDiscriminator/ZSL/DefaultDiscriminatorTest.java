package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.AbstractDiscriminator;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultDiscriminatorTest {

    /**
     * Verify that the public constant {@code DEFAULT} is exactly the string "default".
     */
    @Test
    public void constantDefaultShouldBeLiteralDefault() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * The {@code getKey()} method must always return the constant {@code DEFAULT},
     * regardless of the generic type argument.
     */
    @Test
    public void getKeyAlwaysReturnsDefault() {
        DefaultDiscriminator<String> disc = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, disc.getKey());
    }

    /**
     * The {@code getDiscriminatingValue(Object)} method must always return the constant
     * {@code DEFAULT}, even when the supplied argument is {@code null} or an arbitrary object.
     */
    @Test
    public void getDiscriminatingValueAlwaysReturnsDefault() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();

        // null argument
        assertEquals(DefaultDiscriminator.DEFAULT, disc.getDiscriminatingValue(null));

        // non‑null argument (String)
        assertEquals(DefaultDiscriminator.DEFAULT, disc.getDiscriminatingValue("any string"));

        // non‑null argument (custom object)
        Object payload = new Object();
        assertEquals(DefaultDiscriminator.DEFAULT, disc.getDiscriminatingValue(payload));
    }

    /**
     * The lifecycle methods inherited from {@link AbstractDiscriminator} must obey the
     * {@link LifeCycle} contract: initially not started, {@code start()} sets the state
     * to started, and {@code stop()} resets it to not started.
     */
    @Test
    public void lifecycleMethodsWorkAsExpected() {
        DefaultDiscriminator<Integer> disc = new DefaultDiscriminator<>();

        // freshly created discriminator must not be started
        assertFalse(disc.isStarted());

        // after start it must be started
        disc.start();
        assertTrue(disc.isStarted());

        // after stop it must be not started again
        disc.stop();
        assertFalse(disc.isStarted());
    }

    /**
     * The {@link ContextAwareBase} behaviour (inherited by {@link AbstractDiscriminator})
     * should allow setting and retrieving a {@link Context}. Since the concrete
     * {@code Context} implementation is not part of the supplied API, we simply verify
     * that the getter returns the same instance that was set (including {@code null}).
     */
    @Test
    public void contextAwareSetAndGetContext() {
        DefaultDiscriminator<String> disc = new DefaultDiscriminator<>();

        // initially no context
        assertNull(disc.getContext());

        // set a null context explicitly – should be returned unchanged
        disc.setContext(null);
        assertNull(disc.getContext());

        // we cannot instantiate a real Context (its constructor is not public in the
        // supplied API), but we can still verify that the reference is stored correctly.
        // For that purpose we use a simple anonymous subclass of Context (which is allowed
        // because Context is a concrete class in the real library).  The test does not
        // depend on any behaviour of the Context implementation.
        Context dummyContext = new Context() {
            // minimal stub implementation – all methods are no‑ops or return defaults
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void reset() {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public void removeObject(String key) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public void setStatusManager(StatusManager sm) {}
        };

        disc.setContext(dummyContext);
        assertSame(dummyContext, disc.getContext());
    }

    /**
     * Verify that the informational logging helpers inherited from {@link ContextAwareBase}
     * do not throw any exceptions when invoked. These methods are side‑effect free for the
     * purpose of this unit test.
     */
    @Test
    public void loggingHelpersDoNotThrow() {
        DefaultDiscriminator<String> disc = new DefaultDiscriminator<>();

        // The following calls are expected to complete without throwing.
        disc.addInfo("simple info message");
        disc.addInfo("info with exception", new RuntimeException("test"));
        disc.addWarn("simple warning");
        disc.addWarn("warning with exception", new IllegalArgumentException("test"));
        disc.addError("simple error");
        disc.addError("error with exception", new IllegalStateException("test"));
    }
}
