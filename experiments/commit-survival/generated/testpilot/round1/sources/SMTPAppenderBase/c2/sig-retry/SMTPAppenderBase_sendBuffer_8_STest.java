package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code sendBuffer} method of {@link SMTPAppenderBase}.
 * The test forces a layout failure so that {@code sendBuffer} catches the
 * exception and reports it via {@code addError}.  By spying on the appender
 * we can verify that {@code addError} was indeed invoked.
 */
public class SMTPAppenderBase_sendBuffer_8_STest {

    @Test
    public void testSendBuffer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a Layout that throws an exception when doLayout is called.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> explodingLayout = Mockito.mock(Layout.class);
        Mockito.when(explodingLayout.doLayout(Mockito.any()))
               .thenThrow(new RuntimeException("boom!"));

        // -----------------------------------------------------------------
        // 2. Create a concrete SMTPAppenderBase instance (anonymous subclass)
        //    and spy on it so we can verify protected addError calls.
        // -----------------------------------------------------------------
        SMTPAppenderBase<Object> appender = Mockito.spy(new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – not used in this test.
            }

            /**
             * The only abstract method that {@link SMTPAppenderBase} requires
             * subclasses to implement.  For the purpose of this test we can
             * return a dummy layout – the real layout is set later via
             * {@code setLayout}.
             */
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                @SuppressWarnings("unchecked")
                Layout<Object> dummy = Mockito.mock(Layout.class);
                // Return an empty string for any event to keep the dummy harmless.
                Mockito.when(dummy.doLayout(Mockito.any())).thenReturn("");
                return dummy;
            }
        });
        appender.setLayout(explodingLayout);

        // -----------------------------------------------------------------
        // 3. Populate a CyclicBuffer with a dummy event.
        // -----------------------------------------------------------------
        CyclicBuffer<Object> buffer = new CyclicBuffer<>(5);
        buffer.add(new Object()); // first (and only) buffered event

        // -----------------------------------------------------------------
        // 4. Invoke the protected sendBuffer method via reflection.
        // -----------------------------------------------------------------
        Method sendBufferMethod = SMTPAppenderBase.class
                .getDeclaredMethod("sendBuffer", CyclicBuffer.class, Object.class);
        sendBufferMethod.setAccessible(true);
        sendBufferMethod.invoke(appender, buffer, new Object()); // lastEventObject

        // -----------------------------------------------------------------
        // 5. Verify that addError was called because the layout threw.
        // -----------------------------------------------------------------
        Mockito.verify(appender).addError(Mockito.anyString(), Mockito.any(Throwable.class));
    }
}
