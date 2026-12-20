package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests {@link DefaultProcessor#process(Model)}.
 *
 * The test verifies two behaviours in a single {@code @Test} method:
 *
 * <ul>
 *   <li>When the supplied {@code Model} is {@code null} the processor logs an error
 *       and returns without invoking any of the traversal methods.</li>
 *   <li>When a non‑null {@code Model} is supplied the processor executes the
 *       expected sequence of internal steps and finally logs the
 *       {@code "End of configuration."} info message.</li>
 * </ul>
 *
 * To observe the internal calls we create a concrete subclass of
 * {@link DefaultProcessor} that overrides the protected hooks and records
 * their invocation order.
 */
public class DefaultProcessor_process_3_SBTest {

    /** Simple concrete processor that records method calls. */
    private static class RecordingProcessor extends DefaultProcessor {

        final List<String> callLog = new ArrayList<>();
        String errorMessage = null;
        String infoMessage = null;

        @Override
        protected void addError(String msg) {
            this.errorMessage = msg;
            callLog.add("addError:" + msg);
        }

        @Override
        protected void addInfo(String msg) {
            this.infoMessage = msg;
            callLog.add("addInfo:" + msg);
        }

        @Override
        protected void initialObjectPush() {
            callLog.add("initialObjectPush");
        }

        @Override
        protected void mainTraverse(Model model, FilterReply filter) {
            callLog.add("mainTraverse");
        }

        @Override
        protected void analyseDependencies(Model model) {
            callLog.add("analyseDependencies");
        }

        @Override
        protected void traversalLoop(
                java.util.function.Consumer<Model> consumer,
                Model model,
                FilterReply filter,
                String phase) {
            callLog.add("traversalLoop:" + phase);
            // we do not actually invoke the consumer – the test only cares that the method is called
        }

        @Override
        protected void finalObjectPop() {
            callLog.add("finalObjectPop");
        }

        @Override
        protected FilterReply getPhaseOneFilter() {
            callLog.add("getPhaseOneFilter");
            return FilterReply.NEUTRAL;
        }

        @Override
        protected FilterReply getPhaseTwoFilter() {
            callLog.add("getPhaseTwoFilter");
            return FilterReply.NEUTRAL;
        }
    }

    @Test
    public void testProcess() {
        // -------------------------------------------------
        // 1. Null model – should log an error and stop.
        // -------------------------------------------------
        RecordingProcessor procNull = new RecordingProcessor();
        procNull.process(null);

        // Only the error should have been recorded.
        assertEquals("Expecting non null model to process", procNull.errorMessage);
        assertNull("No info should be logged for null model", procNull.infoMessage);
        assertThat(procNull.callLog, Matchers.contains("addError:Expecting non null model to process"));

        // -------------------------------------------------
        // 2. Non‑null model – full processing path.
        // -------------------------------------------------
        RecordingProcessor proc = new RecordingProcessor();
        Model dummyModel = Mockito.mock(Model.class);

        proc.process(dummyModel);

        // Verify the expected sequence of internal calls.
        // The exact order is important for the contract of DefaultProcessor.
        List<String> expectedOrder = new ArrayList<>();
        expectedOrder.add("initialObjectPush");
        expectedOrder.add("getPhaseOneFilter");
        expectedOrder.add("mainTraverse");
        expectedOrder.add("analyseDependencies");
        expectedOrder.add("getPhaseTwoFilter");
        expectedOrder.add("traversalLoop:phase 2");
        expectedOrder.add("addInfo:End of configuration.");
        expectedOrder.add("finalObjectPop");

        assertThat("Processor should invoke methods in the correct order",
                proc.callLog, Matchers.contains(expectedOrder.toArray()));

        // Verify that the info message is exactly the one defined in DefaultProcessor.
        assertEquals("End of configuration.", proc.infoMessage);
        // No error should have been recorded for the successful path.
        assertNull(proc.errorMessage);
    }
}
