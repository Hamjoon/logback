package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Loader#isClassLoadable(String, Context)}.
 */
public class Loader_isClassLoadable_8_STest {

    @Test
    public void testIsClassLoadable() {
        // 1. A class that is always present – should be loadable even without a Context.
        assertTrue("java.lang.String must be loadable", Loader.isClassLoadable("java.lang.String", null));

        // 2. A class that does not exist – should return false.
        assertFalse("Non‑existent class must not be loadable", Loader.isClassLoadable("com.example.DoesNotExist", null));

        // 3. Use a mock Context that supplies the current class loader.
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(this.getClass().getClassLoader());

        // 3a. A class that is loadable with the supplied class loader.
        assertTrue("java.util.ArrayList must be loadable via mock Context", Loader.isClassLoadable("java.util.ArrayList", mockContext));

        // 3b. A class that is still not loadable even with the supplied class loader.
        assertFalse("com.fake.MissingClass must not be loadable via mock Context", Loader.isClassLoadable("com.fake.MissingClass", mockContext));
    }
}
