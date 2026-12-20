package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.rolling.helper.RenameUtil
// public String toString()
public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a RenameUtil with known source and target patterns
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.setSourcePattern("log-%i.txt");
        renameUtil.setTargetPattern("log-%i.txt.gz");

        // Act: obtain its string representation
        String result = renameUtil.toString();

        // Assert: the result is non‑null and contains the class name and both patterns
        assertNotNull("toString() should not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("RenameUtil"),
                Matchers.containsString("log-%i.txt"),
                Matchers.containsString("log-%i.txt.gz")
        ));
    }
}
