import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigurationEvent_newConfigurationStartedEvent_Test {

    /**
     * Simple POJO used in one of the test cases.
     */
    static class CustomPojo {

        final boolean customObject;

        CustomPojo(boolean customObject) {
            this.customObject = customObject;
        }
    }
}
