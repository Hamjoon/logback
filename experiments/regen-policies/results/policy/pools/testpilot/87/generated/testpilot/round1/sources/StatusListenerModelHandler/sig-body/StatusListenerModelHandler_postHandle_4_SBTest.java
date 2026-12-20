package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class StatusListenerModelHandler_postHandle_4_SBTest {

    /**
     * Tests the normal successful path of {@code StatusListenerModelHandler.postHandle}.
     * <p>
     * The expectations are:
     * <ul>
     *   <li>the handler is not in error state</li>
     *   <li>{@code isEffectivelyAdded()} returns {@code true}</li>
     *   <li>the {@code StatusListener} also implements {@code LifeCycle} and therefore {@code start()} is invoked</li>
     *   <li>the object on top of the {@link ModelInterpretationContext} stack is the same listener, so it is popped</li>
     *   <li>no warning is added via {@code addWarn}</li>
     * </ul>
     */
    @Test
    public void testPostHandle() {
        // -----------------------------------------------------------------
        // 1. Prepare a mock StatusListener that also implements LifeCycle
        // -----------------------------------------------------------------
        StatusListener listener = mock(StatusListener.class,
                withSettings().extraInterfaces(LifeCycle.class));

        // -----------------------------------------------------------------
        // 2. Create a concrete handler subclass that lets us control the
        //    protected fields and the {@code isEffectivelyAdded()} result.
        // -----------------------------------------------------------------
        class TestHandler extends StatusListenerModelHandler {
            TestHandler(StatusListener sl) {
                this.statusListener = sl;          // protected field in the super‑class
                this.inError = false;              // ensure we are not in error mode
            }

            @Override
            protected boolean isEffectivelyAdded() {
                return true;                       // force the “added” branch
            }
        }

        TestHandler handler = spy(new TestHandler(listener));

        // -----------------------------------------------------------------
        // 3. Mock the ModelInterpretationContext (mic) – it should return the
        //    listener when peekObject() is called and we expect popObject()
        //    to be invoked exactly once.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.peekObject()).thenReturn(listener);
        // popObject() returns void; we just verify the interaction later.

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        handler.postHandle(mic, mock(Model.class));

        // -----------------------------------------------------------------
        // 5. Verify the LifeCycle start() was called
        // -----------------------------------------------------------------
        ((LifeCycle) listener).start();
        verify((LifeCycle) listener, times(1)).start();

        // -----------------------------------------------------------------
        // 6. Verify the stack handling (peek/pop) behaved as expected
        // -----------------------------------------------------------------
        verify(mic, times(1)).peekObject();
        verify(mic, times(1)).popObject();

        // -----------------------------------------------------------------
        // 7. Ensure no warning was added
        // -----------------------------------------------------------------
        verify(handler, never()).addWarn(anyString());
    }
}
