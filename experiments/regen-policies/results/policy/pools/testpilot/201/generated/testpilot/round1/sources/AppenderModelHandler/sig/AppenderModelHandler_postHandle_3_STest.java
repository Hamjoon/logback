package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretContext;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AppenderModelHandler_postHandle_3_STest {

    /**
     * A very small {@link Appender} implementation that also implements {@link LifeCycle}
     * so we can verify that {@code postHandle} starts the appender and attaches it to a
     * parent that implements {@link AppenderAttachable}.
     */
    private static class DummyAppender implements Appender<Object>, LifeCycle {
        private String name;
        private Context context;
        private boolean started = false;

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public Context getContext() { return context; }
        @Override public void setContext(Context context) { this.context = context; }

        @Override public void start() { this.started = true; }
        @Override public void stop() { this.started = false; }
        @Override public boolean isStarted() { return started; }

        @Override public void doAppend(Object eventObject) { /* no‑op */ }

        // The following status‑related methods are not needed for the test – empty stubs are enough.
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /**
     * Minimal {@link AppenderAttachable} implementation that records the appenders
     * added to it.
     */
    private static class DummyParent implements AppenderAttachable {
        private final List<Appender<?>> attached = new ArrayList<>();

        @Override public void addAppender(Appender<?> newAppender) {
            attached.add(newAppender);
        }

        @Override public Iterator<Appender<?>> iteratorForAppenders() {
            return attached.iterator();
        }

        @Override public boolean isAttached(Appender<?> appender) {
            return attached.contains(appender);
        }

        @Override public void detachAndStopAllAppenders() {
            attached.clear();
        }

        @Override public boolean detachAppender(Appender<?> appender) {
            return attached.remove(appender);
        }

        @Override public boolean detachAppender(String name) {
            return attached.removeIf(a -> name.equals(a.getName()));
        }

        List<Appender<?>> getAttached() {
            return attached;
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. a dummy appender that will be looked‑up by name
        DummyAppender dummyAppender = new DummyAppender();
        dummyAppender.setName("myAppender");

        // 2. a dummy parent that implements AppenderAttachable
        DummyParent dummyParent = new DummyParent();

        // 3. a mock ModelInterpretationContext that returns the objects above
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mic.getObjectForName("myAppender")).thenReturn(dummyAppender);
        Mockito.when(mic.peekObject()).thenReturn(dummyParent);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // 4. an AppenderModel with the same name as the dummy appender
        AppenderModel appenderModel = new AppenderModel();
        appenderModel.setName("myAppender");

        // 5. the handler under test
        AppenderModelHandler handler = new AppenderModelHandler();

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, appenderModel);

        // ----- assert --------------------------------------------------------
        // The appender should have been attached to the parent
        assertTrue("Parent should contain the appender after postHandle",
                dummyParent.getAttached().contains(dummyAppender));

        // The appender should have been started (LifeCycle.start() called)
        assertTrue("Appender should be started", dummyAppender.isStarted());

        // The appender's context should have been set to the context from mic
        assertSame("Appender's context must be the one supplied by mic",
                mockContext, dummyAppender.getContext());
    }
}
