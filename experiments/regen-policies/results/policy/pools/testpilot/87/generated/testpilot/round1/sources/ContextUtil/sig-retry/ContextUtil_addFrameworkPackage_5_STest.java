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

        // Create an instance of ContextUtil (the method is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // Add a new package name – it should be inserted
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example.myapp");
        assertEquals("Package should be added", 1, frameworkPackages.size());
        assertTrue("List must contain the added package", frameworkPackages.contains("com.example.myapp"));

        // Adding the same package again must not create a duplicate entry
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example.myapp");
        assertEquals("Duplicate package must not be added", 1, frameworkPackages.size());

        // Adding a different package must increase the size
        contextUtil.addFrameworkPackage(frameworkPackages, "org.sample.other");
        assertEquals("Second distinct package should be added", 2, frameworkPackages.size());
        assertTrue("List must contain the second package", frameworkPackages.contains("org.sample.other"));

        // Adding a null package name must leave the list unchanged
        contextUtil.addFrameworkPackage(frameworkPackages, null);
        assertEquals("Null package name must not modify the list", 2, frameworkPackages.size());
    }
}
