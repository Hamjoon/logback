package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_findDefaultComponentType_4_STest {

    @Test
    public void testFindDefaultComponentType() {
        // Use the singleton instance – the static initializer registers the defaults there.
        DefaultNestedComponentRegistry registry = DefaultNestedComponentRegistry.getInstance();

        // 1. Known default: ConsoleAppender → "encoder" should resolve to LayoutWrappingEncoder
        Class<?> encoderType = registry.findDefaultComponentType(ConsoleAppender.class, "encoder");
        assertEquals(
                "The default component type for ConsoleAppender's 'encoder' property is incorrect.",
                LayoutWrappingEncoder.class,
                encoderType);

        // 2. Inheritance check: ConsoleAppender extends OutputStreamAppender → AppenderBase,
        //    the default is registered for AppenderBase, so the lookup must walk the class hierarchy.
        //    The same assertion above already covers this, but we repeat it with the host class
        //    being the superclass to make the intent explicit.
        Class<?> encoderTypeViaSuperclass = registry.findDefaultComponentType(
                ConsoleAppender.class.getSuperclass(), // OutputStreamAppender
                "encoder");
        assertEquals(
                "The default component type should be found via superclass lookup.",
                LayoutWrappingEncoder.class,
                encoderTypeViaSuperclass);

        // 3. Unknown property: should return null rather than throwing an exception.
        Class<?> unknown = registry.findDefaultComponentType(ConsoleAppender.class, "nonexistentProperty");
        assertNull("A non‑registered property should yield a null result.", unknown);
    }
}
