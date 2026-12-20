package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.handler.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_STest {

    /**
     * Verify that {@code DefaultProcessor#addAnalyser(Class, Supplier)} stores the supplied
     * {@link ModelHandlerBase} supplier for the given {@link Model} class.
     *
     * The test uses reflection to inspect the private {@code analyserMap} field of
     * {@link DefaultProcessor}.  A dummy {@link Model} implementation and a dummy
     * {@link ModelHandlerBase} implementation are used so that the test does not depend on
     * any real Logback model classes.
     */
    @Test
    public void testAddAnalyser() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a processor and dummy types
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // dummy model class
        class DummyModel extends NamedComponentModel {
            private static final long serialVersionUID = 1L;
        }

        // dummy handler – concrete subclass of ModelHandlerBase
        class DummyHandler extends ModelHandlerBase {
            DummyHandler(Context ctx) {
                // ModelHandlerBase has a constructor that expects a Context
                super(ctx);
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
            public void handle(ModelInterpretationContext mic, Model model) {
                // no‑op
            }
        }

        Supplier<ModelHandlerBase> supplier = () -> new DummyHandler(mockContext);

        // -----------------------------------------------------------------
        // Act – register the analyser
        // -----------------------------------------------------------------
        processor.addAnalyser(DummyModel.class, supplier);

        // -----------------------------------------------------------------
        // Assert – the internal map contains the expected entry
        // -----------------------------------------------------------------
        // The field name used by DefaultProcessor is "analyserMap".  If the
        // implementation changes, the test will fail, which is appropriate for
        // this white‑box test.
        Field mapField = DefaultProcessor.class.getDeclaredField("analyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertThat("analyserMap should not be null", analyserMap, is(notNullValue()));
        assertThat("analyserMap should contain the DummyModel key",
                analyserMap, hasKey((Class<? extends Model>) DummyModel.class));
        assertThat("the stored supplier should be the same instance supplied",
                analyserMap.get(DummyModel.class), sameInstance(supplier));

        // Additionally, verify that the supplier really creates a handler of the expected type.
        ModelHandlerBase createdHandler = analyserMap.get(DummyModel.class).get();
        assertThat(createdHandler, instanceOf(DummyHandler.class));
        // The handler should have the same context that we passed to the processor.
        assertThat(((ContextAwareBase) createdHandler).getContext(), sameInstance(mockContext));
    }
}
