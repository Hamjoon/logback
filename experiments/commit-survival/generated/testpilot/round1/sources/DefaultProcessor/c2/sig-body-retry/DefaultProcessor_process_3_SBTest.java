package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Tests the {@link DefaultProcessor#process(Model)} method.
 */
public class DefaultProcessor_process_3_SBTest {

    @Test
    public void testProcess() {
        // -----------------------------------------------------------------
        // 1) Verify behaviour when the supplied model is {@code null}
        // -----------------------------------------------------------------
        List<String> callsNull = new ArrayList<>();

        // required constructor arguments
        Context ctxNull = Mockito.mock(Context.class);
        ModelInterpretationContext micNull = Mockito.mock(ModelInterpretationContext.class);

        DefaultProcessor nullProcessor = new DefaultProcessor(ctxNull, micNull) {
            @Override
            public void addError(String msg) {
                callsNull.add("addError:" + msg);
            }

            @Override
            protected void initialObjectPush() {
                callsNull.add("initialObjectPush");
            }

            @Override
            protected void mainTraverse(Model m, FilterReply filter) {
                callsNull.add("mainTraverse");
            }

            @Override
            protected void analyseDependencies(Model m) {
                callsNull.add("analyseDependencies");
            }

            @Override
            protected void traversalLoop(Consumer<Model> consumer, Model m,
                                        FilterReply filter, String phase) {
                callsNull.add("traversalLoop");
            }

            @Override
            protected void finalObjectPop() {
                callsNull.add("finalObjectPop");
            }

            @Override
            public void addInfo(String msg) {
                callsNull.add("addInfo:" + msg);
            }

            @Override
            public FilterReply getPhaseOneFilter() {
                return null;
            }

            @Override
            public FilterReply getPhaseTwoFilter() {
                return null;
            }
        };

        nullProcessor.process(null);

        assertEquals("Exactly one call expected for null model", 1, callsNull.size());
        assertEquals("addError:Expecting non null model to process", callsNull.get(0));

        // -----------------------------------------------------------------
        // 2) Verify normal processing flow with a non‑null model
        // -----------------------------------------------------------------
        List<String> calls = new ArrayList<>();

        Context ctx = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        DefaultProcessor processor = new DefaultProcessor(ctx, mic) {
            @Override
            public void addError(String msg) {
                calls.add("addError:" + msg);
            }

            @Override
            protected void initialObjectPush() {
                calls.add("initialObjectPush");
            }

            @Override
            protected void mainTraverse(Model m, FilterReply filter) {
                calls.add("mainTraverse");
            }

            @Override
            protected void analyseDependencies(Model m) {
                calls.add("analyseDependencies");
            }

            @Override
            protected void traversalLoop(Consumer<Model> consumer, Model m,
                                        FilterReply filter, String phase) {
                calls.add("traversalLoop");
            }

            @Override
            protected void finalObjectPop() {
                calls.add("finalObjectPop");
            }

            @Override
            public void addInfo(String msg) {
                calls.add("addInfo:" + msg);
            }

            @Override
            public FilterReply getPhaseOneFilter() {
                return null;
            }

            @Override
            public FilterReply getPhaseTwoFilter() {
                return null;
            }
        };

        Model mockModel = Mockito.mock(Model.class);
        processor.process(mockModel);

        // Expected order of internal calls
        List<String> expected = new ArrayList<>();
        expected.add("initialObjectPush");
        expected.add("mainTraverse");
        expected.add("analyseDependencies");
        expected.add("traversalLoop");
        expected.add("addInfo:End of configuration.");
        expected.add("finalObjectPop");

        assertThat("Processing steps should occur in the correct order",
                calls, Matchers.contains(expected.toArray()));
    }
}
