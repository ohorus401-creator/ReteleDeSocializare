LABORATOR 4 - Refactorizare JAVA 8

Aplicatia face exact ce facea la laboratorul 3 (aceleasi fisiere, aceleasi
mesaje, acelasi format). Codul este rescris cu lambda, referinte la metode,
stream-uri si Optional.


--Tabel Inainte / Dupa

clasa. metoda			 	lab 3  	            lab 4

AbstractFileRepository.saveOnFile  	BufferedWriter  ->  map, collect + Files.write


AbstractFileRepository.            	BufferedReader  ->  Files.lines, IntStream.range,
loadFromFile                       	while readLine  ->  filter, forEach


UserService.removeUser             	   for + if     ->  filter, forEach


PrietenieService.                  	   for + if     ->  filter, forEach
removeOrphanFriendships


ReteaService.construiesteGraf      	doua for - uri  ->  map, collect(toMap), filter,
                                                       	    collect(toList)

ReteaService.dfs                       for peste vecini ->  filter, forEach


ReteaService.gasesteComunitati           for + contor   ->  map, distinct, collect

ReteaService.           	       	   for + max    ->  max(comparingInt), orElse
ceaMaiMareComunitate

ConsoleUI.afiseaza*                	      for       ->  forEach



--Interfete functionale

Validator<T>		@FunctionalInterface, cu metoda default andThen. Regula noua,
			(nume diferit de prenume) se scrie cu lambda in main si se compune 			cu UserValidator.


Predicate		Repository.findAll(Predicate) (metoda default).
			CriteriiUtilizator, intoarce Predicate<Utilizator>.
			Criteriile se combina cu and, or, negate.

Supplier		RepositoryFactory: un Map de Supplier pe fiecare RepositoryType



--Referinte la metode

constructor		InMemoryRepository::new


obiect anume		System.out::println, this::createEntityAsString


obiect oarecare		Utilizator::getId, 	Utilizator::getNume


--Optional

Optional se foloseste in main.java.service, unde rezultatul poate lipsi: UserService.findAfterId, removeUser, PrietenieService.exista, removeFriendship, RepositoryFactory (orElseThrow).

--Template Method vs Function

Am pastrat tamplate method (AbstractFileRepository cu subclase), pentru ca structura exista si functioneaza, partea comuna sta intr o singura clasa, iar subclasele defines doar conversia linie - entitate.

Dezavantaj, o entitate noua rezulta intr o clasa noua, daca as fi folosit function ar trebui sa scriu doua functii lambda in schimb.


--Bucle pastrate

Bucla while din ConsoleUI.runUi, este bucla meniului, nu poate fi inlocuita cu stream.


///////////////////////////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////////////////////////////////////////////////////////


LABORATOR 5 - BAZA DE DATE (POSTGRESQL, JDBC)

plicatia face acelasi lucru ca la laboratorul 4, dar datele pot fi pastrate si
intr-o baza de date PostgreSQL. Trecerea intre MEMORY, FILE si DATABASE se face
doar din config.properties, fara sa se modifice main.java.service-ul, UI-ul sau main.java.Main.




CONFIGURARE

config.properties (cu parola reala) este in .gitignore.
In main.java.repository se afla config.example.properties, cu aceleasi chei si valori-exemplu.

  main.java.repository.type=DATABASE      (MEMORY, FILE sau DATABASE)
  file.utilizatori
  file.prietenii
  db.url=exemplu.ro
  db.user=admin
  db.password=parola

Driverul postgresql-42.7.7.jar este in folderul lib/ si adaugat ca biblioteca in IntelliJ.




BAZA DE DATE

Baza socialnetwork are doua tabele:
  users
  (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  first_name VARCHAR NOT NULL,
  last_name VARCHAR NOT NULL)

  friendships
  (id1 BIGINT,
  id2 BIGINT,
  friends_from TIMESTAMP NOT NULL,
  CHECK (id1 < id2),
  PRIMARY KEY (id1, id2),
  FOREIGN KEY (id1) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (id2) REFERENCES users(id) ON DELETE CASCADE)


    Justificari:
        - Integritatea este garantata de baza, indiferent de cine sterge utilizatorul, si
          nu pot ramane prietenii orfane.

        - Pentru FILE si MEMORY, UserService.removeUser sterge in continuare explicit prieteniile,

        - cu DATABASE aceasta stergere nu mai are nimic de sters.

        - Id-ul utilizatorului este generat de stocare, nu de main.java.service:
          - DATABASE: coloana IDENTITY; UtilizatorDbRepository.save foloseste
            RETURN_GENERATED_KEYS si pune id-ul primit in entitate;

          - MEMORY si FILE: InMemoryRepository.save genereaza id-ul (maximul existent
            plus 1) cand entitatea nu are id.

        - UserService.addUser(prenume, nume) intoarce id-ul, iar UI-ul il afiseaza.

        - Prietenia nu are id generat: id-ul ei este perechea (id1, id2).

        - UserValidator nu mai verifica id-ul, pentru ca el nu exista inainte de save.

        - Validarea: UserService valideaza datele introduse, iar main.java.repository-urile DB valideaza
          din nou inainte de save si update, deci o intrare invalida nu ajunge in baza
          indiferent de apelant.

        - Contractul Repository (nou: update):
          - update intoarce null daca entitatea a fost actualizata si entitatea data daca id-ul nu exista.

        - Connection, PreparedStatement si ResultSet se deschid in try-with-resources, cu
          parametrii (url, user, password) primiti de la factory.




EXCEPTII

    SQLException este impachetata in RepositoryException (cu cauza originala), prin
    metoda translate, dupa codul SQLSTATE:
      - clasa 08 (conexiune): "Baza de date nu este disponibila!"
      - clasa 23 (constrangere incalcata): mesaj despre constrangerea incalcata
      - altfel: mesajul erorii, cu numele operatiei

    ConsoleUI prinde RepositoryException in toate metodele care citesc sau scriu date si
    afiseaza mesajul.



BUCLE PASTRATE

     - UtilizatorDbRepository.findAll si PrietenieDbRepository.findAll folosesc
       while (resultSet.next()): ResultSet este un cursor, nu o colectie, si nu are
       stream().

     - ConsoleUI.runUi pastreaza while(running), bucla meniului.


Laborator 6 - paginare

Lista utilizatorilor si lista prietenilor unui utilizator se afiseaza pe pagini,
cu navigare inainte / inapoi si "Pagina x din y". Paginarea exista doar pentru
main.java.repository.type=DATABASE; pe MEMORY si FILE aplicatia porneste ca inainte, iar
optiunile de paginare afiseaza un mesaj ca sunt disponibile doar cu DATABASE.
Dimensiunea paginii se citeste din config.properties (page.size).


Laborator 7


CREATE TABLE friend_requests (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    to_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(10) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    "date" TIMESTAMP NOT NULL
);


