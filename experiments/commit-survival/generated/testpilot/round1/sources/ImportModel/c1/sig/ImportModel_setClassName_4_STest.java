package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link ImportModel#setClassName(String)}.
 */
public class ImportModel_setClassName_4_STest {

    @Test
    public void testSetClassName() {
        // Arrange: create a fresh ImportModel instance
        ImportModel model = new ImportModel();

        // Act: set a fully‑qualified class name
        String expectedClassName = "com.example.project.MyClass";
        model.setClassName(expectedClassName);

        // Assert: the getter should return the same value that was set
        assertThat("The className property should match the value supplied to setClassName",
                model.getClassName(), Matchers.is(expectedClassName));
    }
}
