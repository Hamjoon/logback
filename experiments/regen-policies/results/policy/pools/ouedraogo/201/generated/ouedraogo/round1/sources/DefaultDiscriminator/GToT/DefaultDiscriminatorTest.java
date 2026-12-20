package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefaultDiscriminator}.
 *
 * <p>The class under test is deliberately simple – it always returns the
 * constant {@code "default"} for both {@code getKey()} and
 * {@code getDiscriminatingValue(Object)} regardless of the supplied argument.
 * Nevertheless we verify:
 *
 * <ul>
 *   <li>Correct public method signatures are present.</li>
 *   <li>Normal behaviour (returning the constant).</li>
 *   <li>Edge cases such as {@code null} arguments.</li>
 *   <li>Lifecycle methods inherited from {@link AbstractDiscriminator}.</li>
 *   <li>The {@code DEFAULT} constant value.</li>
 * </ul>
 *
 * No external mocking frameworks are required because the class has no
 * collaborators.
 */
public class DefaultDiscriminatorTest {

    /** Instance under test – we use {@code String} as the generic type, but any type works. */
    private DefaultDiscriminator<String> discriminator;

    @Before
    public void setUp() {
        discriminator = new DefaultDiscriminator<>();
    }

    // ------------------------------------------------------------------------
    // 1. Verify the public constant DEFAULT
    // ------------------------------------------------------------------------
    @Test
    public void constant_DEFAULT_isCorrect() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }

    // ------------------------------------------------------------------------
    // 2. Test getKey()
    // ------------------------------------------------------------------------
    @Test
    public void getKey_returnsDefaultConstant() {
        String key = discriminator.getKey();
        assertEquals(DefaultDiscriminator.DEFAULT, key);
    }

    // ------------------------------------------------------------------------
    // 3. Test getDiscriminatingValue(Object) with a regular non‑null argument
    // ------------------------------------------------------------------------
    @Test
    public void getDiscriminatingValue_withNonNull_returnsDefaultConstant() {
        String result = discriminator.getDiscriminatingValue("any input");
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    // ------------------------------------------------------------------------
    // 4. Edge case: getDiscriminatingValue(null)
    // ------------------------------------------------------------------------
    @Test
    public void getDiscriminatingValue_withNull_returnsDefaultConstant() {
        String result = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    // ------------------------------------------------------------------------
    // 5. Edge case: getDiscriminatingValue with a complex object
    // ------------------------------------------------------------------------
    private static class Complex {
        private final int id;
        Complex(int id) { this.id = id; }
        @Override public String toString() { return "Complex{id=" + id + '}'; }
    }

    @Test
    public void getDiscriminatingValue_withComplexObject_returnsDefaultConstant() {
        Complex complex = new Complex(42);
        String result = discriminator.getDiscriminatingValue(complex.toString());
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    // ------------------------------------------------------------------------
    // 6. Lifecycle methods inherited from AbstractDiscriminator
    // ------------------------------------------------------------------------
    @Test
    public void lifecycle_start_isStarted_returnsTrue() {
        // Initially the discriminator should not be started
        assertFalse(discriminator.isStarted());

        // Start it and verify the state
        discriminator.start();
        assertTrue(discriminator.isStarted());

        // Stop it and verify the state again
        discriminator.stop();
        assertFalse(discriminator.isStarted());
    }

    // ------------------------------------------------------------------------
    // 7. Verify that calling start/stop multiple times does not throw
    // ------------------------------------------------------------------------
    @Test
    public void lifecycle_multipleStartsAndStops_doNotThrow() {
        // Call start twice
        discriminator.start();
        discriminator.start(); // should be idempotent

        // Call stop twice
        discriminator.stop();
        discriminator.stop(); // should be idempotent

        // Final state should be stopped
        assertFalse(discriminator.isStarted());
    }

    // ------------------------------------------------------------------------
    // 8. Verify that the discriminator can be used with a real Context (optional)
    // ------------------------------------------------------------------------
    @Test
    public void setContext_andGetContext_workAsExpected() {
        // Context is part of the inheritance chain (ContextAwareBase)
        Context dummyContext = new Context() {
            // Minimal stub implementation – only methods required for compilation
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
        };

        discriminator.setContext(dummyContext);
        assertSame(dummyContext, discriminator.getContext());
    }
}
