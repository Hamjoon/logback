package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ImportModelHandler_handle_3_SBTest {

    /**
     * A thin test‑specific subclass that records calls to {@code addWarn}
     * so that we can assert on warning messages without needing a full
     * Logback {@code Context} or {@code StatusManager}.
     */
    private static class TestableImportModelHandler extends ImportModelHandler {
        private final List<String> warnings = new ArrayList<>();

        /** Create the handler with a mocked {@link Context}. */
        public TestableImportModelHandler() {
            super(Mockito.mock(Context.class));
        }

        /** Record warning messages for later verification. */
        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        List<String> getWarnings() {
            return warnings;
        }
    }

    @Test
    public void testHandle() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Empty class name – should generate a warning and no import.
        // -----------------------------------------------------------------
        TestableImportModelHandler handler = new TestableImportModelHandler();

        ImportModel emptyModel = Mockito.mock(ImportModel.class);
        Mockito.when(emptyModel.getClassName()).thenReturn("");

        ModelInterpretationContext ctx = Mockito.mock(ModelInterpretationContext.class);

        handler.handle(ctx, emptyModel);

        // a warning must be recorded
        assertThat(handler.getWarnings(), contains("Empty className not allowed"));
        // no interaction with the interpretation context
        Mockito.verifyNoInteractions(ctx);

        // -----------------------------------------------------------------
        // 2️⃣  Valid fully‑qualified class name – should add the import.
        // -----------------------------------------------------------------
        // reset state
        handler.getWarnings().clear();
        Mockito.reset(ctx);

        ImportModel validModel = Mockito.mock(ImportModel.class);
        Mockito.when(validModel.getClassName()).thenReturn("java.util.List");

        handler.handle(ctx, validModel);

        // no warnings for the valid case
        assertThat(handler.getWarnings(), empty());

        // the stem for "java.util.List" is "List"
        Mockito.verify(ctx).addImport("List", "java.util.List");
    }
}
