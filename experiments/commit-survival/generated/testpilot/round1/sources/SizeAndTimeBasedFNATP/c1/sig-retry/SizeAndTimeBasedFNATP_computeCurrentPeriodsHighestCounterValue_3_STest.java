package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link SizeAndTimeBasedFNATP#computeCurrentPeriodsHighestCounterValue(String)}.
 *
 * <p>The original test failed to compile because {@code SizeAndTimeBasedFNATP}
 * does not expose a {@code setFileNamePattern(FileNamePattern)} method and the
 * {@code computeCurrentPeriodsHighestCounterValue} method is {@code protected}.
 * The test now:
 *
 * <ul>
 *   <li>uses the public {@code setFileNamePattern(String)} overload,</li>
 *   <li>invokes the protected method via reflection,</li>
 *   <li>and safely cleans up the temporary directory.</li>
 * </ul>
 */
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
            // The pattern must contain the %i token that represents the index.
            String pattern = tempDir.toAbsolutePath().toString()
                    + File.separator + "test.log.%i";
            // Use the public String‑based setter (the FileNamePattern overload is not public)
            fnatp.setFileNamePattern(pattern);
            fnatp.start();

            // ----- invoke the protected method under test via reflection -----
            // stemRegex is the part of the file name before the counter
            String stemRegex = tempDir.toAbsolutePath().toString()
                    + File.separator + "test.log";

            Method computeMethod = SizeAndTimeBasedFNATP.class
                    .getDeclaredMethod("computeCurrentPeriodsHighestCounterValue", String.class);
            computeMethod.setAccessible(true);
            computeMethod.invoke(fnatp, stemRegex);

            // ----- verify that the highest counter (3) was detected -----
            Field field = SizeAndTimeBasedFNATP.class
                    .getDeclaredField("currentPeriodsHighestCounterValue");
            field.setAccessible(true);
            int highest = (int) field.get(fnatp);
            assertEquals("The highest counter value should be 3", 3, highest);
        } finally {
            // clean up temporary files and directory
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
