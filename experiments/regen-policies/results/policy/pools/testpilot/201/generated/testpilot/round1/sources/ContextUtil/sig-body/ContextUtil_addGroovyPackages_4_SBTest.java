package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ContextUtil_addGroovyPackages_4_SBTest {

    @Test
    public void testAddGroovyPackages() throws Exception {
        // Arrange: create a fresh ContextUtil and an empty list
        ContextUtil util = new ContextUtil();
        List<String> packages = new ArrayList<>();

        // Act: invoke the method under test
        util.addGroovyPackages(packages);

        // Assert: the list must contain the Groovy runtime package constant
        // The constant is defined inside ContextUtil as GROOVY_RUNTIME_PACKAGE.
        Field constField = ContextUtil.class.getDeclaredField("GROOVY_RUNTIME_PACKAGE");
        constField.setAccessible(true);
        String expectedPackage = (String) constField.get(null); // static field, instance = null

        assertEquals("Exactly one package should have been added", 1, packages.size());
        assertTrue("The added package should be the Groovy runtime package",
                packages.contains(expectedPackage));
    }
}
