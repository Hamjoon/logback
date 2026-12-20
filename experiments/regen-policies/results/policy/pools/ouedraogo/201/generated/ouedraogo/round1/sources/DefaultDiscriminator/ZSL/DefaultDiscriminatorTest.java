package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Comprehensive unit tests for {@link DefaultDiscriminator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Constant {@code DEFAULT}</li>
 *   <li>Behaviour of {@code getKey()} and {@code getDiscriminatingValue(Object)}</li>
 *   <li>Life‑cycle methods inherited from {@link AbstractDiscriminator}</li>
 *   <li>Context handling inherited from {@link ch.qos.logback.core.spi.ContextAwareBase}</li>
 * </ul>
 *
 * No external dependencies other than those listed in the provided API are used.
 */
public class DefaultDiscriminatorTest {

    private DefaultDiscriminator<Object> discriminator;

    @Before
    public void setUp() {
        discriminator = new DefaultDiscriminator<>();
    }

    @After
    public void tearDown() {
        // Ensure the discriminator is stopped after each test to avoid side effects.
        discriminator.stop();
    }

    /**
     * Verify that the public constant {@code DEFAULT} equals the string "default".
     */
    @Test
    public void testConstantDefault() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    /**
     * {@code getKey()} must always return the constant {@code DEFAULT},
     * regardless of any internal state.
     */
    @Test
    public void testGetKeyReturnsDefault() {
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * {@code getDiscriminatingValue(Object)} must always return the constant
     * {@code DEFAULT}, even when the argument is {@code null} or an arbitrary object.
     */
    @Test
    public void testGetDiscriminatingValueAlwaysDefault() {
        // Null argument
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(null));

        // Arbitrary non‑null argument
        String payload = "any payload";
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(payload));

        // Different type argument
        Integer number = 42;
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getDiscriminatingValue(number));
    }

    /**
     * The life‑cycle methods {@code start()}, {@code stop()} and {@code isStarted()}
     * are delegated to {@link AbstractDiscriminator}. The contract is that after
     * {@code start()} the discriminator reports {@code isStarted()==true},
     * and after {@code stop()} it reports {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        // Initially not started
        assertFalse(discriminator.isStarted());

        // After start()
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // Starting again must leave it started (idempotent)
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // After stop()
        discriminator.stop();
        assertFalse(discriminator.isStarted());

        // Stopping again must stay stopped
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    /**
     * Verify that {@code setContext} and {@code getContext} work as expected.
     * A mock {@link Context} is used because the concrete implementation is not
     * part of the supplied API.
     */
    @Test
    public void testContextHandling() {
        Context mockContext = Mockito.mock(Context.class);
        // Initially the context is null
        assertNull(discriminator.getContext());

        // Set a context and verify retrieval
        discriminator.setContext(mockContext);
        assertSame(mockContext, discriminator.getContext());

        // Change the context and verify the new reference is returned
        Context anotherMock = Mockito.mock(Context.class);
        discriminator.setContext(anotherMock);
        assertSame(anotherMock, discriminator.getContext());
    }

    /**
     * Ensure that the discriminator implements the {@link Discriminator} interface
     * and that its generic type parameter does not affect behaviour.
     */
    @Test
    public void testInterfaceImplementation() {
        assertTrue(discriminator instanceof Discriminator);
        // The generic type is erased at runtime; we can only test the raw type.
        Discriminator rawDiscriminator = discriminator;
        assertEquals(DefaultDiscriminator.DEFAULT, rawDiscriminator.getKey());
        assertEquals(DefaultDiscriminator.DEFAULT, rawDiscriminator.getDiscriminatingValue("test"));
    }

    /**
     * Verify that calling {@code addInfo}, {@code addWarn} and {@code addError}
     * (inherited from {@link ContextAwareBase}) does not throw any exception,
     * even when no {@link Context} is attached.
     *
     * The internal status handling is not inspected because its API is not
     * exposed in the provided source. The purpose of this test is to confirm
     * graceful handling of these helper methods.
     */
    @Test
    public void testAddInfoWarnErrorDoNotThrow() {
        // No context attached – should still be safe
        discriminator.addInfo("info message");
        discriminator.addWarn("warn message");
        discriminator.addError("error message");

        // Attach a mock context to ensure the methods still work
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        discriminator.setContext(mockContext);

        discriminator.addInfo("info with context");
        discriminator.addWarn("warn with context");
        discriminator.addError("error with context");
    }
}
