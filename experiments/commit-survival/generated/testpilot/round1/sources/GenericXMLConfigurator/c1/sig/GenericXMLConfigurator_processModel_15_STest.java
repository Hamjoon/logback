package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link GenericXMLConfigurator#processModel(Model)}.
 */
public class GenericXMLConfigurator_processModel_15_STest {

    @Test
    public void testProcessModel_emptyModelDoesNotProduceErrorStatus() throws JoranException {
        // Arrange: an empty Model and a real Context so we can inspect the StatusManager
        Model emptyModel = new Model(); // no elements added
        ContextBase context = new ContextBase();

        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        configurator.setContext(context);

        // Act: process the empty model – this should complete without throwing
        configurator.processModel(emptyModel);

        // Assert: the StatusManager must not contain any ERROR level status entries
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        // INFO (0) < WARN (1) < ERROR (2); we expect the highest level to be less than ERROR
        assertTrue("Expected no ERROR status after processing an empty model",
                highestLevel < Status.ERROR);
    }
}
