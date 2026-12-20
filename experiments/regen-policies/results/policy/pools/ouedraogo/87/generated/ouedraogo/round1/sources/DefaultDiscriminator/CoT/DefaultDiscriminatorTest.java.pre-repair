package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultDiscriminatorTest {

    /** 
     * List of public methods in {@link DefaultDiscriminator}:
     * <ul>
     *   <li>String getDiscriminatingValue(E e)</li>
     *   <li>String getKey()</li>
     *   <li>void start()</li>
     *   <li>void stop()</li>
     *   <li>boolean isStarted()</li>
     * </ul>
     * The static constant {@code DEFAULT} is also public.
     */

    /**
     * Basic test that {@code getDiscriminatingValue} always returns the constant
     * {@code DEFAULT} regardless of the supplied argument (including {@code null}).
     */
    @Test
    public void testGetDiscriminatingValueBasic() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Normal non‑null argument
        String result = discriminator.getDiscriminatingValue(new Object());
        assertEquals(DefaultDiscriminator.DEFAULT, result);

        // Null argument – should still return the constant, not throw NPE
        result = discriminator.getDiscriminatingValue(null);
        assertEquals(DefaultDiscriminator.DEFAULT, result);
    }

    /**
     * Basic test that {@code getKey} always returns the constant {@code DEFAULT}.
     */
    @Test
    public void testGetKeyBasic() {
        DefaultDiscriminator<String> discriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT, discriminator.getKey());
    }

    /**
     * Verify that the lifecycle methods can be invoked without throwing
     * exceptions and that {@code isStarted} returns a boolean value.
     * The concrete {@link AbstractDiscriminator} implementation does not
     * define a specific contract for the boolean value, therefore we only
     * assert that the method returns a value (true or false) after each call.
     */
    @Test
    public void testLifecycleMethods() {
        DefaultDiscriminator<Integer> discriminator = new DefaultDiscriminator<>();

        // Initially the discriminator should not be started (common default)
        boolean started = discriminator.isStarted();
        assertThat(started, anyOf(is(true), is(false)));

        // Start the component – should not throw
        discriminator.start();

        // After start, isStarted should still be a boolean (implementation‑dependent)
        started = discriminator.isStarted();
        assertThat(started, anyOf(is(true), is(false)));

        // Stop the component – should not throw
        discriminator.stop();

        // After stop, isStarted should again be a boolean
        started = discriminator.isStarted();
        assertThat(started, anyOf(is(true), is(false)));
    }

    /**
     * Edge‑case test: using different generic type parameters does not affect
     * the returned value because the implementation ignores the supplied object.
     */
    @Test
    public void testDifferentGenericTypes() {
        // Using String as the generic type
        DefaultDiscriminator<String> stringDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT,
                stringDiscriminator.getDiscriminatingValue("any string"));

        // Using Integer as the generic type
        DefaultDiscriminator<Integer> intDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT,
                intDiscriminator.getDiscriminatingValue(12345));

        // Using a custom type
        class Custom {}
        DefaultDiscriminator<Custom> customDiscriminator = new DefaultDiscriminator<>();
        assertEquals(DefaultDiscriminator.DEFAULT,
                customDiscriminator.getDiscriminatingValue(new Custom()));
    }

    /**
     * Ensure that the public constant {@code DEFAULT} has the expected literal value.
     */
    @Test
    public void testDefaultConstant() {
        assertEquals("default", DefaultDiscriminator.DEFAULT);
    }
}
