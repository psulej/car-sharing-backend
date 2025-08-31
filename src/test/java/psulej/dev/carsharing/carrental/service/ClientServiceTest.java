package psulej.dev.carsharing.carrental.service;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlGroup;
import psulej.dev.carsharing.TestcontainersConfiguration;
import psulej.dev.carsharing.carrental.api.Client;
import psulej.dev.carsharing.carrental.api.ClientRequest;
import psulej.dev.carsharing.carrental.api.ClientSearchCriteria;
import psulej.dev.carsharing.carrental.exception.ClientNotFoundException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@SqlGroup({
        @Sql(
                statements =
                        // @formatter:off
                        """
                            ALTER SEQUENCE client_id_seq RESTART WITH 100;
                            INSERT INTO client (id, first_name, last_name, email) VALUES 
                            (1, 'John', 'Doe', 'john.doe@example.com'),
                            (2, 'Jane', 'Smith', 'jane.smith@example.com');
                        """,
                        // @formatter:off
                executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD
        ),
        @Sql(
                statements = "DELETE FROM client;",
                executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD
        ),
})
class ClientServiceTest {

    @Autowired
    private ClientService clientService;

    @Nested
    class GetClientsPageTest {

        @Test
        void shouldReturnAllClientsPaged() {
            // when
            var page = clientService.getClientsPage(ClientSearchCriteria.empty(), PageRequest.of(0, 10));

            // then
            List<Client> expected = List.of(
                    new Client(1L, "John", "Doe", "john.doe@example.com"),
                    new Client(2L, "Jane", "Smith", "jane.smith@example.com")
            );

            assertThat(page.getContent()).containsExactlyElementsOf(expected);
        }

        @Test
        void shouldReturnEmptyPageWhenPageOutOfRange() {
            // when
            var page = clientService.getClientsPage(ClientSearchCriteria.empty(), PageRequest.of(10, 5));

            // then
            assertThat(page.getContent()).isEmpty();
        }

        @Test
        void shouldFilterClientsBySearchPhrase() {
            // when
            ClientSearchCriteria criteria = new ClientSearchCriteria("Jane");
            var page = clientService.getClientsPage(criteria, PageRequest.of(0, 10));

            // then
            List<Client> expected = List.of(
                    new Client(2L, "Jane", "Smith", "jane.smith@example.com")
            );
            assertThat(page.getContent()).containsExactlyElementsOf(expected);
        }
    }

    @Nested
    class GetClientByIdTest {

        @Test
        void shouldReturnClientById() {
            // when
            Client client = clientService.getClientById(1L);

            // then
            assertThat(client).isEqualTo(new Client(1L, "John", "Doe", "john.doe@example.com"));
        }

        @Test
        void shouldThrowClientNotFoundWhenIdDoesNotExist() {
            // when // then
            assertThatThrownBy(() -> clientService.getClientById(999L))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    class AddClientTest {

        @Test
        void shouldAddClient() {
            // given
            ClientRequest request = new ClientRequest("Alice", "Johnson", "alice.johnson@example.com");

            // when
            Client newClient = clientService.addClient(request);

            // then
            assertThat(newClient).isEqualTo(new Client(100L, "Alice", "Johnson", "alice.johnson@example.com"));
        }

        @Test
        void shouldAddMultipleClientsWithIncrementedIds() {
            // given
            ClientRequest c1 = new ClientRequest("Bob", "Brown", "bob.brown@example.com");
            ClientRequest c2 = new ClientRequest("Charlie", "Green", "charlie.green@example.com");

            // when
            Client added1 = clientService.addClient(c1);
            Client added2 = clientService.addClient(c2);

            // then
            assertThat(added1.clientId()).isEqualTo(100L);
            assertThat(added2.clientId()).isEqualTo(101L);
        }
    }

    @Nested
    class UpdateClientTest {

        @Test
        void shouldUpdateClient() {
            // given
            ClientRequest updateRequest = new ClientRequest("John", "Updated", "john.updated@example.com");

            // when
            Client updated = clientService.updateClient(1L, updateRequest);

            // then
            assertThat(updated).isEqualTo(
                    new Client(1L, "John", "Updated", "john.updated@example.com")
            );
        }

        @Test
        void shouldThrowClientNotFoundWhenUpdatingNonExistingClient() {
            // given
            ClientRequest updateRequest = new ClientRequest("Non", "Existing", "non.existing@example.com");

            // when // then
            assertThatThrownBy(() -> clientService.updateClient(999L, updateRequest))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    class RemoveClientTest {

        @Test
        void shouldRemoveClient() {
            // when
            clientService.removeClient(1L);

            // then
            assertThatThrownBy(() -> clientService.getClientById(1L))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("1");
        }

        @Test
        void shouldThrowClientNotFoundWhenRemovingNonExistingClient() {
            // when // then
            assertThatThrownBy(() -> clientService.removeClient(999L))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("999");
        }

        @Test
        void shouldThrowClientNotFoundWhenRemovingAlreadyRemovedClient() {
            // when
            clientService.removeClient(1L);

            // then
            assertThatThrownBy(() -> clientService.removeClient(1L))
                    .isInstanceOf(ClientNotFoundException.class)
                    .hasMessageContaining("1");
        }
    }
}
