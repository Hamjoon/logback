package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

public class AppenderTracker_buildComponent_2_SBTest {

    @Test
    public void testBuildComponent() throws Exception {
        // -----------------------------------------------------------------
        // Set‑up common test fixtures
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // mock the AppenderFactory that AppenderTracker delegates to
        @SuppressWarnings("unchecked")
        AppenderFactory<Object> factory = Mockito.mock(AppenderFactory.class);

        // create the tracker under test – note the constructor expects (Context, AppenderFactory)
        @SuppressWarnings("unchecked")
        AppenderTracker<Object> tracker = new AppenderTracker<>(context, factory);

        // -----------------------------------------------------------------
        // 1️⃣  Successful creation – the factory returns a real appender
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Appender<Object> realAppender = Mockito.mock(Appender.class);
        Mockito.when(factory.buildAppender(context, "goodKey")).thenReturn(realAppender);

        Appender<Object> result1 = tracker.buildComponent("goodKey");
        assertSame(
                "When the factory returns an appender it must be returned unchanged",
                realAppender, result1);

        // -----------------------------------------------------------------
        // 2️⃣  Factory throws JoranException – an error is logged and a NOPAppender is used
        // -----------------------------------------------------------------
        Mockito.reset(factory);
        JoranException je = new JoranException("boom");
        Mockito.doThrow(je).when(factory).buildAppender(context, "badKey");

        Appender<Object> result2 = tracker.buildComponent("badKey");
        assertThat(
                "When the factory throws JoranException a NOPAppender must be returned",
                result2, instanceOf(NOPAppender.class));

        // verify that an error status containing the discriminating value was added
        boolean errorLogged = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("badKey"));
        assertTrue("An error status containing the failing key must be recorded", errorLogged);

        // -----------------------------------------------------------------
        // 3️⃣  Factory returns null – a NOPAppender is used as a fallback
        // -----------------------------------------------------------------
        Mockito.reset(factory);
        Mockito.when(factory.buildAppender(context, "nullKey")).thenReturn(null);

        Appender<Object> result3 = tracker.buildComponent("nullKey");
        assertThat(
                "When the factory returns null a NOPAppender must be returned",
                result3, instanceOf(NOPAppender.class));
    }
}
