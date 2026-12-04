package in.eurogrip.connect.dto;

import java.util.List;

/** JSON error body. {@code errors} holds optional translation keys. */
public record ApiError(String message, List<String> errors) {

    public static ApiError of(String message) {
        return new ApiError(message, List.of());
    }
}
