package br.com.jackson;

import br.com.jackson.dao.UserDAO;
import br.com.jackson.exception.CustomException;
import br.com.jackson.exception.EmptyStorageException;
import br.com.jackson.exception.UserNotFoundException;
import br.com.jackson.model.MenuOption;
import br.com.jackson.model.UserModel;
import br.com.jackson.validator.ValidatorException;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import static br.com.jackson.validator.UserValidator.verifyModel;

public class Main {

    private final static UserDAO dao = new UserDAO();
    private final static Scanner scanner = new Scanner(System.in);
    private final static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static void main(String[] args) {
        System.out.println("Bem-vindo ao cadastro de usuarios, selecione a operacao desejada");

        while (true) {
            System.out.println("\n1 - Cadastra\n2 - Atualizar\n3 - Excluir\n4 - Buscar por identificador\n5 - Listar\n6 - Sair");

            if (!scanner.hasNextInt()) {
                scanner.next();
                continue;
            }

            var userInput = scanner.nextInt();
            scanner.nextLine();

            if (userInput == 6) break;
            if (userInput < 1 || userInput > MenuOption.values().length) continue;

            var selectedOption = MenuOption.values()[userInput - 1];
            switch (selectedOption) {
                case SAVE -> {
                    try {
                        var user = dao.save(requesteToSave());
                        System.out.printf("Usuário cadastrado %s ", user);
                    } catch (ValidatorException | CustomException ex) {
                        System.out.println("Erro: " + ex.getMessage());
                    }
                }
                case UPDATE -> {
                    try {
                        var user = dao.update(requesteToUpdate());
                        System.out.printf("Usuário atualizado %s", user);
                    } catch (UserNotFoundException | EmptyStorageException | ValidatorException | CustomException ex) {
                        System.out.println(ex.getMessage());
                    } finally {
                        System.out.println("==================");
                    }
                }
                case DELETE -> {
                    try {
                        dao.delete(requestId());
                        System.out.printf("Usuário excluído\n");
                    } catch (UserNotFoundException | EmptyStorageException ex) {
                        System.out.println(ex.getMessage());
                    } finally {
                        System.out.println("==================");
                    }
                }
                case FIND_BY_ID -> {
                    try {
                        var id = requestId();
                        var user = dao.findById(id);
                        System.out.printf("Usuário coom id %s ", id);
                        System.out.println(user);
                    } catch (UserNotFoundException | EmptyStorageException ex) {
                        System.out.println(ex.getMessage());
                    } finally {
                        System.out.println("==================");
                    }
                }
                case FIND_ALL -> {
                    var users = dao.findAll();
                    System.out.println("Listando usuários ");
                    System.out.println("==================");
                    users.forEach(System.out::println);
                    System.out.println("========FIM=======");
                }
                case EXIT -> System.exit(0);
            }
        }
    }

    private static long requestId() {
        System.out.println("Informe o identificador do usuario:");
        long id = scanner.nextLong();
        scanner.nextLine();
        return id;
    }

    private static UserModel requesteToSave() throws ValidatorException {
        System.out.println("Informe o nome do usuario:");
        var name = scanner.nextLine();
        System.out.println("Informe o e-mail do usuario:");
        var email = scanner.nextLine();
        System.out.println("Informe a data de nascimento (dd/MM/yyyy):");
        var birthdayString = scanner.nextLine();

        var birthday = LocalDate.parse(birthdayString, formatter)
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        return validateInputs(0, name, email, birthday);
    }

    private static UserModel requesteToUpdate() throws ValidatorException {
        var id = requestId();
        System.out.println("Informe o novo nome:");
        var name = scanner.nextLine();
        System.out.println("Informe o novo e-mail:");
        var email = scanner.nextLine();
        System.out.println("Informe a nova data de nascimento (dd/MM/yyyy):");
        var birthdayString = scanner.nextLine();

        var birthday = LocalDate.parse(birthdayString, formatter)
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);

        return validateInputs(id, name, email, birthday);
    }

    private static UserModel validateInputs(final long id, final String name, final String email,
                                            final OffsetDateTime birthday) throws ValidatorException {
        var user = new UserModel(id, name, email, birthday);
        try {
            verifyModel(user);
            return user;
        } catch (ValidatorException ex) {
            throw new CustomException("O seu usuario contem erros: " + ex.getMessage(), ex);
        }
    }
}