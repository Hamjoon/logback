package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultDiscriminatorTest {

    /** -----------------------------------------------------------------
     *  List of public methods (including inherited LifeCycle methods)
     *  -----------------------------------------------------------------
     *  1. String getDiscriminatingValue(E e)
     *  2. String getKey()
     *  3. void start()                // from LifeCycle / AbstractDiscriminator
     *  4. void stop()                 // from LifeCycle / AbstractDiscriminator
     *  5. boolean isStarted()         // from LifeCycle / AbstractDiscriminator
     *  -----------------------------------------------------------------
     */

    /** ---------------------------------------------------------------
     *  Basic test for getDiscriminatingValue – normal usage
     *  --------------------------------------------------------------- */
    @Test
    public void testGetDiscriminatingValue_returnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        Object anyObject = new Object();
        assertEquals("default", discriminator.getDiscriminatingValue(anyObject));
    }

    /** ---------------------------------------------------------------
     *  Edge‑case test for getDiscriminatingValue – null argument
     *  --------------------------------------------------------------- */
    @Test
    public void testGetDiscriminatingValue_withNull_returnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals("default", discriminator.getDiscriminatingValue(null));
    }

    /** ---------------------------------------------------------------
     *  Edge‑case test for getDiscriminatingValue – different generic types
     *  --------------------------------------------------------------- */
    @Test
    public void testGetDiscriminatingValue_withVariousTypes_returnsDefault() {
        DefaultDiscriminator<String> stringDiscriminator = new DefaultDiscriminator<>();
        assertEquals("default", stringDiscriminator.getDiscriminatingValue("test string"));

        DefaultDiscriminator<Integer> intDiscriminator = new DefaultDiscriminator<>();
        assertEquals("default", intDiscriminator.getDiscriminatingValue(123));

        DefaultDiscriminator<CustomBean> beanDiscriminator = new DefaultDiscriminator<>();
        assertEquals("default", beanDiscriminator.getDiscriminatingValue(new CustomBean("value")));
    }

    /** ---------------------------------------------------------------
     *  Basic test for getKey – should always return the constant DEFAULT
     *  --------------------------------------------------------------- */
    @Test
    public void testGetKey_alwaysReturnsDefault() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();
        assertEquals("default", discriminator.getKey());
    }

    /** ---------------------------------------------------------------
     *  Basic LifeCycle tests – start, stop and isStarted
     *  --------------------------------------------------------------- */
    @Test
    public void testLifeCycle_startAndStopBehaviour() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Initially not started
        assertFalse("Discriminator should not be started initially", discriminator.isStarted());

        // After start() it should be started
        discriminator.start();
        assertTrue("Discriminator should be started after start()", discriminator.isStarted());

        // After stop() it should no longer be started
        discriminator.stop();
        assertFalse("Discriminator should not be started after stop()", discriminator.isStarted());
    }

    /** ---------------------------------------------------------------
     *  Edge‑case LifeCycle test – calling stop() before start()
     *  --------------------------------------------------------------- */
    @Test
    public void testLifeCycle_stopBeforeStart_doesNotThrow() {
        DefaultDiscriminator<Object> discriminator = new DefaultDiscriminator<>();

        // Calling stop() first should be safe and leave the component not started
        discriminator.stop();
        assertFalse("Discriminator should remain not started after stop() without prior start()", discriminator.isStarted());
    }

    /** ---------------------------------------------------------------
     *  Helper class used for generic‑type edge testing
     *  --------------------------------------------------------------- */
    private static class CustomBean {
        private final String value;

        CustomBean(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomBean{" + "value='" + value + '\'' + '}';
        }
    }
}
