package service;

import domain.*;
import exceptions.DuplicateEntityException;
import exceptions.InexistentIdException;
import exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach; //metoda ruleaza inainte de fiecare test
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock; //un obiect fals creat automat de Mockito, arata ca un obiect real, dar nu contine logica
import org.mockito.junit.jupiter.MockitoExtension;
import repository.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CererePrietenieServiceTest {
    @Mock
    private Repository<Long, CererePrietenie> repoCereri;
    @Mock
    private Repository<Long, Utilizator> repoUser;
    @Mock
    private Repository<Tuple<Long, Long>, Prietenie> repoPrietenie;
    @Mock
    private PrietenieService prietenieService;

    private CererePrietenieService service;

    @BeforeEach
    void setUp(){  //fiecare test porneste cu un service curat
        service = new CererePrietenieService(repoCereri, repoUser, repoPrietenie, prietenieService);
    }

    @Test
    void cerereCatreSine(){
        assertThrows(ValidationException.class,
                () ->service.sendRequest(1L,1L));
    }

    @Test
    void cerereDuplicata(){
        when(repoUser.findOne(1L)).thenReturn(mock(Utilizator.class));
        when(repoUser.findOne(2L)).thenReturn(mock(Utilizator.class));

        when(repoCereri.findAll()).thenReturn(
                List.of(new CererePrietenie(1L, 1L, 2L, StatusCerere.PENDING, LocalDateTime.now())));

        assertThrows(DuplicateEntityException.class,
                () -> service.sendRequest(1L, 2L));
    }

    @Test
    void cerereAcceptata(){
        CererePrietenie cerere = new CererePrietenie(1L, 1L, 2L, StatusCerere.PENDING, LocalDateTime.now());

        when(repoCereri.findOne(1L)).thenReturn(cerere);

        service.respond(1L, 2L, true);

        //verifica ca service ul a schimbat statusul cererii in APPROVED
        assertEquals(StatusCerere.APPROVED, cerere.getStatus());

        //verifica ca pe prietenie service s-a apelat addFriendship(1L,2L)
        verify(prietenieService).addFriendship(1L,2L);
    }

    @Test
    void cerereRespinsa(){
        CererePrietenie cerere = new CererePrietenie(1L, 1L, 2L, StatusCerere.PENDING, LocalDateTime.now());

        when(repoCereri.findOne(1L)).thenReturn(cerere);

        service.respond(1L, 2L, false);

        //verifica ca service ul a schimbat statusul cererii in REJECTED
        assertEquals(StatusCerere.REJECTED, cerere.getStatus());

        //verifica ca pe prietenie service nu s-a apelat addFriendship(1L,2L)
        verify(prietenieService,never()).addFriendship(1L,2L);
    }


}
