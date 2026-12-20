package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Minimal {@link Context} implementation used only for the purpose of unit testing.
 */
class TestContext implements Context {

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
        return "test-context";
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
    public ReentrantLock getConfigurationLock() {
        return new ReentrantLock();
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
    public void register(ch.qos.logback.core.spi.LifeCycle component) {
        // no‑op
    }

    @Override
    public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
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
 * Unit tests for {@link ElseModelHandler}.
 */
public class ElseModelHandlerTest {

    private final Context testContext = new TestContext();

    @Test
    public void testMakeInstance() {
        ModelInterpretationContext mic = new ModelInterpretationContext(testContext);
        ModelHandlerBase handler = ElseModelHandler.makeInstance(testContext, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        ElseModelHandler handler = new ElseModelHandler(testContext);
        assertEquals(ElseModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(testContext);
        Model nonIfParent = new Model(); // generic model, not an IfModel
        mic.pushModel(nonIfParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(testContext);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        assertTrue("ElseModel should be marked as skipped when parent is not an IfModel",
                elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateNotElse() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(testContext);
        IfModel ifParent = new IfModel();
        ifParent.setBranchState(BranchState.IF_BRANCH); // not ELSE_BRANCH
        mic.pushModel(ifParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(testContext);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        assertTrue("ElseModel should be deep‑marked as skipped when parent IfModel is not in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsElse() throws ModelHandlerException {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(testContext);
        IfModel ifParent = new IfModel();
        ifParent.setBranchState(BranchState.ELSE_BRANCH); // correct branch
        mic.pushModel(ifParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(testContext);

        // Act
        handler.handle(mic, elseModel);

        // Assert
        assertFalse("ElseModel should NOT be marked as skipped when parent IfModel is in ELSE_BRANCH",
                elseModel.isSkipped());
    }
}
