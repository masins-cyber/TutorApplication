package tutorapplication.others;

import tutorapplication.exception.EmailAlreadyInUseException;
import tutorapplication.exception.WrongCredentialsException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseUserDAOJSON<T> {

    private static final Logger logger = Logger.getLogger(BaseUserDAOJSON.class.getName());
    private final String filePath;
    private final String roleFilter;

    protected BaseUserDAOJSON(String filePath, String roleFilter) {
        this.filePath = filePath;
        this.roleFilter = roleFilter;
    }

    protected abstract String getEmail(T user);
    protected abstract String getPassword(T user);
    protected abstract T buildUserFromBlock(String block, String email, String password, String name, String surname, String role);
    protected abstract String serializeSpecificFieldsToJson(T user);
    protected abstract String extractJsonValueFromObject(T user, String fieldName);

    protected List<T> loadUsersFromFile() {
        List<T> users = new ArrayList<>();
        File file = new File(filePath);

        if (!file.exists()) {
            return users;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Parsing Engine: Unable to read from local data file storage", e);
            return users;
        }

        String content = sb.toString().trim();
        if (content.isEmpty() || content.equals("[]")) {
            return users;
        }
        content = content.substring(1, content.length() - 1).trim();
        String[] userBlocks = content.split("},");

        for (String userBlock : userBlocks) {
            String block = userBlock.trim();
            if (!block.endsWith("}")) {
                block = block + "}";
            }
            String email = extractJsonValue(block, "email");
            String password = extractJsonValue(block, "password");
            String name = extractJsonValue(block, "name");
            String surname = extractJsonValue(block, "surname");
            String role = extractJsonValue(block, "role");

            if (email != null && roleFilter.equalsIgnoreCase(role)) {
                T user = buildUserFromBlock(block, email, password, name, surname, role);
                if (user != null) {
                    users.add(user);
                }
            }
        }
        return users;
    }

    protected void saveUsersToFile(List<T> users) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[\n");
        for (int i = 0; i < users.size(); i++) {
            T user = users.get(i);
            jsonBuilder.append("  {");
            jsonBuilder.append("\"email\":\"").append(getEmail(user)).append("\",");
            jsonBuilder.append("\"password\":\"").append(getPassword(user)).append("\",");
            jsonBuilder.append("\"name\":\"").append(extractJsonValueFromObject(user, "name")).append("\",");
            jsonBuilder.append("\"surname\":\"").append(extractJsonValueFromObject(user, "surname")).append("\",");
            jsonBuilder.append("\"role\":\"").append(extractJsonValueFromObject(user, "role")).append("\"");

            String extraFields = serializeSpecificFieldsToJson(user);
            if (extraFields != null && !extraFields.isEmpty()) {
                jsonBuilder.append(",").append(extraFields);
            }

            jsonBuilder.append("}");
            if (i < users.size() - 1) {
                jsonBuilder.append(",\n");
            } else {
                jsonBuilder.append("\n");
            }
        }
        jsonBuilder.append("]");

        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            logger.log(Level.SEVERE, "Unable to create directory: {0}", parentDir.getAbsolutePath());
            return;
        }
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(jsonBuilder.toString());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Serialization Engine: Unable to write to local data file storage", e);
        }
    }

    protected String extractJsonValue(String block, String key) {
        String searchKey = "\"" + key + "\":\"";
        int startIndex = block.indexOf(searchKey);
        if (startIndex == -1) {
            return null;
        }
        startIndex += searchKey.length();
        int endIndex = block.indexOf("\"", startIndex);
        if (endIndex == -1) {
            return null;
        }
        return block.substring(startIndex, endIndex);
    }

    public T findByEmailAndPassword(String email, String password) throws WrongCredentialsException {
        List<T> db = loadUsersFromFile();
        for (T u : db) {
            if (getEmail(u).equalsIgnoreCase(email) && PasswordHasher.checkPassword(password, getPassword(u))) {
                return u;
            }
        }
        throw new WrongCredentialsException();
    }

    public void save(T user, T userToSave) throws EmailAlreadyInUseException {
        if (user == null) {
            return;
        }
        if (existsByEmail(getEmail(user))) {
            throw new EmailAlreadyInUseException(getEmail(user));
        }

        List<T> db = loadUsersFromFile();
        db.add(userToSave);
        saveUsersToFile(db);
    }

    public boolean existsByEmail(String email) {
        List<T> db = loadUsersFromFile();
        for (T u : db) {
            if (getEmail(u).equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }
}