package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class AppenderRefDependencyAnalyserTest {

    /**
     * Minimal {@link Context} implementation that satisfies the contract required by
     * {@link ModelInterpretationContext}. All methods either return harmless defaults
     * or do nothing – the tests only need a non‑null {@code Context} instance.
     */
    private static class DummyContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that creates a fresh {@link ModelInterpretationContext} backed by a {@link DummyContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new DummyContext());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = newMic();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mic.getContext());

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("myAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        assertEquals("Exactly one dependency definition must be recorded", 1, mic.getDependencyDefinitions().size());

        DependencyDefinition dd = mic.getDependencyDefinitions().get(0);
        // the dependant (the model that depends on the appender) must be the appenderRef itself
        assertSame("When the model stack is empty the dependant should be the AppenderRefModel itself",
                appenderRef, dd.getDependent());
        // the dependee name must be the (already substituted) ref value
        assertEquals("Dependee name must match the ref attribute",
                "myAppender", dd.getDependeeName());
    }

    @Test
    public void testHandleWhenModelStackIsNotEmpty() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = newMic();
        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mic.getContext());

        // Parent model that will sit on the stack
        Model parent = new Model();
        mic.pushModel(parent);

        AppenderRefModel appenderRef = new AppenderRefModel();
        appenderRef.setRef("parentAppender");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        assertEquals(1, mic.getDependencyDefinitions().size());

        DependencyDefinition dd = mic.getDependencyDefinitions().get(0);
        // Now the dependant must be the model that was on the stack (parent)
        assertSame("When the model stack is not empty the dependant should be the top model on the stack",
                parent, dd.getDependent());
        assertEquals("Dependee name must be the value of the ref attribute",
                "parentAppender", dd.getDependeeName());
    }

    @Test
    public void testHandlePerformsPropertySubstitution() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = newMic();
        // Register a substitution property "${APP}" -> "substitutedAppender"
        mic.addSubstitutionProperty("APP", "substitutedAppender");

        AppenderRefDependencyAnalyser analyser = new AppenderRefDependencyAnalyser(mic.getContext());

        AppenderRefModel appenderRef = new AppenderRefModel();
        // Use the placeholder syntax that ModelInterpretationContext.subst expects
        appenderRef.setRef("${APP}");

        // Act
        analyser.handle(mic, appenderRef);

        // Assert
        assertEquals(1, mic.getDependencyDefinitions().size());

        DependencyDefinition dd = mic.getDependencyDefinitions().get(0);
        // The dependant is the appenderRef itself because the stack is empty
        assertSame(appenderRef, dd.getDependent());
        // The ref must have been substituted
        assertEquals("substitutedAppender", dd.getDependeeName());
    }
}
