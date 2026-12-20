package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#isClassLoadable(String, Context)}.
 */
public class Loader_isClassLoadable_8_SDTest {

    @Test
    public void testIsClassLoadable() {
        // -----------------------------------------------------------------
        // Positive case – a class that is definitely on the boot class path.
        // -----------------------------------------------------------------
        assertTrue("java.lang.String should be loadable",
                Loader.isClassLoadable("java.lang.String", null));

        // -----------------------------------------------------------------
        // Negative case – a class that does not exist.
        // -----------------------------------------------------------------
        assertFalse("non.existent.Foo should not be loadable",
                Loader.isClassLoadable("non.existent.Foo", null));

        // -----------------------------------------------------------------
        // Context‑provided ClassLoader that deliberately fails to load a
        // known class. This verifies that the method really uses the
        // ClassLoader obtained from the Context.
        // -----------------------------------------------------------------
        ClassLoader failingLoader = Mockito.mock(ClassLoader.class);
        // Configure the mock to throw ClassNotFoundException for ArrayList.
        try {
            Mockito.when(failingLoader.loadClass("java.util.ArrayList"))
                   .thenThrow(new ClassNotFoundException());
        } catch (ClassNotFoundException ignored) {
            // Mockito's when() does not actually throw; the catch is only to satisfy the compiler.
        }

        // Use a concrete Context implementation that exposes setClassLoader().
        ContextBase mockContext = new ContextBase();
        mockContext.setClassLoader(failingLoader);

        assertFalse("ArrayList should not be loadable with the failing class loader",
                Loader.isClassLoadable("java.util.ArrayList", mockContext));
    }
}
