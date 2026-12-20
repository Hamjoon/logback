package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneId;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateTokenConverter_getZoneId_Test {

    /**
     * Supplies a stream of {@link ZoneId} instances for the parameterised test.
     *
     * @return a stream of arguments containing different ZoneId values
     */
    private static Stream<Arguments> zoneIdProvider() {
        return Stream.of(Arguments.of(ZoneId.of("UTC")), Arguments.of(ZoneId.of("America/New_York")), Arguments.of(ZoneId.of("Asia/Tokyo")), // system default may vary per environment
        Arguments.of(ZoneId.systemDefault()));
    }

    /**
     * Verifies that a newly created {@code DateTokenConverter} returns {@code null}
     * for {@code getZoneId()}.
     */
    @Test
    void getZoneId_ShouldReturnNull_WhenConverterIsNewlyCreated() {
        // given
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // when
        ZoneId result = converter.getZoneId();
        // then
        assertNull(result, "Expected zoneId to be null for a freshly constructed DateTokenConverter");
    }

    /**
     * Parameterised test that injects a {@link ZoneId} into the private {@code zoneId}
     * field via reflection and asserts that {@link DateTokenConverter#getZoneId()}
     * returns the same instance.
     *
     * <p>
     * This approach respects the encapsulation contract (no direct field access)
     * while still allowing us to verify the getter's behaviour for different
     * internal states.
     * </p>
     *
     * @param zoneIdToInject the {@link ZoneId} value that will be set via reflection
     */
    @ParameterizedTest(name = "[{index}] zoneId = {0}")
    @MethodSource("zoneIdProvider")
    void getZoneId_ShouldReturnInjectedValue_WhenZoneIdIsSetViaReflection(ZoneId zoneIdToInject) throws Exception {
        // given
        DateTokenConverter<Object> converter = new DateTokenConverter<>();
        // Use reflection to set the private 'zoneId' field.
        Field zoneIdField = DateTokenConverter.class.getDeclaredField("zoneId");
        zoneIdField.setAccessible(true);
        zoneIdField.set(converter, zoneIdToInject);
        // when
        ZoneId result = converter.getZoneId();
        // then
        assertNotNull(result, "The injected zoneId should not be null");
        assertEquals(zoneIdToInject, result, "getZoneId() should return the ZoneId that was injected via reflection");
    }
}
