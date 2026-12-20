package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AppenderTracker#buildComponent(String)}.
 * The test covers the three possible execution paths:
 * <ul>
 *   <li>the factory returns a concrete appender</li>
 *   <li>the factory returns {@code null} (NOP appender is used)</li>
 *   <li>the factory throws {@link JoranException} (error is logged and NOP appender is used)</li>
 * </ul>
 */
public class AppenderTracker_buildComponent_2_SBTest {

    /**
     * Concrete subclass that exposes the protected fields of {@link AppenderTracker}
     * and provides a minimal implementation of the abstract method.
     * It also allows injection of a mocked {@link ContextAwareImpl} so that
     * error logging can be verified.
     */
    private static class TestAppenderTracker extends AppenderTracker<Object> {

        TestAppenderTracker(Context ctx,
                            AppenderTracker.AppenderFactory<Object> factory,
                            ContextAwareImpl mockAware) {
            super(ctx, factory);
            // replace the final contextAware field with the mock
            try {
                Field f = AppenderTracker.class.getDeclaredField("contextAware");
                f.setAccessible(true);
                f.set(this, mockAware);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected String getComponentKey(Appender<Object> component) {
            // The key is the appender name – sufficient for the test.
            return component.getName();
        }
    }

    @Test
    public void testBuildComponent() throws Exception {
        // Mocks needed for the tracker
        Context mockContext = Mockito.mock(Context.class);
        ContextAwareImpl mockAware = Mockito.mock(ContextAwareImpl.class);
        @SuppressWarnings("unchecked")
        AppenderTracker.AppenderFactory<Object> mockFactory =
                (AppenderTracker.AppenderFactory<Object>) Mockito.mock(AppenderTracker.AppenderFactory.class);

        // Tracker under test
        TestAppenderTracker tracker = new TestAppenderTracker(mockContext, mockFactory, mockAware);

        // -------------------------------------------------
        // 1) Factory returns a real appender
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> realAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(realAppender.getName()).thenReturn("real");
        Mockito.when(mockFactory.buildAppender(mockContext, "key1")).thenReturn(realAppender);

        Appender<Object> result1 = tracker.buildComponent("key1");
        assertSame("The returned appender should be the one produced by the factory", realAppender, result1);
        Mockito.verify(mockAware, Mockito.never()).addError(Mockito.anyString());

        // -------------------------------------------------
        // 2) Factory returns null → NOPAppender is used
        // -------------------------------------------------
        Mockito.reset(mockAware);
        Mockito.when(mockFactory.buildAppender(mockContext, "key2")).thenReturn(null);

        Appender<Object> result2 = tracker.buildComponent("key2");
        assertTrue("When the factory returns null a NOPAppender must be created", result2 instanceof NOPAppender);
        assertEquals("NOP", result2.getName());
        Mockito.verify(mockAware, Mockito.never()).addError(Mockito.anyString());

        // -------------------------------------------------
        // 3) Factory throws JoranException → error logged & NOPAppender used
        // -------------------------------------------------
        Mockito.reset(mockAware);
        Mockito.when(mockFactory.buildAppender(mockContext, "key3"))
               .thenThrow(new JoranException("simulated failure"));

        Appender<Object> result3 = tracker.buildComponent("key3");
        assertTrue("On exception a NOPAppender must be created", result3 instanceof NOPAppender);
        Mockito.verify(mockAware, Mockito.times(1))
               .addError(Mockito.contains("Error while building appender with discriminating value [key3]"));
    }
}
