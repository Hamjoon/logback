package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractDiscriminatorTest {

    // The instance under test – created via Unsafe to avoid subclassing the abstract class.
    private AbstractDiscriminator<Object> discriminator;

    /**
     * Creates an instance of {@link AbstractDiscriminator} without invoking a constructor
     * (the class is abstract, so we cannot instantiate it directly).  This uses the
     * {@code sun.misc.Unsafe} API which is available on all standard JDKs.
     */
    @SuppressWarnings("unchecked")
    private static AbstractDiscriminator<Object> createInstance() throws Exception {
        // Obtain the Unsafe instance via reflection
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // Allocate an instance without calling any constructor
        return (AbstractDiscriminator<Object>) unsafe.allocateInstance(AbstractDiscriminator.class);
    }

    @Before
    public void setUp() throws Exception {
        discriminator = createInstance();
        // Ensure a clean state before each test
        // (the allocated object has its fields zero‑initialised, i.e. started == false)
    }

    @Test
    public void testInitialStateIsNotStarted() {
        assertFalse("Newly allocated discriminator should not be started", discriminator.isStarted());
    }

    @Test
    public void testStartSetsStartedTrue() {
        discriminator.start();
        assertTrue("After start() the discriminator must report started == true", discriminator.isStarted());
    }

    @Test
    public void testStopResetsStartedFalse() {
        discriminator.start();
        assertTrue(discriminator.isStarted());

        discriminator.stop();
        assertFalse("After stop() the discriminator must report started == false", discriminator.isStarted());
    }

    @Test
    public void testStartStopIdempotent() {
        // Call start multiple times – the flag should stay true
        discriminator.start();
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // Call stop multiple times – the flag should stay false
        discriminator.stop();
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    @Test
    public void testImplementsLifeCycleAndDiscriminator() {
        assertThat("Instance should implement LifeCycle", discriminator, instanceOf(LifeCycle.class));
        assertThat("Instance should implement Discriminator", discriminator, instanceOf(Discriminator.class));
    }

    @Test
    public void testStartedFieldReflectivelyMatchesPublicApi() throws Exception {
        // Verify that the private 'started' field mirrors the public isStarted() value
        Field startedField = AbstractDiscriminator.class.getDeclaredField("started");
        startedField.setAccessible(true);

        // Initially false
        assertEquals(false, startedField.getBoolean(discriminator));
        assertEquals(discriminator.isStarted(), startedField.getBoolean(discriminator));

        // After start()
        discriminator.start();
        assertEquals(true, startedField.getBoolean(discriminator));
        assertEquals(discriminator.isStarted(), startedField.getBoolean(discriminator));

        // After stop()
        discriminator.stop();
        assertEquals(false, startedField.getBoolean(discriminator));
        assertEquals(discriminator.isStarted(), startedField.getBoolean(discriminator));
    }

    @Test
    public void testContextAwareBaseBehaviourIsUnchanged() {
        // AbstractDiscriminator extends ContextAwareBase, which provides a default (null) context.
        // Ensure that the inherited methods behave as expected without any explicit configuration.
        assertNull("Context should be null by default", discriminator.getContext());

        // Set a dummy Context (we can use a mock because Context is not part of the library's
        // abstract API we are restricted from mocking – it is a concrete class from the same package)
        Context dummyContext = new Context() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return null; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void addStatusListener(StatusListener listener) {}
            @Override public void removeStatusListener(StatusListener listener) {}
            @Override public List<Status> getStatusList() { return null; }
            @Override public StatusManager getStatusManager() { return null; }
        };
        discriminator.setContext(dummyContext);
        assertSame("Context set via setContext should be returned by getContext", dummyContext, discriminator.getContext());
    }
}
