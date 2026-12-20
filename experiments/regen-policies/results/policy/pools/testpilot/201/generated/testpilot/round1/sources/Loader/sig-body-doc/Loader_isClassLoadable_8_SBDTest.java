package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Loader_isClassLoadable_8_SBDTest {

    @Test
    public void testIsClassLoadable() {
        // Mock a Context that returns the current class loader
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getClassLoader()).thenReturn(this.getClass().getClassLoader());

        // A class that is guaranteed to be present
        assertTrue("java.lang.String should be loadable", Loader.isClassLoadable("java.lang.String", mockContext));

        // A class that does not exist
        assertFalse("com.nonexistent.FooBarBaz should NOT be loadable",
                Loader.isClassLoadable("com.nonexistent.FooBarBaz", mockContext));
    }
}
