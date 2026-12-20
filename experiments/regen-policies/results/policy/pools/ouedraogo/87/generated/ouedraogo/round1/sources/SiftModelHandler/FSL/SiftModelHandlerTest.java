package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /**
     * A tiny concrete subclass that records every call to {@code addError(String)}.
     * This lets us verify the error handling behaviour without needing a full
     * {@link Context}/{@link ch.qos.logback.core.status.StatusManager} implementation.
     */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        final List<String> errorMessages = new ArrayList<>();

        TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    @Test
    public void testMakeInstanceCreatesHandler() {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModelHandler created = SiftModelHandler.makeInstance(null, null);
        assertNotNull("makeInstance should not return null", created);
        assertTrue(created instanceof SiftModelHandler);
    }

    @Test
    public void testSupportedModelClass() {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testComputeAppenderModelCountViaReflection() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel();

        // add three AppenderModel instances
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        // add a generic Model (not an AppenderModel)
        sift.addSubModel(new Model());

        // use reflection to access the private method
        Method method = SiftModelHandler.class.getDeclaredMethod("computeAppenderModelCount", SiftModel.class);
        method.setAccessible(true);
        long count = (Long) method.invoke(handler, sift);
        assertEquals("AppenderModel count should be 3", 3L, count);
    }

    @Test
    public void testHandleAddsErrorWhenNoAppenderPresent() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel(); // no sub‑models at all
        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        handler.handle(mic, sift);

        assertEquals("Exactly one error should be recorded", 1, handler.errorMessages.size());
        assertEquals("Error message for missing appender is incorrect",
                "No nested appenders found within the <sift> element in SiftingAppender.",
                handler.errorMessages.get(0));
    }

    @Test
    public void testHandleAddsErrorWhenMultipleAppendersPresent() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel();

        // add two distinct AppenderModel sub‑models
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        ModelInterpretationContext mic = new ModelInterpretationContext(null);

        handler.handle(mic, sift);

        assertEquals("Exactly one error should be recorded", 1, handler.errorMessages.size());
        String expected = "Only and only one appender can be nested the <sift> element in SiftingAppender. See also "
                + SiftModelHandler.ONE_AND_ONLY_ONE_URL;
        assertEquals("Error message for multiple appenders is incorrect", expected, handler.errorMessages.get(0));
    }

    @Test
    public void testHandleAddsErrorWhenUnexpectedObjectOnStack() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel();

        // exactly one valid AppenderModel – this passes the count checks
        sift.addSubModel(new AppenderModel());

        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // push an object that is NOT a SiftingAppenderBase
        mic.pushObject("plain‑string‑object");

        handler.handle(mic, sift);

        assertEquals("Exactly one error should be recorded", 1, handler.errorMessages.size());
        String expected = "Unexpected object plain‑string‑object";
        assertEquals("Error message for unexpected object is incorrect", expected, handler.errorMessages.get(0));
    }

    @Test
    public void testHandleSkipsSiftModelAndMarksAsSkipped() throws Exception {
        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel();

        // one appender to avoid early exit
        sift.addSubModel(new AppenderModel());

        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // push a dummy object that will trigger the "unexpected object" path,
        // but we are interested only in the side‑effect on the sift model.
        mic.pushObject("dummy");

        handler.handle(mic, sift);

        // The handler always calls siftModel.markAsSkipped() before any return.
        assertTrue("SiftModel should be marked as skipped", sift.isSkipped());
    }

    @Test
    public void testHandleWithValidSiftingAppenderBaseDoesNotRecordError() throws Exception {
        // This test verifies the happy‑path where the object on the stack *is* a
        // SiftingAppenderBase.  Because the concrete class is not part of the
        // allowed API we cannot instantiate it directly.  Instead we use a
        // minimal anonymous subclass that extends the (public) class via
        // reflection.  The subclass overrides the methods used by the handler
        // (getDiscriminatorKey and setAppenderFactory) so that we can assert the
        // interaction without relying on the full Logback implementation.

        // Create a lightweight subclass of the (package‑private) SiftingAppenderBase
        // using an anonymous class that implements the two required methods.
        // The class is defined via reflection to avoid compile‑time dependency
        // on the actual Logback source.

        Class<?> siftingAppenderBaseClass = Class.forName("ch.qos.logback.core.sift.SiftingAppenderBase");
        Object siftingAppenderBase = java.lang.reflect.Proxy.newProxyInstance(
                siftingAppenderBaseClass.getClassLoader(),
                new Class<?>[]{siftingAppenderBaseClass},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("getDiscriminatorKey".equals(name)) {
                        return "testKey";
                    } else if ("setAppenderFactory".equals(name) && args != null && args.length == 1) {
                        // capture the factory instance for verification
                        proxyFactory[0] = args[0];
                        return null;
                    }
                    return null;
                });

        // Helper array to capture the factory argument passed to setAppenderFactory
        final Object[] proxyFactory = new Object[1];

        TestableSiftModelHandler handler = new TestableSiftModelHandler(null);
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one appender

        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.pushObject(siftingAppenderBase);

        handler.handle(mic, sift);

        // No error should have been recorded
        assertTrue("No errors should be added for a valid SiftingAppenderBase", handler.errorMessages.isEmpty());

        // Verify that setAppenderFactory was called with a non‑null factory
        assertNotNull("AppenderFactoryUsingSiftModel should have been set", proxyFactory[0]);
    }
}
