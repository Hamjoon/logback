package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

public class ContextUtil_addFrameworkPackage_5_SBTest {

    @Test
    public void testAddFrameworkPackage() {
        // Arrange
        ContextUtil util = new ContextUtil();
        List<String> frameworkPackages = new ArrayList<>();
        String firstPackage = "com.example";
        String secondPackage = "org.test";

        // Act: add first package
        util.addFrameworkPackage(frameworkPackages, firstPackage);

        // Assert: list contains the first package and size is 1
        assertEquals(1, frameworkPackages.size());
        assertTrue(frameworkPackages.contains(firstPackage));

        // Act: add the same package again (should not duplicate)
        util.addFrameworkPackage(frameworkPackages, firstPackage);

        // Assert: size remains 1, no duplicate added
        assertEquals(1, frameworkPackages.size());
        assertThat(frameworkPackages, Matchers.contains(firstPackage));

        // Act: add a second, distinct package
        util.addFrameworkPackage(frameworkPackages, secondPackage);

        // Assert: both packages are present, size is 2, order is not important
        assertEquals(2, frameworkPackages.size());
        assertThat(frameworkPackages, Matchers.containsInAnyOrder(firstPackage, secondPackage));
    }
}
