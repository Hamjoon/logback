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

        // First addition – the list should contain the new package
        String pkg = "com.example.myframework";
        ContextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("List should contain exactly one element after first addition", 1, frameworkPackages.size());
        assertTrue("List should contain the added package", frameworkPackages.contains(pkg));

        // Adding the same package again – the list size must stay unchanged (no duplicates)
        ContextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("List size should remain unchanged when adding a duplicate package", 1, frameworkPackages.size());

        // Adding a different package – the list should grow
        String anotherPkg = "org.another.framework";
        ContextUtil.addFrameworkPackage(frameworkPackages, anotherPkg);
        assertEquals("List should contain two distinct packages after adding a new one", 2, frameworkPackages.size());
        assertTrue("List should contain the second added package", frameworkPackages.contains(anotherPkg));
    }
}
