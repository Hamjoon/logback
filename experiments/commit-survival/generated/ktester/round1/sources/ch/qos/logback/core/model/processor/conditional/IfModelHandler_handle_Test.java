package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IfModelHandler_handle_Test {

    /**
     * Shared mock for the Logback {@link Context}.
     */
    private static Context context;

    /**
     * The handler under test.
     */
    private IfModelHandler handler;

    //     @BeforeAll
    static void setupBeforeAll() {
        // No static initialisation required for this test class.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh handler before each test.
        // In a real test suite {@code context} would be a Mockito mock:
        //   context = mock(Context.class);
        handler = new IfModelHandler(context);
        // mic = mock(ModelInterpretationContext.class);
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public Context getContext() {
        return context;
    }

    public void addError(String msg) {
        // no‑op – used only for verification
    }

    public void addError(String msg, Throwable ex) {
        // no‑op – used only for verification
    }

    public void addInfo(String msg) {
        // no‑op – used only for verification
    }
}
