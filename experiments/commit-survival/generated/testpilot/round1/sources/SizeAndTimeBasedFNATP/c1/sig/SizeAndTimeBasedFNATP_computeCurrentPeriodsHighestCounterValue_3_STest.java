package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_STest {

    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws Exception {
        // ----- create a temporary directory and a few files that match the pattern -----
        Path tempDir = Files.createTempDirectory("logback-test-");
        try {
            // files: test.log.0 , test.log.1 , test.log.3
            Files.createFile(tempDir.resolve("test.log.0"));
            Files.createFile(tempDir.resolve("test.log.1"));
            Files.createFile(tempDir.resolve("test.log.3"));

            // ----- configure SizeAndTimeBasedFNATP -----
            SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
            fnatp.setContext(new ContextBase());

            // pattern without date placeholder – we only care about the counter part
            String pattern = tempDir.toAbsolutePath().toString() + File.separator + "test.log.%i";
            FileNamePattern fileNamePattern = new FileNamePattern(pattern, fnatp.getContext());
            fnatp.setFileNamePattern(fileNamePattern);
            fnatp.start();

            // ----- invoke the method under test -----
            // stemRegex is the part of the file name before the counter
            String stemRegex = tempDir.toAbsolutePath().toString() + File.separator + "test.log";
            fnatp.computeCurrentPeriodsHighestCounterValue(stemRegex);

            // ----- verify that the highest counter (3) was detected -----
            Field field = SizeAndTimeBasedFNATP.class.getDeclaredField("currentPeriodsHighestCounterValue");
            field.setAccessible(true);
            int highest = (int) field.get(fnatp);
            assertEquals("The highest counter value should be 3", 3, highest);
        } finally {
            // clean up temporary files
            for (File f : tempDir.toFile().listFiles()) {
                f.delete();
            }
            tempDir.toFile().delete();
        }
    }
}
