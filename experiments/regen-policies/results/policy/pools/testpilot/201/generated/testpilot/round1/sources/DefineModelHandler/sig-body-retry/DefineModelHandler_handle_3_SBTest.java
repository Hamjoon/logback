package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link DefineModelHandler#handle(ch.qos.logback.core.model.processor.ModelInterpretationContext, Model)}.
 */
public class DefineModelHandler_handle_3_SBTest {

    /**
     * Simple {@link PropertyDefiner} implementation used for the test.
     */
    public static class DummyDefiner implements PropertyDefiner {

        private Context context;

        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public String getPropertyValue() {
            return "dummy";
        }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the objects required by DefineModelHandler.handle
        // -----------------------------------------------------------------
        // Mock Logback Context – the handler will set this on the definer.
        Context mockContext = Mockito.mock(Context.class);

        // Mock ModelInterpretationContext – we only need getImport and pushObject.
        ch.qos.logback.core.model.processor.ModelInterpretationContext mic =
                Mockito.mock(ch.qos.logback.core.model.processor.ModelInterpretationContext.class);
        Mockito.when(mic.getImport(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock DefineModel – supplies name, class name and scope.
        DefineModel defineModel = Mockito.mock(DefineModel.class);
        Mockito.when(defineModel.getName()).thenReturn("myProp");
        Mockito.when(defineModel.getClassName()).thenReturn(DummyDefiner.class.getName());
        Mockito.when(defineModel.getScopeStr()).thenReturn("context"); // any valid scope string
        Mockito.when(defineModel.getTag()).thenReturn("define");
        Mockito.when(defineModel.getLineNumber()).thenReturn(42);

        // -----------------------------------------------------------------
        // Act – invoke the handler
        // -----------------------------------------------------------------
        // DefineModelHandler now requires a Context in its constructor.
        DefineModelHandler handler = new DefineModelHandler(mockContext);

        // Call the method under test.
        handler.handle(mic, defineModel);

        // -----------------------------------------------------------------
        // Assert – verify that a DummyDefiner instance was pushed onto the MIC
        // -----------------------------------------------------------------
        Mockito.verify(mic).pushObject(Mockito.argThat(argument ->
                argument instanceof DummyDefiner));
    }
}
