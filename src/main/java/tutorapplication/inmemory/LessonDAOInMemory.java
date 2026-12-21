package tutorapplication.inmemory;

import tutorapplication.dao.LessonDAO;
import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.model.Lesson;
import tutorapplication.others.TimeSlotUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LessonDAOInMemory implements LessonDAO {

    private static final List<Lesson> lessonsTable = new ArrayList<>();

    private boolean isSameLesson(Lesson l1, Lesson l2) {
        if (l1 == null || l2 == null) {
            return false;
        }
        return l1.getTutor().getEmail().equalsIgnoreCase(l2.getTutor().getEmail()) && l1.getDate().equalsIgnoreCase(l2.getDate()) && l1.getTime().equalsIgnoreCase(l2.getTime());
    }

    @Override
    public void saveLesson(Lesson lesson) throws LessonAlreadyInsertedException {
        if (lesson == null) {
            return;
        }

        for (Lesson current : lessonsTable) {
            if (current.isAvailable() && current.getTutor().getEmail().equalsIgnoreCase(lesson.getTutor().getEmail()) && current.getDate().equalsIgnoreCase(lesson.getDate()) && TimeSlotUtils.isOverlapping(current.getTime(), lesson.getTime())) {
                throw new LessonAlreadyInsertedException(lesson.getTutor().getEmail());
            }
        }
        Lesson lessonToSave = new Lesson(lesson.getSubject(), lesson.getDate(), lesson.getTime(), lesson.getPrice(), lesson.getTutor(), true);
        lessonsTable.add(lessonToSave);
    }

    @Override
    public List<Lesson> findLessonsByFilters(String subject, String date, String timeSlot, Double maxPrice) throws LessonsNotFoundException {
        if (subject == null || subject.trim().isEmpty()) {
            throw new LessonsNotFoundException();
        }

        List<Lesson> lessons = new ArrayList<>();
        double finalPrice = Objects.requireNonNullElse(maxPrice, 999.99);

        for (Lesson l : lessonsTable) {
            if (l.isAvailable() && (subject.isEmpty() || l.getSubject().equalsIgnoreCase(subject)) && (date == null || date.isEmpty() || l.getDate().equalsIgnoreCase(date)) && (timeSlot == null || timeSlot.isEmpty() || l.getTime().equalsIgnoreCase(timeSlot)) && (l.getPrice() <= finalPrice)) {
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
        for (Lesson l : lessonsTable) {
            if (l.getTutor().getEmail().equalsIgnoreCase(tutorEmail)
                    && l.getDate().equalsIgnoreCase(date)
                    && l.getTime().equalsIgnoreCase(timeSlot)) {
                return l;
            }
        }
        return null;
    }

    @Override
    public void updateLessonStatus(Lesson lesson, boolean available) {
        if (lesson == null) {
            return;
        }

        for (Lesson l : lessonsTable) {
            if (isSameLesson(l, lesson)) {
                if (available) {
                    l.release();
                } else {
                    l.book();
                }
                break;
            }
        }

        if (available) {
            lesson.release();
        } else {
            lesson.book();
        }
    }
}