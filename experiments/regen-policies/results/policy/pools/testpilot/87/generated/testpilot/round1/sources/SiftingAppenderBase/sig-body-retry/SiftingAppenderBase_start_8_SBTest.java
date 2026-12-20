package ch.qos.logback.core.sift;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link SiftingAppenderBase#start()} method.
 */
public class SiftingAppenderBase_start_8_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- successful start ----------
        // create a concrete SiftingAppenderBase (type parameter is Object)
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                return discriminator;
            }

            @Override
            public AppenderFactory<Object> getAppenderFactory() {
                return appenderFactory;
            }

            @Override
            public boolean eventMarksEndOfLife(Object event) {
                // For the purpose of this test the life‑cycle of events is irrelevant
                return false;
            }
        };

        // set a simple context (required for status handling)
        appender.setContext(new ContextBase());

        // mock a discriminator that is already started
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);
        Mockito.when(mockDiscriminator.isStarted()).thenReturn(true);
        // inject the mock via reflection (the field is protected in the base class)
        java.lang.reflect.Field discField = SiftingAppenderBase.class.getDeclaredField("discriminator");
        discField.setAccessible(true);
        discField.set(appender, mockDiscriminator);

        // mock an appender factory (no behaviour needed for this test)
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> mockFactory = (AppenderFactory<Object>) Mockito.mock(AppenderFactory.class);
        java.lang.reflect.Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        factoryField.set(appender, mockFactory);

        // configure maxAppenderCount and timeout (use non‑default values to verify they are applied)
        appender.setMaxAppenderCount(5);
        appender.setTimeout(new Duration(2000L)); // 2 seconds

        // invoke start()
        appender.start();

        // the appender should be started and an AppenderTracker should have been created
        assertTrue("Appender should be started", appender.isStarted());
        java.lang.reflect.Field trackerField = SiftingAppenderBase.class.getDeclaredField("appenderTracker");
        trackerField.setAccessible(true);
        Object tracker = trackerField.get(appender);
        assertNotNull("AppenderTracker must be created", tracker);
        // verify that the tracker respects the configured limits
        java.lang.reflect.Method getMaxComponents = tracker.getClass().getMethod("getMaxComponents");
        int maxComponents = (Integer) getMaxComponents.invoke(tracker);
        assertEquals("maxAppenderCount should be propagated to tracker", 5, maxComponents);
        java.lang.reflect.Method getTimeout = tracker.getClass().getMethod("getTimeout");
        long timeoutMs = (Long) getTimeout.invoke(tracker);
        assertEquals("timeout should be propagated to tracker (ms)", 2000L, timeoutMs);

        // ---------- error path: missing discriminator ----------
        SiftingAppenderBase<Object> errorAppender = new SiftingAppenderBase<Object>() {
            @Override
            public Discriminator<Object> getDiscriminator() {
                return null; // simulate missing discriminator
            }

            @Override
            public AppenderFactory<Object> getAppenderFactory() {
                return mockFactory;
            }

            @Override
            public boolean eventMarksEndOfLife(Object event) {
                return false;
            }
        };
        errorAppender.setContext(new ContextBase());
        // ensure other required fields are set so that only the discriminator check fails
        java.lang.reflect.Field factoryField2 = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField2.setAccessible(true);
        factoryField2.set(errorAppender, mockFactory);
        errorAppender.start();

        // appender must not be started
        assertFalse("Appender must not start when discriminator is missing", errorAppender.isStarted());
        // an error status containing the expected message must be recorded
        assertThat("Status list should contain missing discriminator error",
                errorAppender.getStatusManager().getCopyOfStatusList(),
                hasItem(hasProperty("message", containsString("Missing discriminator"))));
    }
}
