package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#getFile()}.
 */
public class PropertyModel_getFile_7_STest {

    @Test
    public void testGetFile() {
        // Create a fresh instance – the file attribute should be null by default.
        PropertyModel model = new PropertyModel();
        assertThat("Default file should be null", model.getFile(), Matchers.nullValue());

        // Set a file value and verify that the getter returns the same value.
        String expectedFile = "config/logback.xml";
        model.setFile(expectedFile);
        assertThat("Getter should return the value set via setFile()", model.getFile(),
                Matchers.equalTo(expectedFile));

        // Change the file value to another string and verify again.
        String anotherFile = "/etc/logback-test.xml";
        model.setFile(anotherFile);
        assertThat("Getter should reflect the most recent setFile() call", model.getFile(),
                Matchers.equalTo(anotherFile));
    }
}
