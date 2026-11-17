package validation;

import exceptions.ValidationException;

/**
 * Validates entities of a given type.
 * @param <T> the type of the entities that are verified
 */
@FunctionalInterface // ii spune compilatorului sa verifice ca interfata are o singura metoda abstracta(validate).
public interface Validator<T> {
    /**
     * Verify if an entity is valid.
     * @param entity the entity that must be verified
     * @throws ValidationException if the entity is not valid
     */
    void validate(T entity);

    /**
     * Combines this validator with another one. The result applies this
     * validator first and then the other one.
     *
     * @param other the validator applied after this one
     * @return a validator that applies both validators, in order
     * @throws ValidationException if either of the two validators rejects the entity
     */
    default Validator<T> andThen(Validator<T> other) {
        return entity -> {validate(entity); other.validate(entity);
        };
    }
}
