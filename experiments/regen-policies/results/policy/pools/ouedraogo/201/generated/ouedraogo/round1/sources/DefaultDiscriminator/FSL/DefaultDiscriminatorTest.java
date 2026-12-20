package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link DefaultDiscriminator}.
 *
 * The goal is to exercise **all** public behaviour of the class:
 * <ul>
 *   <li>the {@code DEFAULT} constant</li>
 *   <li>the two accessor methods {@code getDiscriminatingValue} and {@code getKey}</li>
 *   <li>the {@link LifeCycle} contract inherited from {@link AbstractDiscriminator}</li>
 *   <li>the {@link ContextAwareBase} context handling methods</li>
 * </ul>
 *
 * No external library code is used other than the classes listed in the
 * supplied API description and JUnit / Hamcrest / Mockito which are already
 * available in the test classpath.
 */
public class DefaultDiscriminatorTest {

    /**
     * Verify that the public static constant {@code DEFAULT} is exactly the
     * string {@code "default"} and never {@code null}.
     */
    @Test
    public void testDefaultConstant() {
        assertNotNull("DEFAULT constant must not be null", DefaultDiscriminator.DEFAULT);
        assertEquals("DEFAULT constant must have the expected value", "default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * {@code getDiscriminatingValue} must always return the {@code DEFAULT}
     * constant regardless of the supplied argument – even {@code null}.
     */
    @Test
    public void testGetDiscriminatingValueWithVariousInputs() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();

        // null argument
        assertEquals("null argument should yield DEFAULT", DefaultDiscriminator.DEFAULT,
                disc.getDiscriminatingValue(null));

        // String argument
        assertEquals("String argument should yield DEFAULT", DefaultDiscriminator.DEFAULT,
                disc.getDiscriminatingValue("any string"));

        // Integer argument
        assertEquals("Integer argument should yield DEFAULT", DefaultDiscriminator.DEFAULT,
                disc.getDiscriminatingValue(123));

        // Custom object argument
        class Dummy {}
        assertEquals("Custom object argument should yield DEFAULT", DefaultDiscriminator.DEFAULT,
                disc.getDiscriminatingValue(new Dummy()));
    }

    /**
     * {@code getKey} must always return the {@code DEFAULT} constant.
     */
    @Test
    public void testGetKey() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();
        assertEquals("getKey() must return DEFAULT", DefaultDiscriminator.DEFAULT, disc.getKey());
    }

    /**
     * The LifeCycle methods (start, stop, isStarted) are inherited from
     * {@link AbstractDiscriminator}.  The contract states:
     * <ul>
     *   <li>After {@code start()} the discriminator reports {@code isStarted()==true}</li>
     *   <li>After {@code stop()} the discriminator reports {@code isStarted()==false}</li>
     * </ul>
     * The test simply verifies that these state transitions happen without
     * throwing an exception.
     */
    @Test
    public void testLifeCycleBehaviour() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();

        // Initially not started
        assertFalse("Initially the discriminator must not be started", disc.isStarted());

        // Start and verify state
        disc.start();
        assertTrue("After start() the discriminator must be started", disc.isStarted());

        // Stop and verify state
        disc.stop();
        assertFalse("After stop() the discriminator must not be started", disc.isStarted());
    }

    /**
     * {@link ContextAwareBase} provides context handling.  We verify that a
     * {@link Context} instance can be attached and later retrieved unchanged.
     * Mockito is used to create a lightweight mock of {@code Context}.
     */
    @Test
    public void testContextHandling() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();

        // Create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Attach the context
        disc.setContext(mockContext);

        // Retrieve and verify that it is the same instance we set
        assertSame("The context retrieved must be the same instance that was set",
                mockContext, disc.getContext());
    }

    /**
     * Verify that the informational logging methods inherited from
     * {@link ContextAwareBase} do not throw exceptions when invoked.
     * The underlying {@link StatusManager} is a mock, allowing us to
     * confirm that a status is indeed added.
     */
    @Test
    public void testLoggingMethodsDoNotThrow() {
        DefaultDiscriminator<Object> disc = new DefaultDiscriminator<>();

        // Mock a StatusManager and wire it to the discriminator via a mock Context
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        disc.setContext(mockContext);

        // The following calls should not throw and should delegate to the mock StatusManager
        disc.addInfo("info message");
        disc.addWarn("warn message");
        disc.addError("error message");

        // Verify that the mock StatusManager received exactly three statuses
        Mockito.verify(mockStatusManager, Mockito.times(3)).add(Mockito.any(Status.class));
    }
}
