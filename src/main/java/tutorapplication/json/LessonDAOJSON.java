package tutorapplication.json;

import tutorapplication.dao.LessonDAO;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.model.Lesson;
import tutorapplication.model.Tutor;
import tutorapplication.others.TimeSlotUtils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LessonDAOJSON implements LessonDAO {

    private static final Logger logger = Logger.getLogger(LessonDAOJSON.class.getName());
    private static final String FILE_PATH = "data/lessons.txt";

    private List<Lesson> loadLessonsFromFile() {
        List<Lesson> lessons = new ArrayList<>();
        File file = new File(FILE_PATH);

        if (!file.exists()) {
            return lessons;
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line).append("\n");
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Parsing Engine: Unable to read lessons from file", e);
            return lessons;
        }

        String content = sb.toString().trim();
        if (content.isEmpty() || content.equals("[]")) {
            return lessons;
        }
        content = content.substring(1, content.length() - 1).trim();
        String[] lessonBlocks = content.split("},");

        for (String lessonBlock : lessonBlocks) {
            String block = lessonBlock.trim();
            if (!block.endsWith("}")) {
                block = block + "}";
            }
            String subject = extractJsonValue(block, "subject");
            String day = extractJsonValue(block, "day");
            String timeSlot = extractJsonValue(block, "time_slot");
            String priceStr = extractJsonValue(block, "price");
            String tutorEmail = extractJsonValue(block, "tutor_email");
            String availableStr = extractJsonValue(block, "available");

            if (tutorEmail != null && day != null && timeSlot != null) {
                try {
                    Tutor tutor = new Tutor(tutorEmail, "", "", "");
                    double price = priceStr != null ? Double.parseDouble(priceStr) : 0.0;
                    boolean available = Boolean.parseBoolean(availableStr);
                    lessons.add(new Lesson(subject, day, timeSlot, price, tutor, available));
                } catch (NumberFormatException e) {
                    logger.log(Level.SEVERE, "JSON Parsing Engine: Invalid price format in lessons file", e);
                }
            }
        }
        return lessons;
    }

    private void saveLessonsToFile(List<Lesson> lessons) {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[\n");
        for (int i = 0; i < lessons.size(); i++) {
            Lesson l = lessons.get(i);
            jsonBuilder.append("  {");
            jsonBuilder.append("\"subject\":\"").append(l.getSubject()).append("\",");
            jsonBuilder.append("\"day\":\"").append(l.getDate()).append("\",");
            jsonBuilder.append("\"time_slot\":\"").append(l.getTime()).append("\",");
            jsonBuilder.append("\"price\":\"").append(l.getPrice()).append("\",");
            jsonBuilder.append("\"tutor_email\":\"").append(l.getTutor().getEmail()).append("\",");
            jsonBuilder.append("\"available\":\"").append(l.isAvailable()).append("\"");
            jsonBuilder.append("}");
            if (i < lessons.size() - 1) {
                jsonBuilder.append(",\n");
            } else {
                jsonBuilder.append("\n");
            }
        }
        jsonBuilder.append("]");

        File file = new File(FILE_PATH);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists() && !parentDir.mkdirs()) {
            logger.log(Level.SEVERE, "Unable to create directory: {0}", parentDir.getAbsolutePath());
            return;
        }
        try (BufferedWriter out = new BufferedWriter(new FileWriter(file))) {
            out.write(jsonBuilder.toString());
        } catch (IOException e) {
            logger.log(Level.SEVERE, "JSON Serialization Engine: Unable to write lessons to file", e);
        }
    }

    private String extractJsonValue(String block, String key) {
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

    private boolean isSameLesson(Lesson l1, Lesson l2) {
        if (l1 == null || l2 == null) return false;
        return l1.getTutor().getEmail().equalsIgnoreCase(l2.getTutor().getEmail()) && l1.getDate().equalsIgnoreCase(l2.getDate()) && l1.getTime().equalsIgnoreCase(l2.getTime());
    }

    @Override
    public void saveLesson(Lesson lesson) throws LessonAlreadyInsertedException {
        if (lesson == null) return;

        List<Lesson> db = loadLessonsFromFile();
        for (Lesson current : db) {
            if (current.isAvailable() && current.getTutor().getEmail().equalsIgnoreCase(lesson.getTutor().getEmail()) && current.getDate().equalsIgnoreCase(lesson.getDate()) && TimeSlotUtils.isOverlapping(current.getTime(), lesson.getTime())) {
                throw new LessonAlreadyInsertedException(lesson.getTutor().getEmail());
            }
        }
        db.add(new Lesson(lesson.getSubject(), lesson.getDate(), lesson.getTime(), lesson.getPrice(), lesson.getTutor(), true));
        saveLessonsToFile(db);
    }

    @Override
    public List<Lesson> findLessonsByFilters(String subject, String date, String timeSlot, Double maxPrice) throws LessonsNotFoundException {
        if (subject == null || subject.trim().isEmpty()) {
            throw new LessonsNotFoundException();
        }

        List<Lesson> lessons = new ArrayList<>();
        double finalPrice = Objects.requireNonNullElse(maxPrice, 999.99);

        for (Lesson l : loadLessonsFromFile()) {
            if (l.isAvailable() && l.getSubject().equalsIgnoreCase(subject) && (date == null || date.isEmpty() || l.getDate().equalsIgnoreCase(date)) && (timeSlot == null || timeSlot.isEmpty() || l.getTime().equalsIgnoreCase(timeSlot)) && (l.getPrice() <= finalPrice)) {
                lessons.add(l);
            }
        }

        if (lessons.isEmpty()) {
            throw new LessonsNotFoundException();
        }
        return lessons;
    }

    @Override
    public Lesson findLesson(String tutorEmail, String date, String timeSlot) {
        for (Lesson l : loadLessonsFromFile()) {
            if (l.getTutor().getEmail().equalsIgnoreCase(tutorEmail) && l.getDate().equalsIgnoreCase(date) && l.getTime().equalsIgnoreCase(timeSlot)) {
                return l;
            }
        }
        return null;
    }

    @Override
    public void updateLessonStatus(Lesson lesson, boolean available) {
        if (lesson == null) return;

        List<Lesson> db = loadLessonsFromFile();
        for (Lesson l : db) {
            if (isSameLesson(l, lesson)) {
                if (available) {
                    l.release();
                } else {
                    l.book();
                }
                break;
            }
        }
        saveLessonsToFile(db);
    }
}