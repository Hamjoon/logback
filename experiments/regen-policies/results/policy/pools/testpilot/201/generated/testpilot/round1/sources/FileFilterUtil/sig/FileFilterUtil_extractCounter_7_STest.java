package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

public class FileFilterUtil_extractCounter_7_STest {

    @Test
    public void testExtractCounter() {
        // A filename that contains a numeric counter after the stem pattern
        File fileWithCounter = new File("mylog-2021-01-01-001.txt");
        // The stem regex matches everything up to the counter (the trailing dash is part of the stem)
        String stemRegex = "mylog-\\d{4}-\\d{2}-\\d{2}-";

        int counter = FileFilterUtil.extractCounter(fileWithCounter, stemRegex);
        // The captured counter "001" should be parsed as integer 1
        assertEquals("Counter should be extracted and parsed correctly", 1, counter);

        // A filename that does NOT match the stem pattern – should yield -1
        File fileWithoutCounter = new File("mylog.txt");
        int noCounter = FileFilterUtil.extractCounter(fileWithoutCounter, stemRegex);
        assertEquals("Non‑matching filename should return -1", -1, noCounter);
    }
}
