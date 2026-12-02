package service;

import domain.Utilizator;

import java.util.function.Predicate;

public class CriteriiUtilizator {

    /**
     * Creates a criterion that accepts the users whose first name starts with the given text.
     * @param prefix the text the first name must start with
     * @return the predicate that checks the first name
     */

    public static Predicate<Utilizator> prefixPrenume(String prefix){
        return u -> u.getPrenume().startsWith(prefix);
    }

    /**
     * Creates a criterion that accepts the users whose last name contains the given text.
     * @param text the text the last name must contain
     * @return the predicate that checks the last name
     */

    public static Predicate<Utilizator> numeContine(String text){
        return u -> u.getNume().contains(text);
    }

    /**
     * Creates a criterion that accepts the users whose id is grater than the given one.
     * @param id the lower bound, exclusive
     * @return the predicate that checks the id
     */

    public static Predicate<Utilizator> idMaiMare(Long id){
        return u -> u.getId() > id;
    }

    public static boolean numeLung(Utilizator u) {
        return u.getNume().length() > 6;
    }
}
