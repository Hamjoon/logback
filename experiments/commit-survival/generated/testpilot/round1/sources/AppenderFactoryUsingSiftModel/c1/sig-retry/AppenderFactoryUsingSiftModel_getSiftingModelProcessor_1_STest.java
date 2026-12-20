package ch.qos.logback.core.sift;

import ch.qos.logback.core.joran.spi.Model;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftingModelProcessor_1_STest {

    @Test
    public void testGetSiftingModelProcessor() {
        // Arrange: create a factory instance. The constructor of
        // AppenderFactoryUsingSiftModel requires a ModelInterpretationContext,
        // a Model and a name. For the purpose of this unit test we can safely
        // pass nulls for the first two arguments because the method under test
        // (getSiftingModelProcessor) only needs the XML fragment that we supply.
        AppenderFactoryUsingSiftModel<?> factory =
                new AppenderFactoryUsingSiftModel<>(null, null, "testFactory");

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
        Object processor = factory.getSiftingModelProcessor(modelXml);

        // Assert: the processor should be non‑null.
        assertNotNull("The SiftProcessor should not be null for a valid model XML", processor);

        // Additionally, verify that the returned object's class name indicates it is a
        // SiftProcessor implementation (the inner class is package‑private, so we
        // cannot reference it directly in the test).
        assertTrue("Returned object should be a SiftProcessor implementation",
                processor.getClass().getSimpleName().contains("SiftProcessor"));
    }
}
