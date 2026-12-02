package service;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import repository.Repository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service that computes information about the communities of the network.
 */
public class ReteaService {
    private final Repository<Long, Utilizator> repoUser;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenie;

    /**
     * Creates the main.java.service.
     *
     * @param repoUser main.java.repository of the users
     * @param repoPrietenie main.java.repository of the friendships
     */
    public ReteaService(Repository<Long, Utilizator> repoUser, Repository<Tuple<Long, Long>, Prietenie> repoPrietenie) {
        this.repoUser = repoUser;
        this.repoPrietenie = repoPrietenie;
    }

    /**
     * Builds a graph with all the connections between users ( friendships )
     * @return a map with users ids as keys and a list of its friends ids as values
     */
    private Map<Long, List<Long>> construiesteGraf(){
        List<Prietenie> prietenii = repoPrietenie.findAll();

        return repoUser.findAll().stream()
                .map(Utilizator::getId) // selecteaza doar id urile utilizatorilor
                .collect(Collectors.toMap( // creeaza un dictionar cu id ul userului si prieteniile acestuia
                        Function.identity(), // ia id ul si l pune cheie in dictionar (key mapper)
                        id -> prietenii.stream() // (value mapper)
                                .filter(p -> p.getIdUser1().equals(id) || p.getIdUser2().equals(id)) // filtreaza doar prieteniile care contin id ul respectiv
                                .map(p -> p.getIdUser1().equals(id) ? p.getIdUser2() : p.getIdUser1())  // daca id e user 1, returneaza user 2, altfel returneaza user1
                                .collect(Collectors.toList())) // formeaza o lista cu toti prietenii user ului cu id-ul 'id'
                );

    }

    /**
     * Dfs algorithm
     */
    private void dfs(Long nod, Map<Long, List<Long>> graf, Set<Long> vizitati){
        vizitati.add(nod);
        graf.getOrDefault(nod, List.of()).stream()  // getOrDefault previne cazul in care un nod nu are nicun vecin
                .filter(vecin -> !vizitati.contains(vecin))
                .forEach(vecin -> dfs(vecin, graf, vizitati));
    }

    private Set<Long> componentaDin(Long id, Map<Long, List<Long>> graf) {
        Set<Long> componenta = new HashSet<>();
        dfs(id, graf, componenta);
        return componenta;
    }

    private List<Set<Long>> gasesteComunitati() {
            Map<Long, List<Long>> graf = construiesteGraf();
            return graf.keySet().stream()//selecteaza doar id urile userilor din graf
                    .map(id -> componentaDin(id, graf)) // pentru fiecare id  returneaza componenta conexa din care face parte
                    .distinct() //filtreaza doar componentele distince
                    .collect(Collectors.toList()); // formeaza o lista cu componentele distince gasite in graf
    }

    /**
     * Counts the communities of the network, that is the connected components
     * of the friendship graph.
     *
     * @return the number of communities
     */
    public int numarComunitati(){
        return gasesteComunitati().size();
    }

    /**
     * Finds the community with the most users.
     *
     * @return the ids of the users in the largest community,
     *         an empty set if the network has no users
     */
    public Set<Long> ceaMaiMareComunitate(){
            return gasesteComunitati().stream()
                    .max(Comparator.comparingInt(Set::size))
                    .orElse(Collections.emptySet());
    }
}