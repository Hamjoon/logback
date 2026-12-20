package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_toRegex_16_SBTest {

    @Test
    public void testToRegex() {
        // Arrange: create a FileNamePattern that contains a literal, a date token and an integer token
        Context context = new ContextBase();
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}-%i.txt", context);

        // Act: obtain the generated regular‑expression representation
        String regex = fileNamePattern.toRegex();

        // Assert: the regex should reflect the literal parts and the token expansions
        //   - date token %d{yyyy-MM-dd} → \d{4}-\d{2}-\d{2}
        //   - integer token %i          → \d+
        //   - literals are kept as‑is (the dot is not escaped by toRegex())
        assertEquals("log-\\d{4}-\\d{2}-\\d{2}-\\d+.txt", regex);
    }
}
