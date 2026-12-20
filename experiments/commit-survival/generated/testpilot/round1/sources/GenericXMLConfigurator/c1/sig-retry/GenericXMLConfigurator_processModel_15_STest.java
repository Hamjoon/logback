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
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Test for {@link GenericXMLConfigurator#processModel(Model)}.
 */
public class GenericXMLConfigurator_processModel_15_STest {

    @Test
    public void testProcessModel_emptyModelDoesNotProduceErrorStatus() throws JoranException {
        // Arrange: an empty Model and a real Context so we can inspect the StatusManager
        Model emptyModel = new Model(); // no elements added
        ContextBase context = new ContextBase();

        // GenericXMLConfigurator is abstract – create a minimal concrete subclass
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected void addInstanceRules(RuleStore ruleStore) {
                // No rules are required for an empty model
            }
        };
        configurator.setContext(context);

        // Act: process the empty model – this should complete without throwing
        configurator.processModel(emptyModel);

        // Assert: the StatusManager must not contain any ERROR level status entries
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        boolean hasError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR);
        assertFalse("Expected no ERROR status after processing an empty model", hasError);
    }
}
