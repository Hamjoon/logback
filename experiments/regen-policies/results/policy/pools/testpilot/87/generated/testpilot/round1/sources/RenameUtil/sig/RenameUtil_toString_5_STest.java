package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RenameUtil;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() {
        // Arrange: create a RenameUtil instance and configure its fields
        RenameUtil renameUtil = new RenameUtil();
        renameUtil.setSourceFileName("source.log");
        renameUtil.setTargetFileName("target.log");
        renameUtil.setRenamePattern("log.%i.txt");

        // Act: obtain the string representation
        String result = renameUtil.toString();

        // Assert: the result should contain the class name and the configured values
        assertThat(result, allOf(
                startsWith("RenameUtil["),
                containsString("sourceFileName=source.log"),
                containsString("targetFileName=target.log"),
                containsString("renamePattern=log.%i.txt"),
                endsWith("]")
        ));
    }
}
