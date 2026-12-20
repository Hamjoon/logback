package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ContextUtil_addGroovyPackages_4_SBTest {

    @Test
    public void testAddGroovyPackages() throws Exception {
        // Prepare an empty list that will receive the Groovy package name
        List<String> frameworkPackages = new ArrayList<>();

        // Create an instance of ContextUtil (the method is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // Invoke the method under test
        contextUtil.addGroovyPackages(frameworkPackages);

        // Retrieve the expected constant value via reflection (it may be package‑private)
        Field groovyPkgField = ContextUtil.class.getDeclaredField("GROOVY_RUNTIME_PACKAGE");
        groovyPkgField.setAccessible(true);
        String expectedPackage = (String) groovyPkgField.get(null);

        // Verify that exactly one element was added and that it matches the expected constant
        assertEquals("Exactly one package should be added", 1, frameworkPackages.size());
        assertTrue("The added package should be the Groovy runtime package",
                frameworkPackages.contains(expectedPackage));
    }
}
