package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.InvocationGate;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.function.IntConsumer;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_SBTest {

    @Test
    public void testIsTriggeringEvent() throws IOException, NoSuchFieldException, IllegalAccessException {
        // ----- setup policy -------------------------------------------------
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // max size = 10 bytes
        policy.setMaxFileSize(new FileSize(10L));

        // mock InvocationGate so we can control the "too soon" behaviour
        InvocationGate gate = Mockito.mock(InvocationGate.class);

        // inject mock via reflection (setInvocationGate not available in this version)
        Field gateField = SizeBasedTriggeringPolicy.class.getSuperclass()
                .getDeclaredField("invocationGate");
        gateField.setAccessible(true);
        gateField.set(policy, gate);

        // ----- create a temporary file ---------------------------------------
        File tempFile = File.createTempFile("sizeBasedTriggerTest", ".log");
        tempFile.deleteOnExit();

        // helper to write N bytes to the file
        IntConsumer writeBytes = (int n) -> {
            try (FileOutputStream fos = new FileOutputStream(tempFile, false)) {
                byte[] data = new byte[n];
                fos.write(data);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        };

        // ----- case 1: gate says "too soon" -> always false ---------------
        writeBytes.accept(20); // file larger than max
        Mockito.when(gate.isTooSoon(Mockito.anyLong())).thenReturn(true);
        assertFalse("When gate is too soon, should not trigger even if file is large",
                policy.isTriggeringEvent(tempFile, new Object()));

        // ----- case 2: gate allows, file smaller than max -> false -------
        writeBytes.accept(5); // 5 < 10
        Mockito.when(gate.isTooSoon(Mockito.anyLong())).thenReturn(false);
        assertFalse("File smaller than max should not trigger",
                policy.isTriggeringEvent(tempFile, new Object()));

        // ----- case 3: gate allows, file equal to max -> true -------------
        writeBytes.accept(10); // exactly 10
        assertTrue("File size equal to max should trigger",
                policy.isTriggeringEvent(tempFile, new Object()));

        // ----- case 4: gate allows, file larger than max -> true ----------
        writeBytes.accept(15); // 15 > 10
        assertTrue("File larger than max should trigger",
                policy.isTriggeringEvent(tempFile, new Object()));
    }
}
