package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link StatusListenerAction}.
 */
public class StatusListenerAction_buildCurrentModel_2_STest {

    /**
     * Simple {@link StatusListener} implementation used for the test.
     */
    public static class DummyStatusListener implements StatusListener {
        @Override public void addStatusEvent(ch.qos.logback.core.status.StatusEvent event) { }
        @Override public void setContext(ch.qos.logback.core.Context context) { }
        @Override public ch.qos.logback.core.Context getContext() { return null; }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return false; }
    }

    /**
     * Sub‑class that exposes the protected {@code buildCurrentModel} method as public.
     */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("class")).thenReturn(DummyStatusListener.class.getName());

        // Act
        Model model = action.invokeBuildCurrentModel(ctx, "anyName", attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be a StatusListenerModel", model instanceof StatusListenerModel);
        StatusListenerModel slModel = (StatusListenerModel) model;
        assertNotNull("StatusListener inside the model should not be null", slModel.getStatusListener());
        assertThat(slModel.getStatusListener(), instanceOf(DummyStatusListener.class));
    }
}
