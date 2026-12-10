package report;

import domain.Utilizator;

/**
 * A user together with their number of friends.
 */
public record UserStat(Utilizator user, long nrPrieteni) { }
