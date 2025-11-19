package services;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

import page_utils.PaginationResult;
import entities.Client;
import repositories.BookingRepository;
import repositories.ClientRepository;
import validation.ClientValidator;

public class ClientService {
	private final ClientRepository clientRepository;
	private final BookingRepository bookingRepository;

    public ClientService(ClientRepository clientRepository, BookingRepository bookingRepository) {
        this.clientRepository = clientRepository;
        this.bookingRepository = bookingRepository;
    }

    public void addClient(String fullName, LocalDate birthDate, String phone, String email) {
        String error = ClientValidator.validate(fullName, birthDate, phone, email);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка валидации: " + error);
        }

        if (clientRepository.findAll().stream().anyMatch(c -> phone.equals(c.getPhone()))) {
            throw new IllegalArgumentException("Клиент с таким телефоном уже существует.");
        }

        if (email != null && clientRepository.findAll().stream().anyMatch(c -> email.equals(c.getEmail()))) {
            throw new IllegalArgumentException("Клиент с таким email уже существует.");
        }

        Client client = new Client();
        client.setFullName(fullName);
        client.setBirthDate(birthDate != null ? Date.valueOf(birthDate) : null);
        client.setPhone(phone);
        client.setEmail(email);
        clientRepository.save(client);
    }

    public void updateClient(int id, String fullName, LocalDate birthDate, String phone, String email) {
        Client client = clientRepository.findById(id);
        if (client == null) {
            throw new IllegalArgumentException("Клиент не найден.");
        }

        String newFullName = fullName != null && !fullName.isBlank() ? fullName : client.getFullName();
        String newPhone = phone != null && !phone.isBlank() ? phone : client.getPhone();
        String newEmail = email != null && !email.isBlank() ? email : client.getEmail();

        String error = ClientValidator.validate(newFullName, birthDate, newPhone, newEmail);
        if (!error.isEmpty()) {
            throw new IllegalArgumentException("Ошибка валидации: " + error);
        }

        if (clientRepository.findAll().stream()
                .anyMatch(c -> newPhone.equals(c.getPhone()) && c.getClientId() != id)) {
            throw new IllegalArgumentException("Клиент с таким телефоном уже существует.");
        }

        if (newEmail != null && clientRepository.findAll().stream()
                .anyMatch(c -> newEmail.equals(c.getEmail()) && c.getClientId() != id)) {
            throw new IllegalArgumentException("Клиент с таким email уже существует.");
        }

        client.setFullName(newFullName);
        client.setBirthDate(birthDate != null ? Date.valueOf(birthDate) : client.getBirthDate());
        client.setPhone(newPhone);
        client.setEmail(newEmail);
        clientRepository.update(client);
    }

    public Client findById(int id) {
        return clientRepository.findById(id);
    }

    public List<Client> findAll() {
        return clientRepository.findAll();
    }

    public void deleteById(int id) {
        Client client = clientRepository.findById(id);
        if (client == null) {
            throw new IllegalArgumentException("Клиент не найден.");
        }

        boolean hasBookings = bookingRepository.findAll().stream()
                .anyMatch(b -> b.getClient() != null && b.getClient().getClientId().equals(id));

        if (hasBookings) {
            throw new IllegalStateException("Нельзя удалить клиента: у него есть активные бронирования.");
        }

        clientRepository.deleteById(id);
    }
    
    public PaginationResult<Client> findPaginated(int page, int size) {
        int offset = (page - 1) * size;
        List<Client> clients = clientRepository.findPaginated(offset, size);
        int total = clientRepository.countAll();
        return new PaginationResult<>(clients, total, page, size);
    }
}
