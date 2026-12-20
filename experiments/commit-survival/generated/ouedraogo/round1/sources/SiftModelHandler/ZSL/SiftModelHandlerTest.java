package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** A thin subclass that records every call to {@code addError}. */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        final List<String> errorMessages = new ArrayList<>();

        TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
            // also delegate to super so any internal bookkeeping stays intact
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg + " (exception: " + ex + ")");
            super.addError(msg, ex);
        }
    }

    private ModelInterpretationContext mic;
    private TestableSiftModelHandler handler;

    @Before
    public void setUp() {
        // Context is not required for the logic we test, so we pass null.
        mic = new ModelInterpretationContext(null);
        handler = new TestableSiftModelHandler(null);
    }

    @Test
    public void testMakeInstanceReturnsNewHandler() {
        SiftModelHandler created = SiftModelHandler.makeInstance(null, mic);
        assertNotNull(created);
        assertTrue(created instanceof SiftModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        assertEquals(SiftModel.class, handler.getSupportedModelClass());
    }

    /** Helper to invoke the private {@code computeAppenderModelCount} method. */
    private long computeAppenderModelCount(SiftModel siftModel) throws Exception {
        Method m = SiftModelHandler.class.getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        m.setAccessible(true);
        return (Long) m.invoke(handler, siftModel);
    }

    @Test
    public void testComputeAppenderModelCountZero() throws Exception {
        SiftModel sift = new SiftModel(); // no sub‑models
        assertEquals(0L, computeAppenderModelCount(sift));
    }

    @Test
    public void testComputeAppenderModelCountMultiple() throws Exception {
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());
        // also add a non‑appender sub‑model to ensure filtering works
        sift.addSubModel(new Model() { });
        assertEquals(2L, computeAppenderModelCount(sift));
    }

    @Test
    public void testHandleWithNoAppenderAddsError() throws Exception {
        SiftModel sift = new SiftModel(); // empty
        // push a dummy object to satisfy the peekObject call (it will not be a SiftingAppenderBase)
        mic.pushObject(new Object());

        handler.handle(mic, sift);

        assertEquals(1, handler.errorMessages.size());
        assertTrue(handler.errorMessages.get(0).contains("No nested appenders"));
    }

    @Test
    public void testHandleWithMultipleAppendersAddsError() throws Exception {
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel()); // two appenders

        mic.pushObject(new Object()); // not a SiftingAppenderBase

        handler.handle(mic, sift);

        assertEquals(1, handler.errorMessages.size());
        String msg = handler.errorMessages.get(0);
        assertTrue(msg.contains("Only and only one appender"));
        assertTrue(msg.contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandleWithOneAppenderButUnexpectedObjectAddsError() throws Exception {
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender – passes count check

        // push an object that is NOT a SiftingAppenderBase
        mic.pushObject(new Object());

        handler.handle(mic, sift);

        // The first two checks pass, so we should get the "Unexpected object" error.
        assertEquals(1, handler.errorMessages.size());
        String msg = handler.errorMessages.get(0);
        assertTrue(msg.startsWith("Unexpected object"));
    }
}
