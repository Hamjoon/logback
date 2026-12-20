package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link GenericXMLConfigurator#doConfigure(String)} method.
 */
public class GenericXMLConfigurator_doConfigure_3_SBTest {

    @Test
    public void testDoConfigure() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal, well‑formed Logback XML configuration file.
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("logback-test", ".xml");
        Files.write(tempFile,
                "<configuration></configuration>".getBytes(StandardCharsets.UTF_8));

        // -----------------------------------------------------------------
        // 2. Prepare a Logback context and the configurator.
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // GenericXMLConfigurator is abstract; use a concrete subclass.
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        configurator.doConfigure(tempFile.toAbsolutePath().toString());

        // -----------------------------------------------------------------
        // 4. Verify that no error status was recorded.
        // -----------------------------------------------------------------
        // In newer Logback versions the utility works on a StatusManager.
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        // The highest level should be INFO (i.e. no WARN/ERROR).
        assertThat(highestLevel, is(Status.INFO));

        // -----------------------------------------------------------------
        // 5. Verify that the configurator built a model (internal state).
        //    The 'model' field is package‑private; we access it via reflection.
        // -----------------------------------------------------------------
        Field modelField = GenericXMLConfigurator.class.getDeclaredField("model");
        modelField.setAccessible(true);
        Object model = modelField.get(configurator);
        assertNotNull("Model should have been created after successful configuration", model);

        // -----------------------------------------------------------------
        // 6. Clean up the temporary file.
        // -----------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}
