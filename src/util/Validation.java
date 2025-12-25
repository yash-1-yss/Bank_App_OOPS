package util;
import Exception.ValidationException;
@FunctionalInterface
public interface Validation<String> {
    void validateString(String value) throws ValidationException;
}
