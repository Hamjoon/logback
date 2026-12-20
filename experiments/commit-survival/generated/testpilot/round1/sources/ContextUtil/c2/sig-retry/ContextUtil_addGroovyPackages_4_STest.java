package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextUtil_addGroovyPackages_4_STest {

    @Test
    public void testAddGroovyPackages() {
        // Prepare a list that already contains a non‑groovy entry.
        List<String> frameworkPackages = new ArrayList<>();
        frameworkPackages.add("my.custom.package");

        int sizeBefore = frameworkPackages.size();

        // Invoke the method under test using an instance of ContextUtil.
        ContextUtil contextUtil = new ContextUtil();
        contextUtil.addGroovyPackages(frameworkPackages);

        // The original entry must still be present.
        assertTrue("Original package must remain in the list",
                frameworkPackages.contains("my.custom.package"));

        // The list size must be at least the original size (method never removes entries).
        assertTrue("List size should not shrink", frameworkPackages.size() >= sizeBefore);

        // Any new entries added by the method must start with "groovy".
        for (String pkg : frameworkPackages) {
            if (!"my.custom.package".equals(pkg)) {
                assertTrue("Added package should start with 'groovy': " + pkg,
                        pkg.startsWith("groovy"));
            }
        }
    }
}
