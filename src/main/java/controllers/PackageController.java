package controllers;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import auth.SessionContext;
import database.ConnectionProvider;
import i18n.MessageContext;
import models.Package;
import models.Repository;
import services.PackageService;
import services.RepositoryService;
import validation.InputValidator;

public class PackageController {

    private static final Logger LOGGER = Logger.getLogger(PackageController.class.getName());

    private final SessionContext session;
    private final ConnectionProvider connections;
    private final MessageContext messages;

    public PackageController(SessionContext session, ConnectionProvider connections, MessageContext messages) {
        this.session = session;
        this.connections = connections;
        this.messages = messages;
    }

    public boolean canWrite() {
        return !session.isGuest();
    }

    public QueryResult<Package> listPackages() {
        try (Connection connection = connections.connect()) {
            return new QueryResult<>(true, new PackageService(connection).findAll(messages.getLocale()), "");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load packages", e);
            return new QueryResult<>(false, List.of(), messages.get("error.loadPackages"));
        }
    }

    public QueryResult<Repository> listRepositories() {
        try (Connection connection = connections.connect()) {
            return new QueryResult<>(true, new RepositoryService(connection).findAll(), "");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Could not load repositories", e);
            return new QueryResult<>(false, List.of(), messages.get("error.loadRepositories"));
        }
    }

    private AuthResult databaseFailure(String messageKey, SQLException e) {
        LOGGER.log(Level.WARNING, messageKey, e);
        if (e.getErrorCode() == 1062) {
            return new AuthResult(false, messages.get("error.duplicateId"));
        }
        if (e.getErrorCode() == 1451 || e.getErrorCode() == 1452) {
            return new AuthResult(false, messages.get("error.stillReferenced"));
        }
        return new AuthResult(false, messages.get(messageKey));
    }

    public AuthResult addPackage(long id, long repositoryId, String name, String description) {
        if (session.isGuest()) {
            return new AuthResult(false, messages.get("auth.loginRequired"));
        }
        if (!InputValidator.isValidPackage(name, description)) {
            return new AuthResult(false, messages.get("error.invalidInput"));
        }

        try (Connection connection = connections.connect()) {
            Repository repository = new RepositoryService(connection).findById(repositoryId);
            if (repository == null || !session.owns(repository.getOwnerId())) {
                return new AuthResult(false, messages.get("error.notAuthorized"));
            }

            String cleanName = InputValidator.sanitize(name);
            new PackageService(connection).create(new Package(
                id, repositoryId, cleanName, InputValidator.sanitize(description)));
            return new AuthResult(true, messages.get("package.added") + " " + cleanName);
        } catch (SQLException e) {
            return databaseFailure("error.addPackage", e);
        }
    }

    public AuthResult removePackage(long packageId) {
        if (session.isGuest()) {
            return new AuthResult(false, messages.get("auth.loginRequired"));
        }

        try (Connection connection = connections.connect()) {
            PackageService packages = new PackageService(connection);
            Package target = packages.findById(packageId);
            if (target == null) {
                return new AuthResult(false, messages.get("error.invalidInput"));
            }

            Repository repository = new RepositoryService(connection).findById(target.getRepositoryId());
            if (repository == null || !session.owns(repository.getOwnerId())) {
                return new AuthResult(false, messages.get("error.notAuthorized"));
            }

            packages.delete(packageId);
            return new AuthResult(true, messages.get("package.removed"));
        } catch (SQLException e) {
            return databaseFailure("error.removePackage", e);
        }
    }

    public AuthResult savePackageTranslation(long packageId, String name, String description) {
        if (session.isGuest()) {
            return new AuthResult(false, messages.get("auth.loginRequired"));
        }
        if (!InputValidator.isValidPackage(name, description)) {
            return new AuthResult(false, messages.get("error.invalidInput"));
        }
        try (Connection connection = connections.connect()) {
            PackageService packages = new PackageService(connection);
            Package target = packages.findById(packageId);
            if (target == null) {
                return new AuthResult(false, messages.get("error.invalidInput"));
            }
            Repository repository = new RepositoryService(connection).findById(target.getRepositoryId());
            if (repository == null || !session.owns(repository.getOwnerId())) {
                return new AuthResult(false, messages.get("error.notAuthorized"));
            }
            packages.saveTranslation(packageId, messages.getLocale(),
                InputValidator.sanitize(name), InputValidator.sanitize(description));
            return new AuthResult(true, messages.get("package.translationSaved"));
        } catch (SQLException e) {
            return new AuthResult(false, messages.get("error.saveTranslation") + " " + e.getMessage());
        }
    }

    public AuthResult createRepository(long id, String name) {
        if (session.isGuest()) {
            return new AuthResult(false, messages.get("auth.loginRequired"));
        }
        if (!InputValidator.isValidRepositoryName(name)) {
            return new AuthResult(false, messages.get("error.invalidInput"));
        }

        try (Connection connection = connections.connect()) {
            long ownerId = session.currentUser().orElseThrow().getId();
            String cleanName = InputValidator.sanitize(name);
            new RepositoryService(connection).create(new Repository(id, ownerId, cleanName));
            return new AuthResult(true, messages.get("repository.added") + " " + cleanName);
        } catch (SQLException e) {
            return databaseFailure("error.createRepository", e);
        }
    }
}
