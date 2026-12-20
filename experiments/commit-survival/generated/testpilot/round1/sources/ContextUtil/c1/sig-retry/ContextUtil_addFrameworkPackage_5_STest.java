package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class ContextUtil_addFrameworkPackage_5_STest {

    @Test
    public void testAddFrameworkPackage() {
        // Prepare an empty list to hold framework packages
        List<String> frameworkPackages = new ArrayList<>();

        // Create an instance of ContextUtil (the method under test is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // First addition – the list should contain the new package exactly once
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertEquals("List should contain exactly one element after first addition", 1, frameworkPackages.size());
        assertTrue("List should contain the added package", frameworkPackages.contains("com.example"));

        // Adding the same package again – the list must not grow (no duplicates)
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertEquals("List should still contain exactly one element after duplicate addition", 1, frameworkPackages.size());

        // Adding a different package – the list should now contain two distinct entries
        contextUtil.addFrameworkPackage(frameworkPackages, "org.sample");
        assertEquals("List should contain two elements after adding a different package", 2, frameworkPackages.size());
        assertTrue("List should contain the second added package", frameworkPackages.contains("org.sample"));

        // Adding a null package name – the list must remain unchanged
        contextUtil.addFrameworkPackage(frameworkPackages, null);
        assertEquals("List should remain unchanged when null is passed", 2, frameworkPackages.size());
    }
}
