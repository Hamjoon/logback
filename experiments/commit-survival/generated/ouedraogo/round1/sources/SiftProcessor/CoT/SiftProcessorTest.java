package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SiftProcessor}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor behaviour</li>
 *   <li>Package‑private accessor {@code getModelInterpretationContext()}</li>
 *   <li>Edge cases such as {@code null} arguments</li>
 * </ul>
 *
 * Only API elements that appear in the supplied source code or in the
 * dependency signatures are used.  A minimal {@link Context} implementation
 * is provided as an anonymous class – this satisfies the “no external
 * implementations” rule without resorting to mocking frameworks.
 */
public class SiftProcessorTest {

    /** Minimal {@link Context} implementation used in the tests. */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Helper method that creates a {@link ModelInterpretationContext}
     * backed by a {@link DummyContext}.
     */
    private ModelInterpretationContext createMic(Context ctx) {
        // The constructor ModelInterpretationContext(Context) is public.
        return new ModelInterpretationContext(ctx);
    }

    /** --------------------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConstructorInitialisesContextAndMic() {
        // Arrange
        DummyContext dummyContext = new DummyContext();
        ModelInterpretationContext mic = createMic(dummyContext);

        // Act
        SiftProcessor<Object> processor = new SiftProcessor<>(dummyContext, mic);

        // Assert – the ContextAwareBase part should expose the original context
        assertSame("Processor should expose the Context supplied to the constructor",
                dummyContext, processor.getContext());

        // Assert – the package‑private accessor must return the same MIC instance
        assertSame("getModelInterpretationContext() must return the MIC passed to the constructor",
                mic, processor.getModelInterpretationContext());
    }

    @Test
    public void testGetModelInterpretationContextReturnsExactInstance() {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = createMic(ctx);
        SiftProcessor<String> processor = new SiftProcessor<>(ctx, mic);

        // Direct call to the package‑private method (test class is in the same package)
        ModelInterpretationContext returned = processor.getModelInterpretationContext();

        assertSame("Returned ModelInterpretationContext must be identical to the one supplied",
                mic, returned);
    }

    /** --------------------------------------------------------------------
     *  EDGE‑CASE & EXCEPTION TESTS
     *  --------------------------------------------------------------------
     */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullMicThrowsNPE() {
        DummyContext ctx = new DummyContext();
        // mic is null – the constructor dereferences mic.getContext() → NPE
        new SiftProcessor<>(ctx, null);
    }

    @Test
    public void testConstructorWithMicHavingNullContext() {
        // Mic created with a null Context (allowed by the signature)
        ModelInterpretationContext micWithNullContext = new ModelInterpretationContext((Context) null);

        // The outer Context argument can also be null – it is not used by the constructor
        SiftProcessor<Object> processor = new SiftProcessor<>(null, micWithNullContext);

        // The underlying ContextAwareBase should now hold a null context
        assertNull("Processor.getContext() should be null when MIC's context is null",
                processor.getContext());

        // The MIC accessor must still return the original instance
        assertSame("Processor must still return the MIC instance even if its context is null",
                micWithNullContext, processor.getModelInterpretationContext());
    }

    /** --------------------------------------------------------------------
     *  REGRESSION TEST – VERIFY INHERITED BEHAVIOUR
     *  --------------------------------------------------------------------
     *
     *  Although SiftProcessor does not introduce new public behaviour,
     *  it inherits {@link DefaultProcessor} which in turn extends
     *  {@link ch.qos.logback.core.spi.ContextAwareBase}.  The following
     *  test confirms that the inherited {@code addInfo(String)} method
     *  works without throwing.
     */

    @Test
    public void testInheritedContextAwareBaseMethodsDoNotThrow() {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = createMic(ctx);
        SiftProcessor<Object> processor = new SiftProcessor<>(ctx, mic);

        // The methods are void; the test simply ensures they execute.
        processor.addInfo("info message");
        processor.addWarn("warning message");
        processor.addError("error message");
    }
}
