package tutorapplication.dao;

import tutorapplication.exception.LessonAlreadyInsertedException;
import tutorapplication.exception.LessonsNotFoundException;
import tutorapplication.model.Lesson;

import java.util.List;

public interface LessonDAO {
    void saveLesson(Lesson lesson) throws LessonAlreadyInsertedException;
    List<Lesson> findLessonsByFilters(String subject, String date, String timeSlot, Double maxPrice) throws LessonsNotFoundException;
    Lesson findLesson(String tutorEmail, String date, String timeSlot);
    void updateLessonStatus(Lesson lesson, boolean available);
}

