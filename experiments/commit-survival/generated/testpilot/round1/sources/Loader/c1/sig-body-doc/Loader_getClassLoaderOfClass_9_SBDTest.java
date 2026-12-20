package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Loader_getClassLoaderOfClass_9_SBDTest {

    @Test
    public void testGetClassLoaderOfClass() {
        // 1. Class with a non‑null class loader (the test class itself)
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = Loader.getClassLoaderOfClass(Loader_getClassLoaderOfClass_9_SBDTest.class);
        assertSame("The class loader of the test class should be returned", expected, actual);

        // 2. Class loaded by the bootstrap class loader (null class loader)
        //    According to the contract, the system class loader must be returned.
        ClassLoader systemCl = ClassLoader.getSystemClassLoader();
        ClassLoader actualForBootstrap = Loader.getClassLoaderOfClass(String.class);
        assertSame("System class loader should be returned for bootstrap classes", systemCl, actualForBootstrap);
    }
}
