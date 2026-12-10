package service;

import domain.*;
import report.*;
import repository.Repository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Makes reports based on users and friendships.
 */
public class RaportService {
    private final Repository<Long, Utilizator> repoUser;
    private final Repository<Tuple<Long,Long>, Prietenie> repoPrietenie;
    private final Repository<Long, CererePrietenie> repoCereri;


    public RaportService(Repository<Long, Utilizator> repoUser, Repository<Tuple<Long, Long>, Prietenie> repoPrietenie,
                         Repository<Long, CererePrietenie> repoCereri) {
        this.repoUser = repoUser;
        this.repoPrietenie = repoPrietenie;
        this.repoCereri = repoCereri;
    }

    /*
        R2. Top N utilizatori după numărul de prieteni; la egalitate, ordonați după nume.
     */

    private Map<Long,Long> numarPrieteni(){
        return repoPrietenie.findAll().stream()
                .flatMap(p -> Stream.of(p.getIdUser1(),p.getIdUser2()))
                .collect(Collectors.groupingBy(id -> id, Collectors.counting()));
    }

    /**
     * Return the top n users based on their number of friends
     *
     * @param n the limit of the users in raport
     * @return a sorted list of the users selected
     */
    public List<UserStat> topUtilizatori(int n){
        Map<Long,Long> nrPrieteni = numarPrieteni();

        return repoUser.findAll().stream()
                .map(u -> new UserStat(u,nrPrieteni.getOrDefault(u.getId(),0L)))
                .sorted(Comparator.comparingLong(UserStat::nrPrieteni)
                        .reversed()
                        .thenComparing(s -> s.user().getNume())
                        .thenComparing(s -> s.user().getPrenume()))
                .limit(n)
                .toList();
    }


    /*
        R4. Statistici: numărul de cereri pe fiecare status și numărul de prietenii noi pe luni
     */



    /**
     *
     * @return
     */
    public List<StatusCount> cereriPerStatus(){
        Map<StatusCerere, Long> nrStatus = repoCereri.findAll().stream()
                .collect(Collectors.groupingBy( CererePrietenie::getStatus ,Collectors.counting()));

        return Arrays.stream(StatusCerere.values())
                .map(s -> new StatusCount(s, nrStatus.getOrDefault(s, 0L)))
                .toList();
    }

    /**
     * It makes a record for new friendships created in each month
     *
     * @return a list with months and the number of new friendships
     */
    public List<MonthCount> prieteniiPerLuna(){
        Map<YearMonth, Long> nrLuni = repoPrietenie.findAll().stream()
                .collect(Collectors.groupingBy(p ->
                    YearMonth.from(p.getData()), Collectors.counting()));

        return nrLuni.entrySet().stream()
                .map(e -> new MonthCount(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(MonthCount::luna))
                .toList();
    }


    /*
        R1. Istoricul pe o perioadă: prieteniile create și cererile trimise / primite (cu status) între două
            date, sortate cronologic.
     */

    private List<HistoryEntry> prietenii(Long uId, LocalDateTime deLa, LocalDateTime panaLa){
        return repoPrietenie.findAll().stream()
                .filter(p -> p.getIdUser1().equals(uId) || p.getIdUser2().equals(uId))
                .filter(p -> !p.getData().isBefore(deLa) && p.getData().isBefore(panaLa))
                .map(p -> new HistoryEntry(p.getData(), "Prietenie",
                        p.getIdUser1().equals(uId) ? p.getIdUser2() : p.getIdUser1() , "-"))
                .toList();
    }

    private List<HistoryEntry> cereri(Long uId, LocalDateTime deLa, LocalDateTime panaLa){
        return repoCereri.findAll().stream()
                .filter(p -> p.getFrom().equals(uId) || p.getTo().equals(uId))
                .filter(p -> !p.getDate().isBefore(deLa) && p.getDate().isBefore(panaLa))
                .map(p -> new HistoryEntry(p.getDate(), p.getFrom().equals(uId) ? "Cerere Trimisa" : "Cerere Primita" ,
                        p.getFrom().equals(uId) ? p.getTo() : p.getFrom(), "" + p.getStatus() ))
                .toList();
    }

    /**
     *Returns the history of a user between two dates
     *
     * @param uId the id of the user
     * @param deLa the start of the period
     * @param panaLa the end of the period
     * @return the events of the user in the period, oldest first
     */
    public List<HistoryEntry> istoric(Long uId, LocalDateTime deLa, LocalDateTime panaLa){
        return Stream.concat(prietenii(uId,deLa, panaLa).stream(), cereri(uId, deLa, panaLa).stream())
                .sorted(Comparator.comparing(HistoryEntry::data))
                .toList();
    }

    /*
        R3. Sugestii de prietenie: prietenii prietenilor care nu sunt deja prieteni cu utilizatorul curent,
            ordonați descrescător după numărul de prieteni comuni (afișat).
     */

    private Map<Long, Set<Long>> prieteniPerUtilizator(){
        return repoPrietenie.findAll().stream()// (1,2) (1,3) (2,3)
                .flatMap(p -> Stream.of(
                        Map.entry(p.getIdUser1(), p.getIdUser2()),
                        Map.entry(p.getIdUser2(), p.getIdUser1())
                )) // 1->2 2->1 1->3 3->1 2->3 3->2
                .collect(Collectors.groupingBy( // {(1->2) (1->3)} {(2->1) (2->3)} {(3->1)(3->2)}
                        Map.Entry::getKey,
                        Collectors.mapping(Map.Entry::getValue, Collectors.toSet())
                )); // 1->{2,3} 2->{1,3} 3->{1,2}
    }

    /**
     * Suggest new friends for a user: the friends of their friends who are not
     * already their friend
     *
     * @param uID the id of the user
     * @return the suggestions
     */
    public List<Suggestions> sugestii(Long uID){
        Map<Long, Set<Long>> prieteni = prieteniPerUtilizator();
        Set<Long> prieteniUser = prieteni.getOrDefault(uID, Set.of());

        //pentru fiecare priten f al lui uID pun in stream prietenii lui
        Map<Long,Long> comuni = prieteniUser.stream()
                .flatMap(f-> prieteni.getOrDefault(f, Set.of()).stream())
                .filter(c -> !uID.equals(c) && !prieteniUser.contains(c))
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        return comuni.entrySet().stream()
                .map(e -> new Suggestions(repoUser.findOne(e.getKey()),e.getValue()))
                .distinct()
                .sorted(Comparator.comparing(Suggestions::prieteniComuni)
                        .reversed()
                        .thenComparing(s -> s.user().getNume())
                        .thenComparing(s -> s.user().getPrenume()))
                .toList();
    }
}
