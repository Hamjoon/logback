package ch.qos.logback.core.property;

import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * Tests {@link CanonicalHostNamePropertyDefiner#getPropertyValue()}.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CanonicalHostNamePropertyDefiner.class, NetworkAddressUtil.class})
public class CanonicalHostNamePropertyDefiner_getPropertyValue_1_SBTest {

    @Test
    public void testGetPropertyValue() throws Exception {
        // Arrange: mock NetworkAddressUtil to return a deterministic host name.
        NetworkAddressUtil mockedUtil = Mockito.mock(NetworkAddressUtil.class);
        Mockito.when(mockedUtil.safelyGetCanonicalLocalHostName()).thenReturn("test-host");

        // Intercept the constructor call inside CanonicalHostNamePropertyDefiner#getPropertyValue().
        PowerMockito.whenNew(NetworkAddressUtil.class)
                .withAnyArguments()
                .thenReturn(mockedUtil);

        // Act: invoke the method under test.
        CanonicalHostNamePropertyDefiner definer = new CanonicalHostNamePropertyDefiner();
        String result = definer.getPropertyValue();

        // Assert: the returned value matches the mocked host name.
        assertEquals("test-host", result);
    }
}
