package authservice.util;

import authservice.model.UserInfoDto;
import org.springframework.stereotype.Component;
import java.util.regex.Pattern;

@Component
public class ValidationUtil {

    private static final String EMAIL_REGEX = "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$";

    public static void validateUser(UserInfoDto dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new RuntimeException("Username cannot be empty");
        }

        if (dto.getPassword() == null || dto.getPassword().length() < 8) {
            throw new RuntimeException("Password too short");
        }

        if (dto.getEmail() != null && !Pattern.compile(EMAIL_REGEX,
                Pattern.CASE_INSENSITIVE).matcher(dto.getEmail()).matches()) {
            throw new RuntimeException("Invalid Email");
        }
    }
}