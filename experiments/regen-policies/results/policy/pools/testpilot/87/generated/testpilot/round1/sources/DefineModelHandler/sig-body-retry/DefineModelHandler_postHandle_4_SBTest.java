package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code postHandle} method of {@link DefineModelHandler}.
 */
public class DefineModelHandler_postHandle_4_SBTest {

    /**
     * A thin concrete subclass that records calls to {@code addInfo} and {@code addWarn}
     * so that we can assert on the logged messages.
     */
    private static class TestDefineModelHandler extends DefineModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();

        public TestDefineModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }
    }

    @Test
    public void testPostHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Mock a PropertyDefiner that also implements LifeCycle
        PropertyDefiner definer = mock(PropertyDefiner.class,
                withSettings().extraInterfaces(LifeCycle.class));
        LifeCycle lifeCycle = (LifeCycle) definer;

        // The definer will return a non‑null property value
        when(definer.getPropertyValue()).thenReturn("theValue");
        // start() should be called – we just verify the interaction later
        doNothing().when(lifeCycle).start();

        // Mock the interpretation context – it must return the definer on peek
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(definer);
        // popObject does nothing (just verify it is called)
        doNothing().when(mic).popObject();

        // Mock a Model – its content is irrelevant for this test
        Model model = mock(Model.class);

        // Mock a Context required by DefineModelHandler's constructor
        Context context = mock(Context.class);

        // Prepare the handler with the required state
        TestDefineModelHandler handler = new TestDefineModelHandler(context);
        handler.inError = false;                     // field from DefineModelHandler
        handler.definer = definer;                   // field from DefineModelHandler
        handler.propertyName = "myProp";             // field from DefineModelHandler
        handler.scope = ActionUtil.Scope.CONTEXT;    // field from DefineModelHandler

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        // Intercept the static call to ActionUtil.setProperty
        try (MockedStatic<ActionUtil> mockedActionUtil = Mockito.mockStatic(ActionUtil.class)) {
            handler.postHandle(mic, model);

            // -----------------------------------------------------------------
            // Assert
            // -----------------------------------------------------------------
            // 1. The definer should have been started
            verify(lifeCycle, times(1)).start();

            // 2. The object should have been popped from the stack
            verify(mic, times(1)).popObject();

            // 3. ActionUtil.setProperty must have been invoked with the correct arguments
            mockedActionUtil.verify(() ->
                    ActionUtil.setProperty(mic, "myProp", "theValue", ActionUtil.Scope.CONTEXT),
                    times(1));

            // 4. No warnings should have been recorded
            assertTrue("No warnings expected", handler.warns.isEmpty());

            // 5. An info message describing the property setting must have been logged
            assertEquals(1, handler.infos.size());
            String infoMsg = handler.infos.get(0);
            assertTrue(infoMsg.contains("Setting property myProp=theValue"));
            assertTrue(infoMsg.contains("in scope CONTEXT"));
        }
    }
}
