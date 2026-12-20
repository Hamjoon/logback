package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class ContextUtil_addFrameworkPackage_5_SBTest {

    @Test
    public void testAddFrameworkPackage() {
        // Create an instance of ContextUtil because addFrameworkPackage is an instance method
        ContextUtil contextUtil = new ContextUtil();

        // Prepare a mutable list to act as the framework packages collection
        List<String> frameworkPackages = new ArrayList<>();

        // First addition: the list is empty, so the package should be added
        String pkg = "com.example.myapp";
        contextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("Package should be added when not present", 1, frameworkPackages.size());
        assertTrue("List should contain the added package", frameworkPackages.contains(pkg));

        // Second addition with the same package: the method must not add a duplicate
        contextUtil.addFrameworkPackage(frameworkPackages, pkg);
        assertEquals("Duplicate package must not be added", 1, frameworkPackages.size());

        // Adding a different package should increase the size
        String anotherPkg = "org.sample";
        contextUtil.addFrameworkPackage(frameworkPackages, anotherPkg);
        assertEquals("A new distinct package should be added", 2, frameworkPackages.size());
        assertTrue("List should contain the second package", frameworkPackages.contains(anotherPkg));
    }
}
