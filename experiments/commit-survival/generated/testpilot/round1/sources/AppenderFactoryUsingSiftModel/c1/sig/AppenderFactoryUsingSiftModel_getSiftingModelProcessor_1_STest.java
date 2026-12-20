package ch.qos.logback.core.sift;

import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel;
import ch.qos.logback.core.sift.AppenderFactoryUsingSiftModel.SiftProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() {
        // Arrange: create a factory instance and a minimal valid sift model XML fragment.
        AppenderFactoryUsingSiftModel factory = new AppenderFactoryUsingSiftModel();

        // A very small appender definition that Logback can parse.
        // The class name used here (ConsoleAppender) is part of Logback core and therefore
        // available on the test classpath.
        String modelXml = ""
                + "<appender name=\"TEST\" class=\"ch.qos.logback.core.ConsoleAppender\">"
                + "  <encoder>"
                + "    <pattern>%msg%n</pattern>"
                + "  </encoder>"
                + "</appender>";

        // Act: invoke the method under test.
        SiftProcessor<?> processor = factory.getSiftingModelProcessor(modelXml);

        // Assert: the processor should be non‑null and of the expected inner type.
        assertNotNull("The SiftProcessor should not be null for a valid model XML", processor);
        assertTrue("The returned object should be an instance of AppenderFactoryUsingSiftModel.SiftProcessor",
                processor instanceof AppenderFactoryUsingSiftModel.SiftProcessor);
    }
}
