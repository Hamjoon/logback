package ch.qos.logback.core.util;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextUtil_addFrameworkPackage_5_SBTest {

    @Test
    public void testAddFrameworkPackage() {
        // Prepare a mutable list to hold framework packages
        List<String> frameworkPackages = new ArrayList<>();

        // Create an instance of ContextUtil (the method under test is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // First addition: the package should be added
        String pkg = "com.example.myapp";
        contextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("Package should be added once", 1, frameworkPackages.size());
        assertTrue("List should contain the added package", frameworkPackages.contains(pkg));

        // Second addition with the same package: list size must remain unchanged (no duplicate)
        contextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("Duplicate package must not be added", 1, frameworkPackages.size());

        // Adding a different package should increase the size
        String anotherPkg = "org.another.pkg";
        contextUtil.addFrameworkPackage(frameworkPackages, anotherPkg);
        assertEquals("Second distinct package should be added", 2, frameworkPackages.size());
        assertTrue("List should contain the second package", frameworkPackages.contains(anotherPkg));
    }
}
